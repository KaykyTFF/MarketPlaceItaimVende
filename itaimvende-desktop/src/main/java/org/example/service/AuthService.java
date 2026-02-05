package org.example.service;

import org.example.client.AuthApi;
import org.example.model.UsuarioDTO;
import org.example.session.Sessao;

import java.util.concurrent.CompletableFuture;

/**
 * Serviço para autenticação e sessão do usuário.
 */
public class AuthService {

    private final AuthApi authApi = new AuthApi();

    /**
     * Faz login e salva o usuário na sessão.
     */
    public CompletableFuture<UsuarioDTO> login(String email, String senha) {
        return authApi.login(email, senha)
                .thenApply(user -> {
                    Sessao.setUsuario(user);
                    System.out.println("✅ Login realizado: " + user.getEmail());
                    return user;
                });
    }

    /**
     * Limpa os dados da sessão.
     */
    public void logout() {
        Sessao.limpar();
        System.out.println("✅ Logout realizado");
    }

    /**
     * Cadastra um novo usuário.
     */
    public CompletableFuture<Boolean> cadastrar(UsuarioDTO usuario) {
        return authApi.cadastrar(usuario)
                .thenApply(resultado -> {
                    // A tela usa a mensagem do backend quando dá erro
                    if ("OK".equals(resultado)) {
                        System.out.println("✅ Cadastro realizado: " + usuario.getEmail());
                        return true;
                    } else {
                        throw new RuntimeException(resultado);
                    }
                });
    }
}
