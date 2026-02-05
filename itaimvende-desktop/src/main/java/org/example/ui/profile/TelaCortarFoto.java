package org.example.ui.profile;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import org.example.service.FotoPerfilService;
import org.example.util.CropImagemHelper;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Interface gráfica responsável pelo ajuste e corte da foto de perfil
 * Implementa um modal com funcionalidade de zoom e arrasto permitindo ao usuário definir a área visível dentro de uma máscara circular
 */
public class TelaCortarFoto {

    private static final double LARGURA_JANELA = 380;
    private static final double LARGURA_AREA_CROP = 340;
    private static final double ALTURA_AREA_CROP = 280;
    private static final double RAIO_CIRCULO = 130;

    private double inicioX, inicioY;
    private double translateInicialX, translateInicialY;

    private final FotoPerfilService fotoPerfilService = new FotoPerfilService();

    /**
     * Exibe o modal de corte na interface
     * Sobrecarga simplificada que recebe apenas uma ação sem retorno de imagem
     *
     * @param parentContainer O container onde o modal será injetado
     * @param imagemOriginal O arquivo de imagem cru carregado do disco
     * @param aoSalvar Ação a ser executada após a conclusão do processo
     */
    public void showModal(StackPane parentContainer, Image imagemOriginal, Runnable aoSalvar) {
        showModal(parentContainer, imagemOriginal, img -> {
            if (aoSalvar != null) aoSalvar.run();
        });
    }

    /**
     * Constrói e exibe a janela modal completa
     * Configura os controles de zoom arrasto e gerencia o processo assíncrono de salvamento da nova imagem processada
     *
     * @param parentContainer O container onde o modal será injetado
     * @param imagemOriginal O arquivo de imagem cru carregado do disco
     * @param aoSalvarComImagem Callback que recebe a imagem já cortada para atualização imediata na UI
     */
    public void showModal(StackPane parentContainer, Image imagemOriginal, Consumer<Image> aoSalvarComImagem) {
        if (imagemOriginal == null) {
            System.err.println("Erro: Imagem original é nula!");
            return;
        }

        StackPane overlay = criarOverlay();
        VBox modalWindow = criarJanelaModal();

        ImageView imageView = criarImageView(imagemOriginal);
        StackPane areaCrop = criarAreaCrop(imageView);
        Slider sliderZoom = criarSliderZoom(imageView);

        HBox header = criarHeader(() -> parentContainer.getChildren().remove(overlay));

        Button btnSalvar = new Button("Salvar");
        btnSalvar.getStyleClass().add("btn-salvar");

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-cancelar");
        btnCancelar.setOnAction(e -> parentContainer.getChildren().remove(overlay));

        HBox footer = new HBox(15, btnCancelar, btnSalvar);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(10, 0, 0, 0));

        btnSalvar.setOnAction(e -> {
            btnSalvar.setDisable(true);
            btnSalvar.setText("Salvando...");

            Image corte = CropImagemHelper.cropCircular(imageView, RAIO_CIRCULO, LARGURA_AREA_CROP, ALTURA_AREA_CROP);

            CompletableFuture.runAsync(() -> fotoPerfilService.salvarFotoPerfil(corte))
                    .thenRunAsync(() -> {
                        parentContainer.getChildren().remove(overlay);
                        if (aoSalvarComImagem != null) {
                            aoSalvarComImagem.accept(corte);
                        }
                    }, Platform::runLater)
                    .exceptionally(ex -> {
                        Platform.runLater(() -> {
                            btnSalvar.setDisable(false);
                            btnSalvar.setText("Salvar");
                            System.err.println("Erro ao salvar foto: " + ex.getMessage());
                        });
                        return null;
                    });
        });

        HBox boxSlider = new HBox(sliderZoom);
        boxSlider.setAlignment(Pos.CENTER);
        boxSlider.setPadding(new Insets(15, 0, 15, 0));

        configurarArrasto(areaCrop, imageView);

