package org.example.ui.produto;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.Anuncio;
import org.example.model.Endereco;
import org.example.ui.componets.DialogoSelecaoEndereco;
import org.example.ui.home.TelaPrincipal;
import org.example.util.ImagemUtils;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Essa é a tela principal de cadastro e edição.
 * Ela cuida de tudo: formulário, upload de fotos e validação se é uma venda nova ou edição de algo existente.
 */
public class TelaVender {

    private final VenderController controller = new VenderController();

    // UI Components
    private TextField txtTitulo, txtPreco, txtMarca, txtModelo, txtCor, txtTamanho, txtTipo;
    private TextField txtInputTag;
    private FlowPane containerTagsVisuais;
    private TextArea txtDescricao;
    private RadioButton rbDoacao;
    private ComboBox<String> cmbCategoria, cmbCondicao;
    private Label lblLocTxt;
    private String cidadeAtual = "";
    private String cepAtual = "";
    private String bairroAtual = "";

    // Containers de Imagem (Dinâmicos)
    private VBox containerImagens;
    private StackPane areaFotoDestaque;
    private FlowPane gridMiniaturas;

    // Estado de Edição
    private Anuncio anuncioParaEditar;

    // --- MÉTODOS PÚBLICOS DE INICIALIZAÇÃO ---

    /**
     * Se a gente vier da tela de Meus Anúncios, esse método recebe os dados
     * pra gente saber que é uma edição e não um cadastro novo.
     */
    public void prepararParaEdicao(Anuncio anuncio) {
        this.anuncioParaEditar = anuncio;
    }

    /**
     * Monta a tela inteira. Verifica sessão, cria o layout de duas colunas (fotos na esquerda, dados na direita)
     * e decide se preenche os campos ou deixa tudo em branco.
     *
     */
    public void start(Stage stage) {
        if (!controller.validarSessao(stage)) return;

        inicializarInputs();

        HBox boxTitulo = criarCabecalho(stage);

        // A estrutura visual da galeria começa vazia
        VBox colunaEsquerda = criarCardImagens(stage);

        VBox colunaDireita = new VBox(25);
        colunaDireita.getChildren().addAll(criarCardDadosBasicos(), criarCardInferiorUnificado());
        HBox.setHgrow(colunaDireita, Priority.ALWAYS);

        HBox containerPrincipal = new HBox(40, colunaEsquerda, colunaDireita);
        containerPrincipal.setAlignment(Pos.TOP_CENTER);
        containerPrincipal.setPadding(new Insets(0, 100, 30, 100));
        containerPrincipal.setFillHeight(false);

        VBox boxBotao = criarBotaoAcao(stage);

        VBox layoutConteudo = new VBox(boxTitulo, containerPrincipal, boxBotao);
        layoutConteudo.getStyleClass().add("fundo-pagina");
        layoutConteudo.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(layoutConteudo);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: #D9D9D9; -fx-background-color: #D9D9D9;");
        carregarEstilos(layoutConteudo);

        Scene scene = new LayoutPadrao().criarCena(stage, scrollPane);
        Navegacao.configurarJanela(stage, scene, "Criar/Editar Anúncio", true);


        // Se tiver anuncio para editar, a gente preenche tudo e bloqueia o que não pode mudar
        if (this.anuncioParaEditar != null) {
            preencherCamposParaEdicao();
        }

        // Atualiza a galeria visualmente. Se for edição, puxa as fotos que já existiam
        atualizarGaleriaVisual(stage);
    }

