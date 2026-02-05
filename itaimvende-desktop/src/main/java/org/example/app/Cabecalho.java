package org.example.app;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import org.example.model.UsuarioDTO;
import org.example.session.FotoPerfilObserver;
import org.example.session.Sessao;
import org.example.ui.busca.TelaBusca;
import org.example.ui.chat.TelaChatUnificada;
import org.example.ui.home.TelaPrincipal;
import org.example.ui.produto.TelaMeusAnuncios;
import org.example.ui.produto.TelaVender;
import org.example.ui.profile.TelaNotificacoes;
import org.example.ui.profile.TelaPerfil;
import org.example.util.AvatarUtils;

/**
 * Cabeçalho do app (topo da tela).
 * Tem menu, logo, busca e atalhos (meus anúncios, vender, sino, chat e perfil).
 */
public class Cabecalho {

    /**
     * Cria o cabeçalho usando um TextField externo (quando a tela já tem a busca).
     *
     * @param stage stage principal
     * @param txtBuscaExterno campo de busca (pode ser null)
     * @return HBox do cabeçalho
     */
    public static HBox criar(Stage stage, TextField txtBuscaExterno) {
        return criar(stage, txtBuscaExterno, null);
    }

    /**
     * Cria o cabeçalho completo.
     *
     * @param stage stage principal
     * @param txtBuscaExterno campo de busca (pode ser null)
     * @param acaoMenu ação opcional do botão menu (hamburguer)
     * @return HBox do cabeçalho
     */
    public static HBox criar(Stage stage, TextField txtBuscaExterno, Runnable acaoMenu) {
        HBox boxEsquerda = criarBoxEsquerda(stage, acaoMenu);
        StackPane boxBusca = criarBoxBusca(stage, txtBuscaExterno);
        HBox boxDireita = criarBoxDireita(stage);

        Region spacerEsq = new Region();
        HBox.setHgrow(spacerEsq, Priority.ALWAYS);

        Region spacerDir = new Region();
        HBox.setHgrow(spacerDir, Priority.ALWAYS);

        HBox header = new HBox(10);
        header.getStyleClass().add("header-container");
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(10, 20, 10, 20));

        // CSS do header fica num arquivo separado
        carregarEstilos(header);

