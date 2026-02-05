package org.example.ui.busca;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.app.AppConfig;
import org.example.app.Cabecalho;
import org.example.app.MenuLateral;
import org.example.app.Navegacao;
import org.example.client.AnuncioApi;
import org.example.model.Anuncio;
import org.example.ui.componets.CardAnuncio;
import org.example.ui.produto.TelaDetalhes;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela de busca com ordenação e filtros básicos.
 */
public class TelaBusca {

    private String termoInicial = "";
    private TilePane gradeProdutos;
    private VBox menuLateral;
    private boolean menuAberto = false;

    private Label lblTermoBusca;
    private Label lblContadorResultados;
    private ComboBox<String> cmbOrdenacao;
    private ToggleButton btnFiltrosToggle;

    private VBox containerFiltros;
    private ComboBox<String> cmbCategoria;
    private TextField txtPrecoMin;
    private TextField txtPrecoMax;

    private final AnuncioApi anuncioApi = new AnuncioApi();
    private List<Anuncio> resultadosAtuais = new ArrayList<>();

    public TelaBusca() {}

    /**
     * Cria a tela já com termo inicial.
     *
     * @param termo termo usado na busca inicial
     */
    public TelaBusca(String termo) {
        this.termoInicial = termo;
    }

    /**
     * Abre a tela usando o termo inicial atual.
     *
     * @param stage janela principal
     */
    public void start(Stage stage) {
        start(stage, this.termoInicial);
    }

    /**
     * Monta e exibe a tela de busca.
     *
     * @param stage janela principal
     * @param termo termo da busca
     */
    public void start(Stage stage, String termo) {
        this.termoInicial = termo;

        TextField txtNovaBusca = new TextField(termoInicial);
        txtNovaBusca.setOnAction(e -> executarBuscaComFiltros());

        menuLateral = new MenuLateral().criar(stage, this::alternarMenu);
        menuLateral.setMinWidth(280);
        menuLateral.setMaxWidth(280);
        menuLateral.setTranslateX(-280);

        HBox topo = Cabecalho.criar(stage, txtNovaBusca, this::alternarMenu);

        HBox barraInfo = criarBarraInfo();
        containerFiltros = criarPainelFiltrosExpandivel();
        gradeProdutos = criarGrade();

        VBox conteudo = new VBox(gradeProdutos);
        conteudo.setStyle("-fx-background-color: #f4f4f4;");

        ScrollPane scroll = new ScrollPane(conteudo);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-busca");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox layoutVertical = new VBox(topo, barraInfo, containerFiltros, scroll);

        StackPane root = new StackPane(layoutVertical, menuLateral);
        root.setAlignment(Pos.CENTER_LEFT);

        Scene scene = new Scene(root, AppConfig.LARGURA_INICIAL, AppConfig.ALTURA_INICIAL);
        carregarEstilos(scene);

        Navegacao.configurarJanela(stage, scene, "Busca: " + termoInicial, true);

        executarBuscaComFiltros();
    }

    /**
     * Cria a barra com termo, contador, filtros e ordenação.
     *
     * @return barra superior da busca
     */
    private HBox criarBarraInfo() {
        lblTermoBusca = new Label("\"" + termoInicial + "\"");
        lblTermoBusca.getStyleClass().add("titulo-termo-busca");

        lblContadorResultados = new Label("Carregando...");
        lblContadorResultados.getStyleClass().add("contador-resultados");

        VBox boxTitulos = new VBox(2, lblTermoBusca, lblContadorResultados);
        boxTitulos.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        btnFiltrosToggle = new ToggleButton("Filtros");
        btnFiltrosToggle.getStyleClass().add("btn-filtro-toggle");
        btnFiltrosToggle.setOnAction(e -> alternarPainelFiltros());

        Label lblOrdenar = new Label("Ordenar:");
        lblOrdenar.getStyleClass().add("label-ordenar");

        cmbOrdenacao = new ComboBox<>();
        cmbOrdenacao.getItems().addAll("Mais Relevantes", "Menor Preço", "Maior Preço");
        cmbOrdenacao.setValue("Mais Relevantes");
        cmbOrdenacao.getStyleClass().add("combo-ordenacao");
        cmbOrdenacao.setOnAction(e -> reordenarListaLocalmente());

        HBox boxDireita = new HBox(15, btnFiltrosToggle, lblOrdenar, cmbOrdenacao);
        boxDireita.setAlignment(Pos.CENTER_RIGHT);

        HBox barra = new HBox(boxTitulos, spacer, boxDireita);
        barra.getStyleClass().add("barra-info-busca");
        return barra;
    }

