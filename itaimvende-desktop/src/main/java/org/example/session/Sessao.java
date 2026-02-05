package org.example.session;

import org.example.model.UsuarioDTO;

/**
 * Guarda o usuário logado durante a execução do app.
 */
public class Sessao {

    // Usuário atual da sessão
    private static UsuarioDTO usuarioLogado;

    /**
     * Define o usuário logado.
     *
     * @param usuario dados do usuário autenticado
     */
    public static void setUsuario(UsuarioDTO usuario) {
        usuarioLogado = usuario;
    }

    /**
     * Retorna o usuário logado.
     *
     * @return usuário logado ou null
     */
    public static UsuarioDTO getUsuario() {
        return usuarioLogado;
    }

    /**
     * Limpa os dados da sessão.
     */
    public static void limpar() {
        usuarioLogado = null;
    }
}
