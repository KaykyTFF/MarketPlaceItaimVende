package com.example.ItaimVende.controller;

import com.example.ItaimVende.model.Usuario;
import com.example.ItaimVende.repository.UsuarioRepository;
import com.example.ItaimVende.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/**
 * Controlador de Autenticação.
 * Gerencia tudo relacionado a cadastro, login, recuperação de senha e validação de e-mail.
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmailService emailService;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Realiza o cadastro de um novo usuário ou atualiza um existente inativo.
     * Verifica senha forte, duplicidade de dados e envia código por e-mail.
     */
    @PostMapping("/cadastro")
    public ResponseEntity<String> cadastrar(@RequestBody Usuario usuario) {
        // Arruma o texto para evitar espaços extras e letras maiúsculas no email
        if (usuario.getEmail() != null) usuario.setEmail(usuario.getEmail().trim().toLowerCase());
        if (usuario.getUsername() != null) usuario.setUsername(usuario.getUsername().trim());

        // Valida se a senha cumpre os requisitos de segurança
        if (!isSenhaForte(usuario.getSenha())) {
            return ResponseEntity.badRequest().body("Senha fraca. Use mín. 8 caracteres, 1 maiúscula e 1 símbolo.");
        }

        Usuario usuarioPorEmail = usuarioRepository.findByEmail(usuario.getEmail()).orElse(null);

        // Verifica se CPF, Username ou Telefone já estão sendo usados por outra pessoa
        if (isCampoEmUso(usuarioRepository.findByCpf(usuario.getCpf()).orElse(null), usuarioPorEmail)) {
            return ResponseEntity.badRequest().body("Este CPF já está cadastrado.");
        }
        if (isCampoEmUso(usuarioRepository.findByUsername(usuario.getUsername()).orElse(null), usuarioPorEmail)) {
            return ResponseEntity.badRequest().body("Este nome de usuário já está em uso.");
        }
        if (isCampoEmUso(usuarioRepository.findByTelefone(usuario.getTelefone()).orElse(null), usuarioPorEmail)) {
            return ResponseEntity.badRequest().body("Este telefone já está vinculado a outra conta.");
        }

        // Lógica para usuário que já existe no banco
        if (usuarioPorEmail != null) {
            // Se já está ativo, não deixa cadastrar de novo
            if (usuarioPorEmail.isAtivo()) {
                return ResponseEntity.badRequest().body("E-mail já cadastrado.");
            }

            // Se existe mas está inativo, atualiza os dados e reenvia o código
            usuarioPorEmail.setNome(usuario.getNome());
            usuarioPorEmail.setCpf(usuario.getCpf());
            usuarioPorEmail.setUsername(usuario.getUsername());
            usuarioPorEmail.setDataNascimento(usuario.getDataNascimento());
            usuarioPorEmail.setCidade(usuario.getCidade());
            usuarioPorEmail.setTelefone(usuario.getTelefone());
            usuarioPorEmail.setBairro(usuario.getBairro());
            usuarioPorEmail.setSenha(passwordEncoder.encode(usuario.getSenha()));

            String novoCodigo = String.valueOf(new Random().nextInt(900000) + 100000);
            usuarioPorEmail.setTokenVerificacao(novoCodigo);

            usuarioRepository.save(usuarioPorEmail);

            try {
                emailService.enviarCodigoConfirmacao(usuarioPorEmail.getEmail(), novoCodigo);
            } catch (Exception e) {
                return ResponseEntity.status(500).body("Erro ao enviar e-mail.");
            }

            return ResponseEntity.ok("Cadastro atualizado e código reenviado!");
        }

        // Processo normal para usuário novo
        String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaCriptografada);

        String codigo = String.valueOf(new Random().nextInt(900000) + 100000);

        usuario.setAtivo(false);
        usuario.setTokenVerificacao(codigo);

        usuarioRepository.save(usuario);

        try {
            emailService.enviarCodigoConfirmacao(usuario.getEmail(), codigo);
        } catch (Exception e) {
            usuarioRepository.delete(usuario); // Apaga o usuário se o email falhar
            return ResponseEntity.status(500).body("Erro ao enviar e-mail.");
        }

        return ResponseEntity.ok("Código enviado!");
    }

    /**
     * Método auxiliar para checar duplicidade.
     * Retorna verdadeiro se o campo pertence a outra pessoa diferente da que está se cadastrando.
     */
    private boolean isCampoEmUso(Usuario donoDoCampo, Usuario usuarioSendoCadastrado) {
        if (donoDoCampo == null) {
            return false;
        }
        if (usuarioSendoCadastrado != null && donoDoCampo.getId().equals(usuarioSendoCadastrado.getId())) {
            return false;
        }
        return true;
    }

    /**
     * Valida o código recebido por e-mail e ativa a conta.
     */
    @PostMapping("/confirmar-cadastro")
    public ResponseEntity<String> confirmarCadastro(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String codigo = payload.get("codigo");

        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);

        if (usuario == null) return ResponseEntity.badRequest().body("Usuário não encontrado.");
        if (usuario.isAtivo()) return ResponseEntity.ok("Sua conta já está ativa.");

        if (usuario.getTokenVerificacao() != null && usuario.getTokenVerificacao().equals(codigo)) {
            usuario.setAtivo(true);
            usuario.setTokenVerificacao(null);
            usuarioRepository.save(usuario);
            return ResponseEntity.ok("Conta ativada com sucesso!");
        } else {
            return ResponseEntity.badRequest().body("Código incorreto.");
        }
    }

    /**
     * Endpoint de login.
     * Verifica e-mail, senha e status da conta.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Usuario loginData) {
        if (loginData.getEmail() != null) {
            loginData.setEmail(loginData.getEmail().trim().toLowerCase());
        }

        Usuario usuario = usuarioRepository.findByEmail(loginData.getEmail()).orElse(null);

        // Verifica credenciais
        if (usuario == null || !passwordEncoder.matches(loginData.getSenha(), usuario.getSenha())) {
            return ResponseEntity.status(401).body("E-mail ou senha incorretos.");
        }

        // Verifica se a conta está ativa ou bloqueada
        if (!usuario.isAtivo()) {
            if (usuario.getTokenVerificacao() != null && !usuario.getTokenVerificacao().isEmpty()) {
                return ResponseEntity.status(403).body("Conta não ativada. Verifique seu e-mail.");
            } else {
                // Código especial para avisar o frontend que a conta foi desativada manualmente
                return ResponseEntity.status(403).body("CONTA_INATIVA");
            }
        }

        return ResponseEntity.ok(usuario);
    }

    /**
     * Gera um novo código de verificação caso o usuário tenha perdido o anterior.
     */
    @PostMapping("/reenviar-codigo")
    public ResponseEntity<String> reenviarCodigo(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) return ResponseEntity.badRequest().body("E-mail não encontrado.");
        if (usuario.isAtivo()) return ResponseEntity.badRequest().body("Conta já ativa.");

        String novoCodigo = String.valueOf(new Random().nextInt(900000) + 100000);
        usuario.setTokenVerificacao(novoCodigo);
        usuarioRepository.save(usuario);

        try {
            emailService.enviarCodigoConfirmacao(usuario.getEmail(), novoCodigo);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Erro no envio.");
        }
        return ResponseEntity.ok("Código reenviado!");
    }

    /**
     * Inicia o processo de recuperação de senha enviando um token por e-mail.
     */
    @PostMapping("/esqueceu-senha")
    public ResponseEntity<String> esqueceuSenha(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        // Responde positivo mesmo se o email não existir por segurança
        if (usuario == null) return ResponseEntity.ok("Código enviado.");

        String token = UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        usuario.setTokenRedefinicaoSenha(token);
        usuario.setTokenExpiracao(LocalDateTime.now().plusMinutes(30));
        usuarioRepository.save(usuario);

        emailService.enviarEmailRecuperacao(email, token);
        return ResponseEntity.ok("Código enviado.");
    }

    /**
     * Troca a senha do usuário usando o token recebido no email.
     */
    @PostMapping("/redefinir-senha")
    public ResponseEntity<String> redefinirSenha(@RequestBody Map<String, String> payload) {
        String email = payload.get("email");
        String token = payload.get("token");
        String novaSenha = payload.get("novaSenha");

        if (email != null) email = email.trim().toLowerCase();

        Usuario usuario = usuarioRepository.findByEmail(email).orElse(null);
        if (usuario == null) return ResponseEntity.badRequest().body("Usuário não encontrado.");

        if (usuario.getTokenRedefinicaoSenha() == null || !usuario.getTokenRedefinicaoSenha().equals(token)) {
            return ResponseEntity.badRequest().body("Código inválido.");
        }
        if (usuario.getTokenExpiracao().isBefore(LocalDateTime.now())) {
            return ResponseEntity.badRequest().body("Código expirado.");
        }

        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuario.setTokenRedefinicaoSenha(null);
        usuario.setTokenExpiracao(null);
        usuarioRepository.save(usuario);

        return ResponseEntity.ok("Senha alterada com sucesso!");
    }

    /**
     * Verifica se a senha atende aos requisitos com Regex.
     */
    private boolean isSenhaForte(String senha) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*[^a-zA-Z0-9]).{8,}$";
        return senha.matches(regex);
    }

    /**
     * Verifica rapidamente se um email já existe no banco.
     * Usado na validação em tempo real no formulário.
     */
    @GetMapping("/verificar-email")
    public ResponseEntity<Boolean> verificarEmail(@RequestParam String email) {
        boolean existe = usuarioRepository.existsByEmail(email.trim().toLowerCase());
        return ResponseEntity.ok(existe);
    }
}