        modalWindow.getChildren().addAll(header, areaCrop, boxSlider, footer);
        overlay.getChildren().add(modalWindow);
        parentContainer.getChildren().add(overlay);
    }

    /**
     * Cria o fundo escurecido que bloqueia a interação com a tela de fundo
     *
     * @return O painel configurado como overlay
     */
    private StackPane criarOverlay() {
        StackPane overlay = new StackPane();
        overlay.getStyleClass().add("modal-overlay");
        return overlay;
    }

    /**
     * Configura o container principal da janela flutuante com as dimensões e espaçamentos definidos
     *
     * @return O painel vertical que agrupa os elementos do modal
     */
    private VBox criarJanelaModal() {
        VBox modal = new VBox(0);
        modal.getStyleClass().add("modal-window");
        modal.setMaxWidth(LARGURA_JANELA);
        modal.setMaxHeight(Region.USE_PREF_SIZE);
        modal.setPadding(new Insets(20));
        return modal;
    }

    private HBox criarHeader(Runnable aoFechar) {
        Label lblTitulo = new Label("Editar imagem");
        lblTitulo.getStyleClass().add("titulo-modal");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnFechar = new Button("✕");
        btnFechar.getStyleClass().add("btn-fechar-modal");
        btnFechar.setOnAction(e -> aoFechar.run());

        HBox header = new HBox(lblTitulo, spacer, btnFechar);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 15, 0));
        return header;
    }

    /**
     * Prepara a visualização da imagem calculando a escala inicial
     * Garante que a imagem cubra toda a área de corte logo na abertura evitando espaços vazios
     *
     * @param imagemOriginal A imagem carregada
     * @return O componente ImageView configurado e centralizado
     */
    private ImageView criarImageView(Image imagemOriginal) {
        ImageView imageView = new ImageView(imagemOriginal);
        imageView.setPreserveRatio(true);
        imageView.setSmooth(true);
        imageView.setCache(true);

        double diametro = RAIO_CIRCULO * 2;
        double scaleParaCirculo = Math.max(diametro / imagemOriginal.getWidth(), diametro / imagemOriginal.getHeight());
        double scaleParaContainer = Math.max(LARGURA_AREA_CROP / imagemOriginal.getWidth(), ALTURA_AREA_CROP / imagemOriginal.getHeight());
        double scaleInit = Math.max(scaleParaCirculo, scaleParaContainer) * 1.05;

        imageView.setFitWidth(imagemOriginal.getWidth() * scaleInit);
        imageView.setFitHeight(imagemOriginal.getHeight() * scaleInit);
        centerImage(imageView);

        return imageView;
    }

    /**
     * Monta a área central onde a imagem é manipulada
     * Sobrepõe a máscara visual e a borda circular sobre a imagem
     *
     * @param imageView A imagem que será manipulada
     * @return O container empilhado com imagem e máscaras
     */
    private StackPane criarAreaCrop(ImageView imageView) {
        StackPane areaCrop = new StackPane();
        areaCrop.setPrefSize(LARGURA_AREA_CROP, ALTURA_AREA_CROP);
        areaCrop.setMinSize(LARGURA_AREA_CROP, ALTURA_AREA_CROP);
        areaCrop.setMaxSize(LARGURA_AREA_CROP, ALTURA_AREA_CROP);
        areaCrop.setStyle("-fx-background-color: #2b2d31;");

        Shape mascara = criarMascara();
        Circle borda = criarBorda();

        areaCrop.getChildren().addAll(imageView, new Group(mascara, borda));
        areaCrop.setClip(new Rectangle(LARGURA_AREA_CROP, ALTURA_AREA_CROP));

        return areaCrop;
    }

    /**
     * Gera a forma geométrica escura que cobre as partes da imagem que serão descartadas
     * Usa subtração de formas para criar o buraco circular transparente
     *
     * @return A forma resultante da máscara
     */
    private Shape criarMascara() {
        double tamanho = Math.max(LARGURA_AREA_CROP, ALTURA_AREA_CROP) * 5;
        Rectangle rect = new Rectangle((LARGURA_AREA_CROP - tamanho) / 2, (ALTURA_AREA_CROP - tamanho) / 2, tamanho, tamanho);
        Circle circulo = new Circle(LARGURA_AREA_CROP / 2, ALTURA_AREA_CROP / 2, RAIO_CIRCULO);

        Shape mascara = Shape.subtract(rect, circulo);
        mascara.setFill(Color.rgb(0, 0, 0, 0.5));
        mascara.setMouseTransparent(true);
        return mascara;
    }

    private Circle criarBorda() {
        Circle borda = new Circle(LARGURA_AREA_CROP / 2, ALTURA_AREA_CROP / 2, RAIO_CIRCULO);
        borda.setFill(Color.TRANSPARENT);
        borda.setStroke(Color.WHITE);
        borda.setStrokeWidth(2);
        borda.setMouseTransparent(true);
        return borda;
    }

    /**
     * Configura a barra de zoom
     * Atualiza a escala da imagem em tempo real e força o recálculo dos limites para manter a imagem dentro do círculo
     *
     * @param imageView A imagem alvo do zoom
     * @return O componente Slider configurado
     */
    private Slider criarSliderZoom(ImageView imageView) {
        Slider slider = new Slider(1.0, 3.0, 1.0);
        slider.getStyleClass().add("slider-zoom");
        slider.setMaxWidth(300);
        slider.valueProperty().addListener((obs, old, val) -> {
            imageView.setScaleX(val.doubleValue());
            imageView.setScaleY(val.doubleValue());
            forceBounds(imageView);
        });
        return slider;
    }

    private HBox criarFooter(Runnable aoCancelar, Runnable aoSalvar) {
        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-cancelar");
        btnCancelar.setOnAction(e -> aoCancelar.run());

        Button btnSalvar = new Button("Salvar");
        btnSalvar.getStyleClass().add("btn-salvar");
        btnSalvar.setOnAction(e -> aoSalvar.run());

        HBox footer = new HBox(15, btnCancelar, btnSalvar);
        footer.setAlignment(Pos.CENTER_RIGHT);
        footer.setPadding(new Insets(10, 0, 0, 0));
        return footer;
    }

    private void centerImage(ImageView iv) {
        iv.setTranslateX((LARGURA_AREA_CROP - iv.getFitWidth()) / 2);
        iv.setTranslateY((ALTURA_AREA_CROP - iv.getFitHeight()) / 2);
    }

    /**
     * Adiciona os ouvintes de mouse para permitir mover a imagem
     * Calcula o deslocamento com base na posição inicial do clique e atualiza a posição da imagem
     *
     * @param area A área sensível ao toque
     * @param imageView A imagem que será movida
     */
    private void configurarArrasto(Pane area, ImageView imageView) {
        area.setOnMousePressed(e -> {
            inicioX = e.getSceneX();
            inicioY = e.getSceneY();
            translateInicialX = imageView.getTranslateX();
            translateInicialY = imageView.getTranslateY();
        });

        area.setOnMouseDragged(e -> {
            imageView.setTranslateX(translateInicialX + e.getSceneX() - inicioX);
            imageView.setTranslateY(translateInicialY + e.getSceneY() - inicioY);
            forceBounds(imageView);
        });
    }

    /**
     * Garante que a imagem nunca saia da área do círculo de corte
     * Se o usuário tentar arrastar para fora ou diminuir demais o zoom a imagem é reposicionada automaticamente para cobrir a borda
     *
     * @param iv A imagem para verificar os limites
     */
    private void forceBounds(ImageView iv) {
        Bounds bounds = iv.getBoundsInParent();
        double centroX = LARGURA_AREA_CROP / 2.0, centroY = ALTURA_AREA_CROP / 2.0;
        double diffX = 0, diffY = 0;

        if (bounds.getMinX() > centroX - RAIO_CIRCULO) diffX = (centroX - RAIO_CIRCULO) - bounds.getMinX();
        else if (bounds.getMaxX() < centroX + RAIO_CIRCULO) diffX = (centroX + RAIO_CIRCULO) - bounds.getMaxX();

        if (bounds.getMinY() > centroY - RAIO_CIRCULO) diffY = (centroY - RAIO_CIRCULO) - bounds.getMinY();
        else if (bounds.getMaxY() < centroY + RAIO_CIRCULO) diffY = (centroY + RAIO_CIRCULO) - bounds.getMaxY();

        iv.setTranslateX(iv.getTranslateX() + diffX);
        iv.setTranslateY(iv.getTranslateY() + diffY);
    }
}