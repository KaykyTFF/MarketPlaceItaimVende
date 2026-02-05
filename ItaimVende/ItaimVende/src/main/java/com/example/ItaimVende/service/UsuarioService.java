package com.example.ItaimVende.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.example.ItaimVende.model.Usuario;
import com.example.ItaimVende.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Service de usuário.
 * Aqui fica a parte de cadastro e login.
 */
@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository repository;

    // usado pra criptografar e validar a senha
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Cadastra um usuário.
     * Normaliza o email e salva a senha criptografada.
     *
     * @param usuario dados do usuário
     * @return usuário salvo
     */
    public Usuario cadastrar(Usuario usuario) {
        // Converte para minúsculo antes de verificar ou salvar
        String emailNormalizado = usuario.getEmail().toLowerCase();

        if (repository.existsByEmail(emailNormalizado)) {
            throw new RuntimeException("Este email já está cadastrado!");
        }

        usuario.setEmail(emailNormalizado);

        // senha vai pro banco já criptografada
        String senhaCriptografada = passwordEncoder.encode(usuario.getSenha());
        usuario.setSenha(senhaCriptografada);

        return repository.save(usuario);
    }

    /**
     * Faz login pelo email e senha.
     *
     * @param email email digitado
     * @param senha senha digitada
     * @return usuário encontrado
     */
    public Usuario login(String email, String senha) {
        // Converte o que o usuário digitou para minúsculo
        String emailNormalizado = email.toLowerCase();

        Usuario usuario = repository.findByEmail(emailNormalizado)
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado!"));

        // compara a senha digitada com a senha criptografada do banco
        if (!passwordEncoder.matches(senha, usuario.getSenha())) {
            throw new RuntimeException("Senha incorreta!");
        }

        return usuario;
    }


}