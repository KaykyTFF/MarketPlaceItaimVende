package org.example.app;

/**
 * Classe de configuração geral do aplicativo desktop.
 * Aqui ficam constantes usadas em várias telas do sistema.
 */
public class AppConfig {

    /**
     * Largura inicial da janela quando o app abre.
     */
    public static final int LARGURA_INICIAL = 1366;

    /**
     * Altura inicial da janela quando o app abre.
     */
    public static final int ALTURA_INICIAL = 768;

    /**
     * Largura mínima permitida para a janela.
     * Evita quebrar o layout ao redimensionar.
     */
    public static final int LARGURA_MINIMA = 1366;

    /**
     * Altura mínima permitida para a janela.
     * Evita que botões e componentes sumam.
     */
    public static final int ALTURA_MINIMA = 768;

    /**
     * Nome exibido na janela do aplicativo.
     */
    public static final String NOME_APP = "ItaimVende Desktop";

    /**
     * URL base do backend.
     */
    public static final String URL_BASE = "http://localhost:8096";

    /**
     * URL base para chamadas da API.
     */
    public static final String URL_API = URL_BASE + "/api";

    /**
     * URL usada para autenticação.
     */
    public static final String URL_AUTH = URL_BASE + "/auth";

    /**
     * URL usada para endpoints de anúncios.
     */
    public static final String URL_ANUNCIOS = URL_BASE + "/anuncios";
}