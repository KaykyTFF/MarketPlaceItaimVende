package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Usuario;
import com.example.ItaimVende.repository.UsuarioRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controlador do Usuário.
 * Gerencia perfil, foto, troca de senha e exclusão/desativação de conta.
 */
@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;

    public UsuarioController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Atualiza a foto de perfil do usuário.
     * Recebe a imagem convertida em texto Base64.
     */
    @PatchMapping("/{id}/foto")
    public ResponseEntity<Void> atualizarFoto(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        Usuario usuario = usuarioRepository.findById(id).orElse(null);

        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }

        String novaFotoBase64 = payload.get("fotoPerfil");

        if (novaFotoBase64 == null || novaFotoBase64.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        usuario.setFotoPerfil(novaFotoBase64);
        usuarioRepository.save(usuario);

        System.out.println("Foto do usuário " + id + " atualizada com sucesso.");
        return ResponseEntity.ok().build();
    }

    /**
     * Define qual endereço será o padrão para entregas.
     */
    @PatchMapping("/{id}/endereco-padrao")
    public ResponseEntity<Void> atualizarEnderecoPadrao(@PathVariable Long id, @RequestParam Long enderecoId) {
        usuarioRepository.atualizarEnderecoPadrao(id, enderecoId);
        return ResponseEntity.ok().build();
    }

    /**
     * Busca os dados públicos do usuário pelo ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> buscarPorId(@PathVariable Long id) {
        return usuarioRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * Troca a senha do usuário.
     * Verifica se a senha antiga está correta antes de salvar a nova.
     */
    @PostMapping("/{id}/trocar-senha")
    public ResponseEntity<?> trocarSenha(@PathVariable Long id, @RequestBody Map<String, String> dados) {
        String senhaAntiga = dados.get("senhaAntiga");
        String novaSenha = dados.get("novaSenha");

        if (senhaAntiga == null || novaSenha == null) {
            return ResponseEntity.badRequest().body("Dados incompletos.");
        }

        return usuarioRepository.findById(id).map(usuario -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            // Verifica se a senha antiga digitada confere com a hash salva no banco
            if (!encoder.matches(senhaAntiga, usuario.getSenha())) {
                return ResponseEntity.badRequest().body("A senha antiga está incorreta.");
            }

            // Criptografa a nova senha antes de salvar
            usuario.setSenha(encoder.encode(novaSenha));
            usuarioRepository.save(usuario);

            return ResponseEntity.ok().build();
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * Apaga a conta do usuário permanentemente.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletarConta(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        try {
            usuarioRepository.deleteById(id);
            return ResponseEntity.ok().body("Conta excluída com sucesso.");
        } catch (Exception e) {
            // Em casos reais, não deveríamos deixar apagar se tiver vendas pendentes
            return ResponseEntity.badRequest().body("Erro ao excluir conta: " + e.getMessage());
        }
    }

    /**
     * Desativa a conta temporariamente.
     * O usuário some das buscas mas os dados continuam no banco.
     */
    @PutMapping("/{id}/desativar")
    public ResponseEntity<?> desativarConta(@PathVariable Long id) {
        if (!usuarioRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        usuarioRepository.desativarConta(id);
        return ResponseEntity.ok().body("Conta desativada temporariamente.");
    }

    /**
     * Reativa uma conta que foi desativada.
     * Exige email e senha para garantir que é o dono voltando.
     */
    @PostMapping("/reativar")
    public ResponseEntity<?> reativarConta(@RequestBody Map<String, String> dados) {
        String email = dados.get("email");
        String senha = dados.get("senha");

        if (email == null || senha == null) {
            return ResponseEntity.badRequest().body("Email e senha são obrigatórios.");
        }

        return usuarioRepository.findByEmail(email).map(usuario -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

            // 1. Verifica se a senha está correta
            if (!encoder.matches(senha, usuario.getSenha())) {
                return ResponseEntity.status(401).body("Senha incorreta.");
            }

            // 2. Se a conta já estiver ativa, avisa
            if (usuario.isAtivo()) {
                return ResponseEntity.ok("Sua conta já está ativa.");
            }

            // 3. Reativa a conta
            usuarioRepository.ativarConta(usuario.getId());
            return ResponseEntity.ok("Conta reativada com sucesso! Faça login novamente.");
        }).orElse(ResponseEntity.notFound().build());
    }
}