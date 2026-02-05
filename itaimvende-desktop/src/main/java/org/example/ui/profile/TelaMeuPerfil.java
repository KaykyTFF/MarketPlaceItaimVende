package org.example.ui.profile;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.Anuncio;
import org.example.model.UsuarioDTO;
import org.example.service.AnuncioService;
import org.example.session.Sessao;
import org.example.ui.home.TelaPrincipal;
import org.example.util.AvatarUtils;
import org.example.ui.componets.CardAnuncio;

import java.util.List;

/**
 * Controlador da tela de perfil do usuário logado
 * Apresenta um painel de controle pessoal com estatísticas de vendas e gerenciamento visual dos anúncios ativos
 * Utiliza um layout dividido entre uma barra lateral de informações fixas e uma área de conteúdo dinâmico
 */
public class TelaMeuPerfil {

    private final AnuncioService anuncioService = new AnuncioService();
    private Label lblContadorAtivos;
    private Label lblContadorVendas; // <--- 1. Variável para controlar o texto de vendas
    private Label lblContadorTotalTitulo;

    /**
     * Inicializa a construção da interface gráfica definindo a estrutura de layout dividido
     * Configura o painel de rolagem e carrega os estilos CSS necessários para a renderização
     *

     [Image of dashboard layout wireframe]

     *
     * @param stage O palco principal onde a cena será montada
     */
    public void start(Stage stage) {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");

        VBox root = new VBox();
        root.setPadding(new Insets(30));
        root.setSpacing(20);
        root.setAlignment(Pos.TOP_CENTER);

        HBox header = criarCabecalho(stage);

        HBox containerDividido = new HBox(20);
        containerDividido.setAlignment(Pos.TOP_CENTER);
        containerDividido.setMaxWidth(1100);

        VBox sidebar = criarSidebarUsuario();
        sidebar.setMinWidth(300); sidebar.setMaxWidth(300);

        VBox mainContent = criarAreaPrincipal(stage);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        containerDividido.getChildren().addAll(sidebar, mainContent);
        root.getChildren().addAll(header, containerDividido);

        scroll.setContent(root);
        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);