        header.getChildren().addAll(boxEsquerda, spacerEsq, boxBusca, spacerDir, boxDireita);
        return header;
    }

    /**
     * Cria a parte da esquerda do header (menu + logo).
     *
     * @param stage stage principal
     * @param acaoMenu ação do botão de menu (pode ser null)
     * @return HBox da esquerda
     */
    private static HBox criarBoxEsquerda(Stage stage, Runnable acaoMenu) {
        Button btnMenu = new Button("☰");
        btnMenu.getStyleClass().add("btn-menu-hamburguer");
        btnMenu.setOnAction(e -> {
            if (acaoMenu != null) acaoMenu.run();
        });

        ImageView logoView = criarLogo(stage);

        HBox box = new HBox(15, btnMenu, logoView);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    /**
     * Cria a logo do header e configura o clique para voltar para a tela principal.
     *
     * @param stage stage principal
     * @return ImageView da logo
     */
    private static ImageView criarLogo(Stage stage) {
        ImageView logoView = new ImageView();
        try {
            logoView.setImage(new Image(Cabecalho.class.getResourceAsStream("/images/header1-logo.png")));
            logoView.setFitHeight(45);
            logoView.setPreserveRatio(true);
            logoView.setCursor(javafx.scene.Cursor.HAND);
        } catch (Exception e) {
            System.err.println("⚠️ Logo não encontrada");
        }
        logoView.setOnMouseClicked(e -> new TelaPrincipal().start(stage));
        return logoView;
    }

    /**
     * Cria a parte central do header (campo de busca + botão lupa).
     *
     * @param stage stage principal
     * @param txtBuscaExterno campo de busca que pode vir pronto de fora
     * @return StackPane com busca e lupa
     */
    private static StackPane criarBoxBusca(Stage stage, TextField txtBuscaExterno) {
        TextField txtBusca = (txtBuscaExterno != null) ? txtBuscaExterno : new TextField();
        txtBusca.setPromptText("Buscar produtos, marcas e muito mais...");
        txtBusca.getStyleClass().add("campo-busca-header");

        // Função de busca reaproveitada no Enter e no botão lupa
        Runnable fazerBusca = () -> {
            String termo = txtBusca.getText();
            if (termo != null && !termo.trim().isEmpty()) {
                new TelaBusca(termo).start(stage);
            }
        };

        txtBusca.setOnAction(e -> fazerBusca.run());

        Button btnLupa = new Button("🔍");
        btnLupa.getStyleClass().add("btn-lupa-header");
        btnLupa.setTooltip(new Tooltip("Pesquisar"));
        btnLupa.setOnAction(e -> fazerBusca.run());

        StackPane container = new StackPane();
        container.setAlignment(Pos.CENTER_RIGHT);
        container.getChildren().addAll(txtBusca, btnLupa);
        StackPane.setMargin(btnLupa, new Insets(0, 5, 0, 0));

        HBox.setHgrow(container, Priority.ALWAYS);
        container.setMaxWidth(600);

        return container;
    }

    /**
     * Cria a parte da direita do header (atalhos e perfil).
     *
     * @param stage stage principal
     * @return HBox da direita
     */
    private static HBox criarBoxDireita(Stage stage) {
        // --- 1. BOTÃO MEUS ANÚNCIOS (Com ícone mega.png) ---
        Button btnMeusAnuncios = new Button("Meus Anúncios");
        btnMeusAnuncios.getStyleClass().add("btn-texto-nav");

        try {
            // Carrega o ícone do megafone
            ImageView iconMega = new ImageView(new Image(Cabecalho.class.getResourceAsStream("/images/mega.png")));
            iconMega.setFitHeight(18);
            iconMega.setFitWidth(18);
            iconMega.setPreserveRatio(true);

            // Configura o ícone dentro do botão
            btnMeusAnuncios.setGraphic(iconMega);
            btnMeusAnuncios.setGraphicTextGap(8);
            btnMeusAnuncios.setContentDisplay(ContentDisplay.LEFT);
        } catch (Exception e) {
            System.err.println("⚠️ Ícone mega.png não encontrado em /resources/images/");
        }

        btnMeusAnuncios.setOnAction(e -> new TelaMeusAnuncios().start(stage));

        // --- 2. BOTÃO VENDER ---
        Button btnVender = new Button("Vender");
        btnVender.getStyleClass().add("btn-vender-header");
        btnVender.setOnAction(e -> new TelaVender().start(stage));

        // --- 3. BOTÃO NOTIFICAÇÕES (SINO) ---
        Button btnSino = criarBotaoImagem("/images/icon-sino.png", 24);
        btnSino.setOnAction(e -> new TelaNotificacoes().start(stage));

        // --- 4. BOTÃO CHAT ---
        Button btnChat = criarBotaoImagem("/images/chati.png", 24);
        btnChat.setOnAction(e -> {
            new TelaChatUnificada().start(stage);
        });

        // --- 5. BOTÃO PERFIL ---
        Button btnPerfil = criarBotaoPerfil(stage);

        HBox box = new HBox(15, btnMeusAnuncios, btnVender, btnSino, btnChat, btnPerfil);
        box.setAlignment(Pos.CENTER_RIGHT);
        return box;
    }

    /**
     * Cria o botão do perfil com o avatar do usuário.
     * Também registra o observer pra atualizar a foto quando o usuário troca no perfil.
     *
     * @param stage stage principal
     * @return botão do perfil
     */
    private static Button criarBotaoPerfil(Stage stage) {
        Button btn = new Button();
        btn.getStyleClass().add("btn-imagem-icone");

        UsuarioDTO user = Sessao.getUsuario();
        String fotoBase64 = user != null ? user.getFotoPerfil() : null;
        int tamanhoAvatar = 45;

        ImageView imgPerfil = AvatarUtils.criarAvatar(fotoBase64, tamanhoAvatar);

        btn.setGraphic(imgPerfil);
        btn.setOnAction(e -> new TelaPerfil().start(stage));

        // Atualiza a imagem do header se a foto do perfil for alterada
        FotoPerfilObserver.registrar(novaImagem -> {
            if (novaImagem != null) {
                imgPerfil.setImage(novaImagem);
            }
        });

        return btn;
    }

    /**
     * Cria um botão só com imagem (ícone).
     * Se não achar o recurso, mostra um fallback simples.
     *
     * @param caminhoRecurso caminho do ícone em resources
     * @param altura tamanho do ícone
     * @return botão configurado
     */
    private static Button criarBotaoImagem(String caminhoRecurso, int altura) {
        Button btn = new Button();
        btn.getStyleClass().add("btn-imagem-icone");
        try {
            ImageView img = new ImageView(new Image(Cabecalho.class.getResourceAsStream(caminhoRecurso)));
            img.setFitHeight(altura);
            img.setFitWidth(altura);
            img.setPreserveRatio(true);
            btn.setGraphic(img);
        } catch (Exception e) {
            btn.setText("●"); // Fallback visual
        }
        return btn;
    }

    /**
     * Carrega o CSS do header.
     *
     * @param header container do header
     */
    private static void carregarEstilos(HBox header) {
        try {
            header.getStylesheets().add(Cabecalho.class.getResource("/styles/styles-header.css").toExternalForm());
        } catch (Exception e) {
            // Ignora
        }
    }
}