    /**
     * Aqui é onde a mágica da edição acontece.
     * A gente preenche os inputs e trava campos críticos para segurança, tipo preço e título.
     *
     */
    private void preencherCamposParaEdicao() {
        // Prepara o controller
        controller.configurarEdicao(anuncioParaEditar);

        // Adiciona aquele alerta vermelho no topo pra avisar que a edição é restrita
        if (txtTitulo.getParent() instanceof VBox) {
            VBox cardDados = (VBox) txtTitulo.getParent();
            if (!cardDados.getChildren().contains(lblAlertaEdicao)) {
                cardDados.getChildren().add(0, criarAlertaEdicao());
            }
        }

        // Bloqueia o título pra evitar fraude, tipo o cara anunciar um iPhone e depois mudar pra caixa do iPhone
        txtTitulo.setText(anuncioParaEditar.getTitulo());
        bloquearCampo(txtTitulo);

        // Descrição tá liberada pra corrigir erros de digitação
        txtDescricao.setText(anuncioParaEditar.getDescricao());

        // Lógica de Preço e Doação
        if (anuncioParaEditar.getPreco() == null || anuncioParaEditar.getPreco() == 0.0) {
            rbDoacao.setSelected(true);
            txtPreco.setText("");
        } else {
            rbDoacao.setSelected(false);
            txtPreco.setText(String.valueOf(anuncioParaEditar.getPreco()));
        }

        // Trava a mudança de tipo de venda
        rbDoacao.setDisable(true);
        bloquearCampo(txtPreco);

        // Trava categoria e condição também
        cmbCategoria.setValue(anuncioParaEditar.getCategoria());
        cmbCategoria.setDisable(true);
        cmbCategoria.setStyle("-fx-opacity: 0.95; -fx-background-color: #e9ecef;");

        cmbCondicao.setValue(anuncioParaEditar.getTipo());
        cmbCondicao.setDisable(true);
        cmbCondicao.setStyle("-fx-opacity: 0.95; -fx-background-color: #e9ecef;");

        // Atualiza a UI da localização
        this.cidadeAtual = anuncioParaEditar.getCidade();
        String locTexto = cidadeAtual;
        if (anuncioParaEditar.getBairro() != null && !anuncioParaEditar.getBairro().isEmpty()) {
            this.bairroAtual = anuncioParaEditar.getBairro();
            locTexto += " (" + bairroAtual + ")";
        }
        lblLocTxt.setText(locTexto);

        // Recupera os detalhes técnicos e as tags que vêm numa string formatada do banco
        if (anuncioParaEditar.getDetalhes() != null && !anuncioParaEditar.getDetalhes().isEmpty()) {
            String[] detalhes = anuncioParaEditar.getDetalhes().split("\\|");

            for (String item : detalhes) {
                String[] par = item.split(":");
                if (par.length == 2) {
                    String chave = par[0].trim();
                    String valor = par[1].trim();

                    switch (chave) {
                        case "Marca": txtMarca.setText(valor); break;
                        case "Modelo": txtModelo.setText(valor); break;
                        case "Cor": txtCor.setText(valor); break;
                        case "Tamanho": txtTamanho.setText(valor); break;
                        case "Tipo": txtTipo.setText(valor); break;
                        case "Etiquetas":
                            for (String tag : valor.split(",")) {
                                if (controller.adicionarTag(tag.trim())) {
                                    adicionarTagVisual(tag.trim());
                                }
                            }
                            break;
                    }
                }
            }
        }
    }

    // Label cacheada pra não criar várias vezes
    private Label lblAlertaEdicao;

    // Cria o aviso visual bonitinho
    private Label criarAlertaEdicao() {
        if (lblAlertaEdicao == null) {
            lblAlertaEdicao = new Label("🔒 Edição Restrita: Para sua segurança, Título, Preço e Categoria não podem ser alterados.");
            lblAlertaEdicao.setStyle("""
                -fx-text-fill: #721c24; 
                -fx-background-color: #f8d7da; 
                -fx-border-color: #f5c6cb; 
                -fx-border-radius: 5; 
                -fx-background-radius: 5; 
                -fx-padding: 10; 
                -fx-font-size: 13px;
                -fx-alignment: center;
            """);
            lblAlertaEdicao.setMaxWidth(Double.MAX_VALUE);
            lblAlertaEdicao.setAlignment(Pos.CENTER);
        }
        return lblAlertaEdicao;
    }

