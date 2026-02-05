package org.example.ui.profile;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.app.AppConstants;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.UsuarioDTO;
import org.example.session.Sessao;
import org.example.ui.home.TelaPrincipal;
import org.example.util.AvatarUtils;

/**
 * Controlador da tela principal de perfil do usuário
 * Serve como um hub de navegação centralizado exibindo opções de configuração dados pessoais e endereços
 * Apresenta um resumo do usuário logado no cabeçalho
 */
public class TelaPerfil {

    /**
     * Inicializa a interface gráfica construindo o layout de cartões de opção
     * Configura o scroll e aplica os estilos visuais definidos no CSS
     *
     *
     * @param stage O palco principal onde a cena será exibida
     */
    public void start(Stage stage) {
        Label lblTitulo = new Label("");
        lblTitulo.getStyleClass().add("titulo-pagina");

        HBox boxTitulo = new HBox(lblTitulo);
        boxTitulo.setAlignment(Pos.CENTER);
        boxTitulo.setPadding(new Insets(40, 0, 40, 0));

        HBox boxUsuario = criarCabecalhoUsuario(stage);
        VBox boxCards = criarGradeOpcoes();

        VBox layoutPrincipal = new VBox(10, boxTitulo, boxUsuario, boxCards);
        layoutPrincipal.setPadding(new Insets(0, 0, 50, 0));
        layoutPrincipal.setAlignment(Pos.TOP_CENTER);

        StackPane root = new StackPane(layoutPrincipal);
        root.getStyleClass().add("fundo-perfil");
        root.setMinHeight(Region.USE_PREF_SIZE);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll-pane-perfil");

        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);
        Navegacao.configurarJanela(stage, scene, "Meu Perfil", true);
    }

    /**
     * Monta o cabeçalho personalizado com a foto e os dados básicos do usuário
     * Inclui o botão de retorno para a tela principal
     *
     * @param stage Referência ao palco para a navegação do botão voltar
     * @return O container horizontal com as informações do usuário
     */
    private HBox criarCabecalhoUsuario(Stage stage) {
        Button btnVoltar = criarBotaoVoltar(stage);
        UsuarioDTO user = Sessao.getUsuario();

        String nome = extrairNome(user);
        String email = extrairEmail(user);
        String fotoBase64 = user != null ? user.getFotoPerfil() : null;

        ImageView imgAvatar = AvatarUtils.criarAvatar(fotoBase64, AppConstants.AVATAR_MEDIO);

        Label lblNome = new Label(nome);
        lblNome.getStyleClass().add("nome-usuario");

        Label lblEmail = new Label(email);
        lblEmail.getStyleClass().add("email-usuario");

        VBox txtDados = new VBox(2, lblNome, lblEmail);
        txtDados.setAlignment(Pos.CENTER_LEFT);

        HBox container = new HBox(25, btnVoltar, imgAvatar, txtDados);
        container.setAlignment(Pos.CENTER_LEFT);
        container.setPadding(new Insets(0, 0, 50, 150));

        return container;
    }

    private Button criarBotaoVoltar(Stage stage) {
        Button btn = new Button("⬅");
        btn.getStyleClass().add("btn-voltar-verde");
        btn.setOnAction(e -> new TelaPrincipal().start(stage));
        return btn;
    }

    private String extrairNome(UsuarioDTO user) {
        return (user != null && user.getNome() != null)
                ? user.getNome()
                : AppConstants.USUARIO_PADRAO;
    }

    private String extrairEmail(UsuarioDTO user) {
        return (user != null && user.getEmail() != null)
                ? user.getEmail()
                : AppConstants.EMAIL_PADRAO;
    }

    // =========================================================================
    //  GRADE DE OPÇÕES (CARDS)
    // =========================================================================

    /**
     * Organiza as opções de menu em uma grade de cartões clicáveis
     * Define as rotas de navegação para cada funcionalidade do perfil como endereços segurança e dados pessoais
     *
     * @return O container vertical agrupando as linhas de cartões
     */
    private VBox criarGradeOpcoes() {

        // --- C1: Informações Gerais ---
        VBox c1 = criarCard("/images/icon-info.png", "Informações do seu perfil", "Dados pessoais e da conta.");
        c1.setOnMouseClicked(e -> {
            Stage stage = (Stage) c1.getScene().getWindow();
            new TelaInfoPerfil().start(stage);
        });

        // --- C2: Meu Perfil ---
        VBox c2 = criarCard("/images/icon-user.png", "Meu Perfil", "Veja como os outros veem sua conta.");
        c2.setOnMouseClicked(e -> {
            Stage stage = (Stage) c2.getScene().getWindow();

            // Agora chama a tela nova estilizada
            new TelaMeuPerfil().start(stage);
        });

        // --- C3: Endereços ---
        VBox c3 = criarCard("/images/icon-pin.png", "Endereços", "Endereços salvos na sua conta.");
        c3.setOnMouseClicked(e -> {
            Stage stage = (Stage) c3.getScene().getWindow();
            new TelaEnderecos().start(stage);
        });

        // LINHA 1 (3 itens)
        HBox linha1 = new HBox(30);
        linha1.setAlignment(Pos.CENTER);
        linha1.getChildren().addAll(c1, c2, c3);

        // --- C4: Segurança e Privacidade (Unificado) ---
        VBox c4 = criarCard("/images/icon-security.png", "Segurança e Privacidade", "Senha e configuração da conta.");
        c4.setOnMouseClicked(e -> {
            Stage stage = (Stage) c4.getScene().getWindow();
            // Agora abre a tela unificada TelaConfiguracoes
            new TelaConfiguracoes().start(stage);
        });

        // --- C5: Comunicações ---
        VBox c5 = criarCard("/images/icon-chat.png", "Comunicações", "Escolha que tipo de informação você quer receber.");

        // LINHA 2 (2 itens)
        HBox linha2 = new HBox(30);
        linha2.setAlignment(Pos.CENTER);
        linha2.getChildren().addAll(c4, c5);

        VBox grid = new VBox(30, linha1, linha2);
        grid.setAlignment(Pos.TOP_CENTER);
        return grid;
    }

    /**
     * Gera o componente visual de cartão de menu
     * Padroniza o tamanho e o layout interno combinando ícone e texto descritivo
     *
     * @param imagePath Caminho do recurso de ícone
     * @param titulo Texto principal do cartão
     * @param subtitulo Texto secundário explicativo
     * @return O componente VBox configurado como um botão visual
     */
    private VBox criarCard(String imagePath, String titulo, String subtitulo) {
        VBox card = new VBox(15);
        card.getStyleClass().add("card-opcao");
        card.setPrefSize(AppConstants.CARD_LARGURA, AppConstants.CARD_ALTURA);
        card.setMaxSize(AppConstants.CARD_LARGURA, AppConstants.CARD_ALTURA);

        // Cursor de mãozinha para indicar que é clicável
        card.setStyle("-fx-cursor: hand;");

        ImageView iconView = criarIconeCard(imagePath);

        Label lblTitulo = new Label(titulo);
        lblTitulo.getStyleClass().add("titulo-card");
        lblTitulo.setWrapText(true);
        lblTitulo.setAlignment(Pos.CENTER);

        Label lblSub = new Label(subtitulo);
        lblSub.getStyleClass().add("subtitulo-card");
        lblSub.setWrapText(true);
        lblSub.setAlignment(Pos.CENTER);
        lblSub.setMaxWidth(300);

        card.getChildren().addAll(iconView, lblTitulo, lblSub);
        configurarHoverCard(card);

        return card;
    }

    private ImageView criarIconeCard(String imagePath) {
        ImageView iconView = new ImageView();
        try {
            iconView.setImage(new Image(getClass().getResourceAsStream(imagePath)));
            iconView.setFitHeight(48);
            iconView.setFitWidth(48);
            iconView.setPreserveRatio(true);
        } catch (Exception e) {
            System.err.println("⚠️ Ícone não encontrado: " + imagePath);
        }
        return iconView;
    }

    /**
     * Adiciona efeitos visuais de interação ao passar o mouse sobre os cartões
     * Aplica uma leve elevação e sombreamento para destacar o elemento ativo
     *
     * @param card O componente alvo do efeito
     */
    private void configurarHoverCard(VBox card) {
        // Efeito ao passar o mouse
        card.setOnMouseEntered(e -> {
            card.setStyle("-fx-background-color: white; -fx-background-radius: 20; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.15), 10, 0, 0, 5); " +
                    "-fx-scale-x: 1.02; -fx-scale-y: 1.02; -fx-cursor: hand;");
        });

        // Volta ao normal ao sair
        card.setOnMouseExited(e -> {
            card.setStyle("-fx-cursor: hand;"); // Mantém cursor remove efeito
        });
    }

    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-perfil.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("⚠️ Erro ao carregar CSS do perfil");
        }
    }
}