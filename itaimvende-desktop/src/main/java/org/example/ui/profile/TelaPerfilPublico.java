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
import org.example.ui.componets.CardAnuncio;
import org.example.ui.home.TelaPrincipal;
import org.example.util.AvatarUtils;

/**
 * Interface que exibe o perfil público de um vendedor para outros usuários
 * Mostra informações limitadas de contato estatísticas de vendas e a vitrine de produtos ativos do vendedor
 */
public class TelaPerfilPublico {

    private final AnuncioService anuncioService = new AnuncioService();
    private final UsuarioDTO usuario;

    private Label lblContadorAtivos;
    private Label lblContadorVendas; // Variável para controlar o texto de vendas
    private Label lblContadorTotalTitulo;

    /**
     * Instancia a tela recebendo os dados do usuário a ser visualizado
     *
     * @param usuario O DTO contendo as informações públicas do vendedor
     */
    public TelaPerfilPublico(UsuarioDTO usuario) {
        this.usuario = usuario;
    }

    /**
     * Configura e exibe a interface gráfica do perfil público
     * Segue a mesma estrutura visual do perfil privado mas com restrições de edição
     *
     * @param stage O palco principal onde a cena será exibida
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
        sidebar.setMinWidth(300);
        sidebar.setMaxWidth(300);

        VBox mainContent = criarAreaPrincipal(stage);
        HBox.setHgrow(mainContent, Priority.ALWAYS);

        containerDividido.getChildren().addAll(sidebar, mainContent);
        root.getChildren().addAll(header, containerDividido);

        scroll.setContent(root);
        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);

        Navegacao.configurarJanela(stage, scene, "Perfil de " + usuario.getNome(), true);
    }

    /**
     * Cria a barra de topo com navegação e identificação da tela
     *
     * @param stage Referência para o botão de voltar
     * @return O container do cabeçalho
     */
    private HBox criarCabecalho(Stage stage) {
        Button btnVoltar = new Button("⬅");
        btnVoltar.getStyleClass().add("btn-voltar-verde");
        btnVoltar.setOnAction(e -> new TelaPrincipal().start(stage));

        Label lblTitulo = new Label("Perfil do Vendedor");
        lblTitulo.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #59AA59;");

        HBox header = new HBox(20, btnVoltar, lblTitulo);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setMaxWidth(1100);
        return header;
    }

    /**
     * Monta o painel lateral com os dados do vendedor
     * Diferente do perfil privado este painel oculta dados sensíveis como email completo e telefone direto
     *
     * @return O container com as informações públicas
     */
    private VBox criarSidebarUsuario() {
        Canvas canvas = new Canvas(300, 500);
        desenharCurvaFundo(canvas);

        StackPane stack = new StackPane();
        stack.setMinHeight(500);
        stack.setMaxWidth(300);

        VBox box = new VBox(5);
        box.setPadding(new Insets(25));
        box.setMinHeight(500);

        ImageView avatar = AvatarUtils.criarAvatar(usuario.getFotoPerfil(), 100);
        VBox avatarBox = new VBox(10, avatar);
        avatarBox.setAlignment(Pos.CENTER);
        avatarBox.setPadding(new Insets(0, 0, 20, 0));

        Label lblNome = new Label(usuario.getNome() != null ? usuario.getNome() : "Vendedor");
        lblNome.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #333;");
        lblNome.setAlignment(Pos.CENTER);

        box.getChildren().addAll(avatarBox, lblNome, new Separator());

        box.getChildren().add(criarLabelDado("📍 Localização",
                (usuario.getCidade() != null ? usuario.getCidade() : "Não informada") +
                        (usuario.getBairro() != null ? " - " + usuario.getBairro() : "")));

        Label lblEmailPrivado = new Label("Disponível após contato");
        lblEmailPrivado.setStyle("-fx-font-size: 12px; -fx-text-fill: #888;");
        VBox emailBox = new VBox(0);
        Label lblEmailTitulo = new Label("✉ E-mail");
        lblEmailTitulo.getStyleClass().add("label-dado-titulo");
        emailBox.getChildren().addAll(lblEmailTitulo, lblEmailPrivado);
        box.getChildren().add(emailBox);

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        box.getChildren().add(spacer);

        stack.getChildren().addAll(canvas, box);
        stack.setStyle("-fx-background-radius: 15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 2, 2);");

        return new VBox(stack);
    }