    // Aplica aquele estilo cinza de campo desabilitado mas legível
    private void bloquearCampo(TextField campo) {
        campo.setDisable(true);
        campo.setStyle("""
            -fx-opacity: 1.0; 
            -fx-text-fill: #333333; 
            -fx-background-color: #f2f2f2; 
            -fx-border-color: #cccccc; 
            -fx-border-style: dashed;
            -fx-border-radius: 5;
            -fx-font-weight: bold;
        """);
    }

    // --- GALERIA DE IMAGENS ---

    /**
     * Monta a área esquerda com a foto grande e as miniaturas.
     */
    private VBox criarCardImagens(Stage stage) {
        containerImagens = new VBox(15);
        containerImagens.getStyleClass().add("card-padrao");
        containerImagens.setPadding(new Insets(20));
        containerImagens.setPrefWidth(380);
        containerImagens.setMinWidth(380);

        // Área da foto principal
        areaFotoDestaque = new StackPane();
        areaFotoDestaque.setPrefSize(340, 260);
        areaFotoDestaque.getStyleClass().add("area-foto");

        // Grid para as miniaturas embaixo
        gridMiniaturas = new FlowPane();
        gridMiniaturas.setHgap(10);
        gridMiniaturas.setVgap(10);
        gridMiniaturas.setAlignment(Pos.CENTER_LEFT);

        Button btnAddFotos = new Button("Selecionar Fotos (Máx 10)");
        btnAddFotos.getStyleClass().add("btn-editar-pequeno");
        btnAddFotos.setMaxWidth(Double.MAX_VALUE);
        btnAddFotos.setOnAction(e -> selecionarMultiplasImagens(stage));

        Label lblPlaceholder = new Label("Nenhuma foto selecionada");
        lblPlaceholder.setStyle("-fx-text-fill: #999;");
        areaFotoDestaque.getChildren().add(lblPlaceholder);
        areaFotoDestaque.setOnMouseClicked(e -> selecionarMultiplasImagens(stage));

        containerImagens.getChildren().addAll(areaFotoDestaque, gridMiniaturas, new Separator(), btnAddFotos, criarSecaoLocalizacao());
        return containerImagens;
    }

    /**
     * Abre a janela do sistema pra escolher os arquivos.
     */
    private void selecionarMultiplasImagens(Stage stage) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg"));
        List<File> arquivos = fc.showOpenMultipleDialog(stage);

