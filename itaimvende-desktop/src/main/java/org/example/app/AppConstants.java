package org.example.app;

/**
 * Constantes usadas no frontend (JavaFX) para manter padrão de tamanhos e textos.
 * A ideia é evitar "números soltos" espalhados pelas telas.
 */
public final class AppConstants {

    /**
     * Construtor privado porque essa classe é só de constantes.
     */
    private AppConstants() {}

    // Tamanhos de Avatar

    /** Tamanho pequeno de avatar (ex: listas e lugares menores). */
    public static final double AVATAR_PEQUENO = 35;

    /** Tamanho médio de avatar. */
    public static final double AVATAR_MEDIO = 70;

    /** Tamanho grande de avatar. */
    public static final double AVATAR_GRANDE = 100;

    /** Tamanho extra grande de avatar (ex: tela de perfil). */
    public static final double AVATAR_EXTRA_GRANDE = 200;

    /** Tamanho do avatar usado no header. */
    public static final double AVATAR_HEADER = 28;

    // Tamanhos de Card (gerais)

    /** Largura padrão de cards no app. */
    public static final double CARD_LARGURA = 340;

    /** Altura padrão de cards no app. */
    public static final double CARD_ALTURA = 170;

    // Tamanhos de Card Info

    /** Largura do card de informações. */
    public static final double CARD_INFO_LARGURA = 350;

    /** Altura do card de informações. */
    public static final double CARD_INFO_ALTURA = 400;

    /** Largura usada para o card/área de dados (quando tem mais conteúdo). */
    public static final double CARD_DADOS_LARGURA = 600;

    // Cards de Anúncio (Meus Anúncios)

    /** Largura do card de anúncio na tela de meus anúncios. */
    public static final double CARD_ANUNCIO_LARGURA = 240;

    /** Largura da imagem dentro do card de anúncio. */
    public static final double CARD_ANUNCIO_IMAGEM_LARGURA = 210;

    /** Altura da imagem dentro do card de anúncio. */
    public static final double CARD_ANUNCIO_IMAGEM_ALTURA = 160;

    // Menu Lateral

    /** Largura padrão do menu lateral. */
    public static final double MENU_LATERAL_LARGURA = 280;

    /** Largura da logo no menu lateral. */
    public static final double MENU_LOGO_LARGURA = 220;

    // Textos padrão

    /** Texto padrão quando não tem nome de usuário carregado. */
    public static final String USUARIO_PADRAO = "Usuário";

    /** Texto padrão quando não tem email carregado. */
    public static final String EMAIL_PADRAO = "email@exemplo.com";

    /** Texto padrão para campos vazios. */
    public static final String NAO_INFORMADO = "Não informado";
}