    /**
     * Cria o painel de filtros que abre e fecha.
     *
     * @return container dos filtros
     */
    private VBox criarPainelFiltrosExpandivel() {
        VBox painel = new VBox();
        painel.getStyleClass().add("painel-filtros-topo");

        painel.setPrefHeight(0);
        painel.setMinHeight(0);
        painel.setMaxHeight(0);
        painel.setVisible(false);
        painel.setManaged(false);

        painel.setClip(new javafx.scene.shape.Rectangle(AppConfig.LARGURA_INICIAL, 0));

        VBox boxCat = new VBox();
        boxCat.getStyleClass().add("grupo-filtro");
        Label lblCat = new Label("Categoria");
        lblCat.getStyleClass().add("label-filtro-topo");
        cmbCategoria = new ComboBox<>();
        cmbCategoria.getItems().addAll("Todas", "Eletrônicos", "Moda", "Móveis", "Informática", "Games", "Serviços");
        cmbCategoria.setValue("Todas");
        cmbCategoria.getStyleClass().add("combo-categoria");
        cmbCategoria.setPrefWidth(180);
        boxCat.getChildren().addAll(lblCat, cmbCategoria);

        VBox boxPreco = new VBox();
        boxPreco.getStyleClass().add("grupo-filtro");
        Label lblPreco = new Label("Faixa de Preço");
        lblPreco.getStyleClass().add("label-filtro-topo");

        HBox inputsPreco = new HBox(10);
        txtPrecoMin = new TextField();
        txtPrecoMin.setPromptText("R$ Mín");
        txtPrecoMin.setPrefWidth(100);
        txtPrecoMin.getStyleClass().add("campo-filtro");

        txtPrecoMax = new TextField();
        txtPrecoMax.setPromptText("R$ Máx");
        txtPrecoMax.setPrefWidth(100);
        txtPrecoMax.getStyleClass().add("campo-filtro");

        inputsPreco.getChildren().addAll(txtPrecoMin, txtPrecoMax);
        boxPreco.getChildren().addAll(lblPreco, inputsPreco);

        Button btnAplicar = new Button("Aplicar Filtros");
        btnAplicar.getStyleClass().add("btn-aplicar-filtro");
        btnAplicar.setOnAction(e -> {
            executarBuscaComFiltros();
        });

        HBox linhaCampos = new HBox(20);
        linhaCampos.setAlignment(Pos.BOTTOM_LEFT);
        linhaCampos.setPadding(new Insets(20, 0, 20, 0));
        linhaCampos.getChildren().addAll(boxCat, boxPreco, btnAplicar);

        painel.getChildren().add(linhaCampos);

        painel.widthProperty().addListener((obs, oldVal, newVal) ->
                painel.setClip(new javafx.scene.shape.Rectangle(newVal.doubleValue(), painel.getHeight()))
        );
        painel.heightProperty().addListener((obs, oldVal, newVal) ->
                ((javafx.scene.shape.Rectangle) painel.getClip()).setHeight(newVal.doubleValue())
        );

        return painel;
    }

    /**
     * Abre ou fecha o painel de filtros.
     */
    private void alternarPainelFiltros() {
        boolean abrir = btnFiltrosToggle.isSelected();
        double alturaAlvo = 100.0;

        if (abrir) {
            containerFiltros.setVisible(true);
            containerFiltros.setManaged(true);
            animarAltura(containerFiltros, 0, alturaAlvo);
        } else {
            animarAltura(containerFiltros, containerFiltros.getHeight(), 0, () -> {
                containerFiltros.setVisible(false);
                containerFiltros.setManaged(false);
            });
        }
    }

    /**
     * Anima a altura de um componente.
     *
     * @param node componente alvo
     * @param de altura inicial
     * @param para altura final
     */
    private void animarAltura(Region node, double de, double para) {
        animarAltura(node, de, para, null);
    }

    /**
     * Anima a altura e executa uma ação no fim.
     *
     * @param node componente alvo
     * @param de altura inicial
     * @param para altura final
     * @param onFinished ação final
     */
    private void animarAltura(Region node, double de, double para, Runnable onFinished) {
        javafx.animation.Timeline timeline = new javafx.animation.Timeline();

        javafx.animation.KeyValue kvMin = new javafx.animation.KeyValue(node.minHeightProperty(), para, javafx.animation.Interpolator.EASE_BOTH);
        javafx.animation.KeyValue kvPref = new javafx.animation.KeyValue(node.prefHeightProperty(), para, javafx.animation.Interpolator.EASE_BOTH);
        javafx.animation.KeyValue kvMax = new javafx.animation.KeyValue(node.maxHeightProperty(), para, javafx.animation.Interpolator.EASE_BOTH);

        javafx.animation.KeyFrame kf = new javafx.animation.KeyFrame(Duration.millis(300), kvMin, kvPref, kvMax);

        timeline.getKeyFrames().add(kf);
        if (onFinished != null) {
            timeline.setOnFinished(e -> onFinished.run());
        }
        timeline.play();
    }