        if (arquivos != null && !arquivos.isEmpty()) {
            boolean adicionou = controller.adicionarImagens(arquivos);
            if (adicionou) {
                atualizarGaleriaVisual(stage);
            }
        }
    }

    /**
     * Redesenha as fotos na tela baseada na lista atual do controller.
     * Cuida de mostrar a foto principal e gerar os botões de remover em cada miniatura.
     */
    private void atualizarGaleriaVisual(Stage stage) {
        List<String> imagens = controller.getImagens();

        areaFotoDestaque.getChildren().clear();
        gridMiniaturas.getChildren().clear();

        // Se não tiver imagem, mostra o placeholder com ícone de câmera
        if (imagens.isEmpty()) {
            Label icon = new Label("📷");
            icon.getStyleClass().add("icone-camera");
            Label texto = new Label("Adicionar Fotos");
            texto.setStyle("-fx-text-fill: #777;");
            VBox placeholder = new VBox(5, icon, texto);
            placeholder.setAlignment(Pos.CENTER);
            areaFotoDestaque.getChildren().add(placeholder);
            areaFotoDestaque.setStyle("-fx-cursor: hand; -fx-background-color: #EDEDED; -fx-border-style: dashed;");
            return;
        }

        // A primeira foto da lista vai pro destaque
        String base64Principal = imagens.get(0);
        ImageView imgViewPrincipal = criarImageView(base64Principal, 340, 260);
        Button btnRemoverPrincipal = criarBotaoRemover(stage, 0);
        StackPane.setAlignment(btnRemoverPrincipal, Pos.TOP_RIGHT);
        StackPane.setMargin(btnRemoverPrincipal, new Insets(5));

        areaFotoDestaque.getChildren().addAll(imgViewPrincipal, btnRemoverPrincipal);
        areaFotoDestaque.setStyle("-fx-cursor: default; -fx-border-style: none;");

        // Cria as miniaturas para o restante
        for (int i = 1; i < imagens.size(); i++) {
            int indexAtual = i;
            StackPane slot = new StackPane();
            slot.setPrefSize(75, 75);

            ImageView thumb = criarImageView(imagens.get(i), 75, 75);
            Button btnRemover = criarBotaoRemover(stage, indexAtual);
            StackPane.setAlignment(btnRemover, Pos.TOP_RIGHT);

            slot.getChildren().addAll(thumb, btnRemover);
            gridMiniaturas.getChildren().add(slot);
        }
    }

    private ImageView criarImageView(String base64, double w, double h) {
        Image img = ImagemUtils.base64ToImage(base64);
        ImageView iv = new ImageView(img);
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        iv.setPreserveRatio(true);
        Rectangle clip = new Rectangle(w, h);
        clip.setArcWidth(10);
        clip.setArcHeight(10);
        iv.setClip(clip);
        return iv;
    }

    private Button criarBotaoRemover(Stage stage, int index) {
        Button btn = new Button("X");
        btn.setStyle("-fx-background-color: rgba(0,0,0,0.6); -fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 10px; -fx-background-radius: 50; -fx-min-width: 20; -fx-min-height: 20; -fx-padding: 0; -fx-cursor: hand;");
        btn.setOnAction(e -> {
            controller.removerImagem(index);
            atualizarGaleriaVisual(stage);
        });
        return btn;
    }

    // --- SELETOR DE TAGS ---

    /**
     * Cria aquele campo onde a pessoa digita e a tag vira um chip visual.
     */
    private VBox criarSeletorDeTags() {
        VBox container = new VBox(8);
        HBox inputBox = new HBox(10);
        inputBox.setAlignment(Pos.CENTER_LEFT);

        txtInputTag = criarInputCinza("Etiquetas (Digite e Enter ou +)");
        HBox.setHgrow(txtInputTag, Priority.ALWAYS);

        Button btnAddTag = new Button("+");
        btnAddTag.setStyle("-fx-background-color: #59AA59; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-cursor: hand; -fx-font-size: 14px;");
        btnAddTag.setPrefWidth(40);
        btnAddTag.setPrefHeight(40);

        Runnable actionAddTag = () -> {
            String text = txtInputTag.getText();
            if (controller.adicionarTag(text)) {
                adicionarTagVisual(text.trim());
                txtInputTag.clear();
            }
        };

        btnAddTag.setOnAction(e -> actionAddTag.run());
        txtInputTag.setOnKeyPressed(e -> { if (e.getCode() == KeyCode.ENTER) actionAddTag.run(); });

        inputBox.getChildren().addAll(txtInputTag, btnAddTag);

        containerTagsVisuais = new FlowPane();
        containerTagsVisuais.setHgap(8);
        containerTagsVisuais.setVgap(8);
        containerTagsVisuais.getStyleClass().add("container-tags");

        container.getChildren().addAll(inputBox, containerTagsVisuais);
        return container;
    }

    private void adicionarTagVisual(String tagText) {
        HBox chip = new HBox(5);
        chip.getStyleClass().add("tag-chip");
        chip.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(tagText);
        lbl.getStyleClass().add("tag-text");
        Label btnRemove = new Label("✕");
        btnRemove.getStyleClass().add("tag-remove-btn");
        btnRemove.setOnMouseClicked(e -> {
            controller.removerTag(tagText);
            containerTagsVisuais.getChildren().remove(chip);
        });
        chip.getChildren().addAll(lbl, btnRemove);
        containerTagsVisuais.getChildren().add(chip);
    }

    // --- CARDS DE DADOS ---

    /**
     * Agrupa os dropdowns e os detalhes extras num painel expansível pra não poluir a tela.
     */
    private VBox criarCardInferiorUnificado() {
        VBox card = new VBox(0);
        card.getStyleClass().add("card-padrao");
        card.setPadding(new Insets(0));

        VBox areaDropdowns = new VBox(15);
        areaDropdowns.setPadding(new Insets(25, 40, 25, 40));
        areaDropdowns.getChildren().addAll(cmbCategoria, cmbCondicao);

        VBox corpoDetalhes = new VBox(15);
        corpoDetalhes.setPadding(new Insets(20));
        corpoDetalhes.setStyle("-fx-background-color: #f0f0f0;");

        Label lblObs = new Label("Opcional. Limite: 20 tags");
        lblObs.setStyle("-fx-text-fill: #888; -fx-font-size: 11px; -fx-padding: -10 0 0 5;");

        corpoDetalhes.getChildren().addAll(
                txtMarca, criarSeletorDeTags(), lblObs, txtModelo, txtCor, txtTamanho, txtTipo
        );

        TitledPane tpMaisDetalhes = new TitledPane("MAIS DETALHES", corpoDetalhes);
        tpMaisDetalhes.setExpanded(false);
        tpMaisDetalhes.setAnimated(true);
        tpMaisDetalhes.getStyleClass().add("titled-pane-custom");

        card.getChildren().addAll(areaDropdowns, tpMaisDetalhes);
        return card;
    }

    private VBox criarCardDadosBasicos() {
        VBox card = new VBox(20);
        card.getStyleClass().add("card-padrao");
        card.setPadding(new Insets(40));
        VBox boxPreco = new VBox(8, txtPreco, rbDoacao);
        card.getChildren().addAll(txtTitulo, txtDescricao, boxPreco);
        return card;
    }

    // --- LOCALIZAÇÃO ---

    /**
     * Mostra o endereço e o botão pra abrir o modal de seleção.
     */
    private VBox criarSecaoLocalizacao() {
        lblLocTxt = new Label(cidadeAtual.isEmpty() ? "Não definida" : cidadeAtual);
        lblLocTxt.getStyleClass().add("texto-comum");
        Button btn = new Button("EDITAR");
        btn.getStyleClass().add("btn-editar-pequeno");
        btn.setOnAction(e -> abrirDialogoLoc());
        VBox box = new VBox(5, new Label("Localização"), lblLocTxt, btn);
        box.setPadding(new Insets(20, 0, 0, 0));
        ((Label)box.getChildren().get(0)).getStyleClass().add("titulo-secao");
        return box;
    }

    private void abrirDialogoLoc() {

        Stage stageAtual = (Stage) txtTitulo.getScene().getWindow();

        DialogoSelecaoEndereco dialog = new DialogoSelecaoEndereco(stageAtual);
        java.util.Optional<Endereco> resultado = dialog.showAndWait();

        resultado.ifPresent(end -> {
            this.cidadeAtual = end.getCidade();
            this.bairroAtual = end.getBairro();

            // Atualiza o texto visual
            String locTexto = cidadeAtual;
            if (bairroAtual != null && !bairroAtual.isEmpty()) {
                locTexto += " (" + bairroAtual + ")";
            }
            lblLocTxt.setText(locTexto);
        });
    }

    // --- AÇÃO PRINCIPAL ---

    private VBox criarBotaoAcao(Stage stage) {
        // Muda o texto do botão pra ficar coerente
        String textoBotao = (anuncioParaEditar != null) ? "ATUALIZAR ANÚNCIO" : "ANUNCIAR";

        Button btn = new Button(textoBotao);
        btn.getStyleClass().add("btn-anunciar-grande");
        btn.setOnAction(e -> acaoAnunciar(stage));

        VBox box = new VBox(btn); box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20, 0, 50, 0));
        return box;
    }

    /**
     * Junta tudo num pacote só e manda pro controller resolver a chamada da API.
     */
    private void acaoAnunciar(Stage stage) {
        Map<String, String> extrasUI = new HashMap<>();
        extrasUI.put("Marca", txtMarca.getText());
        extrasUI.put("Modelo", txtModelo.getText());
        extrasUI.put("Cor", txtCor.getText());
        extrasUI.put("Tamanho", txtTamanho.getText());
        extrasUI.put("Tipo", txtTipo.getText());

        controller.anunciar(stage, txtTitulo.getText(), txtPreco.getText(), txtDescricao.getText(),
                rbDoacao.isSelected(), cmbCategoria.getValue(), cmbCondicao.getValue(),
                cidadeAtual, cepAtual, extrasUI);
    }

    // --- UI HELPERS ---

    private void inicializarInputs() {
        txtTitulo = criarInput("Título do Anúncio");
        txtPreco = criarInput("Preço (R$)");
        txtDescricao = new TextArea();
        txtDescricao.setPromptText("Descrição detalhada...");
        txtDescricao.setWrapText(true);
        txtDescricao.setPrefRowCount(6);
        txtDescricao.getStyleClass().add("text-area-padrao");

        txtMarca = criarInputCinza("Marca");
        txtModelo = criarInputCinza("Modelo");
        txtCor = criarInputCinza("Cor");
        txtTamanho = criarInputCinza("Tamanho (Ex: P, M, 42)");
        txtTipo = criarInputCinza("Tipo (Ex: Original, Réplica)");

        rbDoacao = new RadioButton("Doação");
        rbDoacao.setStyle("-fx-text-fill: #555; -fx-font-size: 14px;");
        rbDoacao.setOnAction(e -> {
            boolean isDoacao = rbDoacao.isSelected();
            txtPreco.setDisable(isDoacao);
            if (isDoacao) txtPreco.setText("");
            txtPreco.setPromptText(isDoacao ? "Grátis (Doação)" : "Preço (R$)");
        });

        cmbCategoria = criarCombo("CATEGORIA", "Eletrônicos", "Móveis", "Serviços", "Veículos", "Roupas");
        cmbCondicao = criarCombo("CONDIÇÃO", "Novo", "Usado", "Recondicionado");
    }

    private HBox criarCabecalho(Stage stage) {
        Button btn = new Button("⬅"); btn.getStyleClass().add("btn-voltar");
        btn.setOnAction(e -> new TelaPrincipal().start(stage));
        String tituloTela = (anuncioParaEditar != null) ? "Editar Anúncio" : "Criar Anúncio";
        Label lbl = new Label(tituloTela); lbl.getStyleClass().add("titulo-tela");
        HBox box = new HBox(20, btn, lbl); box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(30, 0, 20, 100));
        return box;
    }

    private TextField criarInput(String p) { TextField t = new TextField(); t.setPromptText(p); t.setPrefHeight(45); t.getStyleClass().add("input-padrao"); return t; }
    private TextField criarInputCinza(String p) { TextField t = new TextField(); t.setPromptText(p); t.setPrefHeight(40); t.setStyle("-fx-background-color: #e0e0e0; -fx-background-radius: 20; -fx-border-color: transparent; -fx-padding: 0 15;"); return t; }
    private ComboBox<String> criarCombo(String p, String... i) { ComboBox<String> c = new ComboBox<>(); c.getItems().addAll(i); c.setPromptText(p); c.setMaxWidth(Double.MAX_VALUE); c.setPrefHeight(45); c.getStyleClass().add("combo-verde"); return c; }
    private void carregarEstilos(VBox l) { try { l.getStylesheets().add(getClass().getResource("/styles/styles-vender.css").toExternalForm()); } catch (Exception ignored) {} }
}