        Navegacao.configurarJanela(stage, scene, "Meu Perfil", true);
    }

    /**
     * Constrói a barra superior de navegação contendo o botão de retorno e o título da seção
     *
     * @param stage Referência necessária para a ação de voltar para a home
     * @return O container horizontal do cabeçalho
     */
    private HBox criarCabecalho(Stage stage) {
        Button btnVoltar = new Button("⬅");
        btnVoltar.getStyleClass().add("btn-voltar-verde");
        btnVoltar.setOnAction(e -> new TelaPrincipal().start(stage));

        Label lblTitulo = new Label("Visão Geral do Perfil");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #59AA59;");

        HBox header = new HBox(20, btnVoltar, lblTitulo);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setMaxWidth(1100);
        return header;
    }

    /**
     * Monta o painel lateral esquerdo com as informações cadastrais do usuário
     * Inclui a renderização do avatar e dados de contato sobre um fundo gráfico estilizado desenhado via código
     *
     * @return O container vertical contendo o cartão de perfil
     */
    private VBox criarSidebarUsuario() {
        UsuarioDTO user = Sessao.getUsuario();
        Canvas canvas = new Canvas(300, 500);
        desenharCurvaFundo(canvas);

        StackPane stack = new StackPane();
        stack.setMinHeight(500); stack.setMaxWidth(300);

        VBox box = new VBox(5);
        box.setPadding(new Insets(25));
        box.setMinHeight(500);

        ImageView avatar = AvatarUtils.criarAvatar(user != null ? user.getFotoPerfil() : null, 100);
        VBox avatarBox = new VBox(10, avatar);
        avatarBox.setAlignment(Pos.CENTER);
        avatarBox.setPadding(new Insets(0, 0, 20, 0));

        Label lblNome = new Label(user != null && user.getNome() != null ? user.getNome() : "Visitante");
        lblNome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        lblNome.setAlignment(Pos.CENTER);

        box.getChildren().addAll(avatarBox, lblNome, new Separator());

        if (user != null) {
            box.getChildren().add(criarLabelDado("📍 Localização",
                    (user.getCidade() != null ? user.getCidade() : "Não informada") +
                            (user.getBairro() != null ? " - " + user.getBairro() : "")));
            box.getChildren().add(criarLabelDado("✉ E-mail", user.getEmail()));
            box.getChildren().add(criarLabelDado("📞 Telefone",
                    user.getTelefone() != null ? user.getTelefone() : "Não informado"));
        }

        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        box.getChildren().add(spacer);
        stack.getChildren().addAll(canvas, box);
        stack.setStyle("-fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 2, 2);");

        return new VBox(stack);
    }

    /**
     * Renderiza os elementos gráficos de fundo no Canvas
     * Utiliza primitivas de desenho vetorial para criar o efeito de curva e sombreamento atrás do avatar
     *
     * @param canvas A superfície de desenho onde os gráficos serão aplicados
     */
    private void desenharCurvaFundo(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.fillRoundRect(0, 0, 300, 500, 15, 15);
        gc.setFill(javafx.scene.paint.Color.web("#34495E"));
        gc.beginPath(); gc.moveTo(0, 500); gc.lineTo(0, 320);
        gc.quadraticCurveTo(120, 440, 300, 500); gc.lineTo(300, 500);
        gc.closePath(); gc.fill();
        gc.setStroke(javafx.scene.paint.Color.web("#59AA59")); gc.setLineWidth(5);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.beginPath(); gc.moveTo(0, 320);
        gc.quadraticCurveTo(120, 440, 300, 500); gc.stroke();
    }

    private VBox criarLabelDado(String t, String v) {
        Label l1 = new Label(t); l1.getStyleClass().add("label-dado-titulo");
        Label l2 = new Label(v); l2.getStyleClass().add("label-dado-valor"); l2.setWrapText(true);
        return new VBox(0, l1, l2);
    }

    /**
     * Organiza a área central de conteúdo dividindo o espaço entre os cartões de estatísticas e a grade de produtos
     * Gerencia a disposição dos elementos de filtro e contadores de topo
     *
     * @param stage Referência necessária para eventuais navegações a partir dos cards
     * @return O container vertical principal
     */
    private VBox criarAreaPrincipal(Stage stage) {
        VBox layout = new VBox(25);

        HBox statsRow = new HBox(15);

        // Card Anúncios Ativos
        VBox cardAtivos = criarCardEstatistica("/images/pc.png", "...", "Anúncios Ativos");
        lblContadorAtivos = (Label) cardAtivos.getChildren().get(1);

        // Card Vendas Concluídas
        VBox cardVendas = criarCardEstatistica("/images/acordo.png", "0", "Vendas Concluídas");
        lblContadorVendas = (Label) cardVendas.getChildren().get(1); // <--- 2. Captura a referência do Label

        statsRow.getChildren().addAll(cardAtivos, cardVendas);

        HBox boxTituloAds = new HBox();
        lblContadorTotalTitulo = new Label("Anúncios Publicados (...)");
        lblContadorTotalTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Region spacer = new Region(); HBox.setHgrow(spacer, Priority.ALWAYS);
        ComboBox<String> cmbFiltro = new ComboBox<>();
        cmbFiltro.getItems().addAll("Mais recentes", "Menor preço");
        cmbFiltro.setValue("Mais recentes");

        boxTituloAds.getChildren().addAll(lblContadorTotalTitulo, spacer, cmbFiltro);
        boxTituloAds.setAlignment(Pos.CENTER_LEFT);

        FlowPane gridAnuncios = new FlowPane();
        gridAnuncios.setHgap(20); gridAnuncios.setVgap(20);

        layout.getChildren().addAll(statsRow, new Separator(), boxTituloAds, gridAnuncios);

        if (Sessao.getUsuario() != null) {
            carregarDadosUsuario(stage, gridAnuncios);
        }

        return layout;
    }

    /**
     * Realiza a busca assíncrona das informações do usuário na camada de serviço
     * Atualiza os contadores de vendas e popula a grade de anúncios na thread de aplicação JavaFX
     *
     *
     * @param stage O palco atual
     * @param grid O painel de fluxo onde os cards de anúncio serão inseridos
     */
    private void carregarDadosUsuario(Stage stage, FlowPane grid) {
        Long userId = Sessao.getUsuario().getId();

        // 1. Carrega Anúncios Ativos
        anuncioService.buscarPorUsuario(userId)
                .thenAccept(lista -> Platform.runLater(() -> {
                    grid.getChildren().clear();

                    int qtd = lista.size();
                    lblContadorAtivos.setText(String.valueOf(qtd));
                    lblContadorTotalTitulo.setText("Anúncios Publicados (" + qtd + ")");

                    if (lista.isEmpty()) {
                        Label vazio = new Label("Você ainda não criou nenhum anúncio.");
                        vazio.setStyle("-fx-font-size: 14px; -fx-text-fill: #777;");
                        grid.getChildren().add(vazio);
                    } else {
                        for (Anuncio a : lista) {
                            grid.getChildren().add(new CardAnuncio(a));
                        }
                    }
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> System.err.println("Erro anúncios: " + ex.getMessage()));
                    return null;
                });

        // 2. Carrega Contagem de Vendas ( <--- 3. A PARTE QUE FALTAVA )
        anuncioService.contarVendasConcluidas(userId)
                .thenAccept(qtd -> Platform.runLater(() -> {
                    lblContadorVendas.setText(String.valueOf(qtd));
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> lblContadorVendas.setText("0"));
                    return null;
                });
    }

    /**
     * Gera o componente visual para exibição de métricas numéricas
     * Combina ícone e rótulos de texto em um layout vertical padronizado para o dashboard
     *
     * @param caminhoIcone Localização do recurso de imagem
     * @param numero Valor inicial a ser exibido
     * @param texto Descrição da métrica
     * @return O card estatístico montado
     */
    private VBox criarCardEstatistica(String caminhoIcone, String numero, String texto) {
        VBox card = new VBox(5);
        card.getStyleClass().add("card-estatistica");

        ImageView icone = new ImageView();
        try {
            icone.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream(caminhoIcone)));
            icone.setFitWidth(50); icone.setFitHeight(50); icone.setPreserveRatio(true);
        } catch (Exception e) {
            Label fallback = new Label("📊");
            fallback.setStyle("-fx-font-size: 32px;");
            card.getChildren().add(fallback);
        }

        Label lblNum = new Label(numero);
        lblNum.getStyleClass().add("numero-estatistica");

        Label lblTxt = new Label(texto);
        lblTxt.getStyleClass().add("texto-estatistica");

        card.getChildren().addAll(icone, lblNum, lblTxt);
        return card;
    }

    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-meuperfil.css").toExternalForm());
        } catch (Exception ignored) {}
    }
}