    /**
     * Cria a grade onde os cards são renderizados.
     *
     * @return grade de produtos
     */
    private TilePane criarGrade() {
        TilePane grade = new TilePane();
        grade.setHgap(20);
        grade.setVgap(20);
        grade.setPadding(new Insets(30, 40, 50, 40));
        grade.setPrefColumns(4);
        grade.setAlignment(Pos.TOP_LEFT);
        return grade;
    }

    /**
     * Executa a busca usando os filtros atuais.
     */
    private void executarBuscaComFiltros() {
        lblContadorResultados.setText("Filtrando...");
        gradeProdutos.getChildren().clear();

        String categoria = "Todas".equals(cmbCategoria.getValue()) ? null : cmbCategoria.getValue();
        Double min = parseDoubleSafe(txtPrecoMin.getText());
        Double max = parseDoubleSafe(txtPrecoMax.getText());

        anuncioApi.buscarComFiltros(termoInicial, categoria, min, max, 0)
                .thenAccept(resultados -> {
                    this.resultadosAtuais = resultados;
                    Platform.runLater(this::reordenarListaLocalmente);
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> lblContadorResultados.setText("Erro ao buscar."));
                    return null;
                });
    }

    /**
     * Atualiza a grade e os textos da interface.
     *
     * @param resultados lista para renderizar
     */
    private void atualizarInterface(List<Anuncio> resultados) {
        gradeProdutos.getChildren().clear();

        if (resultados.isEmpty()) {
            lblContadorResultados.setText("0 resultados");

            VBox boxVazio = new VBox();
            boxVazio.getStyleClass().add("container-vazio");
            boxVazio.setAlignment(Pos.CENTER);

            Label lblMensagem = new Label("Nenhum anúncio encontrado para \"" + termoInicial + "\"");
            lblMensagem.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #2d3436;");

            boxVazio.getChildren().add(lblMensagem);
            gradeProdutos.getChildren().add(boxVazio);
            gradeProdutos.setAlignment(Pos.TOP_CENTER);
            return;
        }

        gradeProdutos.setAlignment(Pos.TOP_LEFT);
        lblContadorResultados.setText(resultados.size() + " resultados encontrados");

        for (Anuncio a : resultados) {
            CardAnuncio card = new CardAnuncio(a);
            card.setOnMouseClicked(e -> new TelaDetalhes().start((Stage) card.getScene().getWindow(), a));
            gradeProdutos.getChildren().add(card);
        }
    }

    /**
     * Reordena a lista atual e atualiza a grade.
     */
    private void reordenarListaLocalmente() {
        if (resultadosAtuais.isEmpty()) {
            atualizarInterface(resultadosAtuais);
            return;
        }
        List<Anuncio> copia = new ArrayList<>(resultadosAtuais);
        String criterio = cmbOrdenacao.getValue();
        if ("Menor Preço".equals(criterio)) {
            copia.sort((a, b) -> Double.compare(a.getPreco(), b.getPreco()));
        } else if ("Maior Preço".equals(criterio)) {
            copia.sort((a, b) -> Double.compare(b.getPreco(), a.getPreco()));
        }
        atualizarInterface(copia);
    }

    /**
     * Converte texto para Double, retornando null quando inválido.
     *
     * @param texto valor digitado
     * @return número ou null
     */
    private Double parseDoubleSafe(String texto) {
        try { return Double.parseDouble(texto.replace(",", ".")); } catch (Exception e) { return null; }
    }

    /**
     * Abre ou fecha o menu lateral.
     */
    private void alternarMenu() {
        javafx.animation.TranslateTransition t = new javafx.animation.TranslateTransition(Duration.millis(300), menuLateral);
        t.setToX(menuAberto ? -280 : 0);
        menuAberto = !menuAberto;
        t.play();
    }

    /**
     * Carrega os CSS usados na tela.
     *
     * @param scene cena atual
     */
    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-busca.css").toExternalForm());
        } catch (Exception ignored) {}
    }
}