    /**
     * Desenha o fundo decorativo do cartão de perfil usando Canvas
     *
     * @param canvas A superfície de desenho
     */
    private void desenharCurvaFundo(Canvas canvas) {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(javafx.scene.paint.Color.WHITE);
        gc.fillRoundRect(0, 0, 300, 500, 15, 15);
        gc.setFill(javafx.scene.paint.Color.web("#34495E"));
        gc.beginPath();
        gc.moveTo(0, 500);
        gc.lineTo(0, 320);
        gc.quadraticCurveTo(120, 440, 300, 500);
        gc.lineTo(300, 500);
        gc.closePath();
        gc.fill();
        gc.setStroke(javafx.scene.paint.Color.web("#59AA59"));
        gc.setLineWidth(5);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.beginPath();
        gc.moveTo(0, 320);
        gc.quadraticCurveTo(120, 440, 300, 500);
        gc.stroke();
    }

    private VBox criarLabelDado(String t, String v) {
        Label l1 = new Label(t);
        l1.getStyleClass().add("label-dado-titulo");
        Label l2 = new Label(v);
        l2.getStyleClass().add("label-dado-valor");
        l2.setWrapText(true);
        return new VBox(0, l1, l2);
    }

    /**
     * Organiza a área principal com os cartões de estatísticas e a lista de produtos
     *
     * @param stage Referência para navegação nos cards de produto
     * @return O container vertical principal
     */
    private VBox criarAreaPrincipal(Stage stage) {
        VBox layout = new VBox(25);

        HBox statsRow = new HBox(15);

        // Card Ativos
        VBox cardAtivos = criarCardEstatistica("/images/pc.png", "...", "Anúncios Ativos");
        lblContadorAtivos = (Label) cardAtivos.getChildren().get(1);

        // Card Vendas
        VBox cardVendas = criarCardEstatistica("/images/acordo.png", "0", "Vendas Concluídas");
        lblContadorVendas = (Label) cardVendas.getChildren().get(1); // Captura referência

        statsRow.getChildren().addAll(cardAtivos, cardVendas);

        HBox boxTituloAds = new HBox();
        lblContadorTotalTitulo = new Label("Anúncios Publicados (...)");
        lblContadorTotalTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        ComboBox<String> cmbFiltro = new ComboBox<>();
        cmbFiltro.getItems().addAll("Mais recentes", "Menor preço");
        cmbFiltro.setValue("Mais recentes");

        boxTituloAds.getChildren().addAll(lblContadorTotalTitulo, spacer, cmbFiltro);
        boxTituloAds.setAlignment(Pos.CENTER_LEFT);

        FlowPane gridAnuncios = new FlowPane();
        gridAnuncios.setHgap(20);
        gridAnuncios.setVgap(20);

        layout.getChildren().addAll(statsRow, new Separator(), boxTituloAds, gridAnuncios);

        carregarAnunciosDoUsuario(stage, gridAnuncios);

        return layout;
    }

    /**
     * Busca os anúncios e estatísticas do usuário alvo e atualiza a interface
     * Executa as chamadas de rede em paralelo para melhorar a performance de carregamento
     *
     * @param stage O palco atual
     * @param grid O painel onde os produtos serão listados
     */
    private void carregarAnunciosDoUsuario(Stage stage, FlowPane grid) {
        // 1. Carrega Anúncios
        anuncioService.buscarPorUsuario(usuario.getId())
                .thenAccept(lista -> Platform.runLater(() -> {
                    grid.getChildren().clear();

                    int qtd = lista.size();
                    lblContadorAtivos.setText(String.valueOf(qtd));
                    lblContadorTotalTitulo.setText("Anúncios Publicados (" + qtd + ")");

                    if (lista.isEmpty()) {
                        Label vazio = new Label("Este vendedor não possui anúncios ativos.");
                        vazio.setStyle("-fx-font-size: 14px; -fx-text-fill: #777;");
                        grid.getChildren().add(vazio);
                    } else {
                        for (Anuncio a : lista) {
                            grid.getChildren().add(new CardAnuncio(a));
                        }
                    }
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        System.err.println("Erro ao carregar anuncios: " + ex.getMessage());
                        lblContadorAtivos.setText("-");
                    });
                    return null;
                });

        // 2. Carrega Contagem de Vendas
        anuncioService.contarVendasConcluidas(usuario.getId())
                .thenAccept(qtd -> Platform.runLater(() -> {
                    lblContadorVendas.setText(String.valueOf(qtd));
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> lblContadorVendas.setText("0"));
                    return null;
                });
    }

    private VBox criarCardEstatistica(String caminhoIcone, String numero, String texto) {
        VBox card = new VBox(5);
        card.getStyleClass().add("card-estatistica");

        ImageView icone = new ImageView();
        try {
            icone.setImage(new javafx.scene.image.Image(getClass().getResourceAsStream(caminhoIcone)));
            icone.setFitWidth(50);
            icone.setFitHeight(50);
            icone.setPreserveRatio(true);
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