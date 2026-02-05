package org.example.ui.componets;

import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.model.Anuncio;
import org.example.session.FavoritosManager;
import org.example.ui.produto.TelaDetalhes;

import java.io.ByteArrayInputStream;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Objects;

/**
 * Representação visual resumida de um anúncio para exibição em listas
 * Gerencia a exibição da imagem preço título e interações de favorito
 */
public class CardAnuncio extends VBox {

    private static final double TAMANHO_IMAGEM = 200;
    private static final double TAMANHO_CORACAO = 24;

    private final Anuncio anuncio;
    private ImageView btnHeart;

    // Static para carregar apenas 1 vez na memória, independente de quantos cards existam
    private static Image coracaoBranco;
    private static Image coracaoVermelho;

    /**
     * Constrói o cartão preenchendo os dados visuais com base no modelo
     * Configura também os eventos de clique para navegação
     *
     * @param anuncio O objeto contendo os dados do produto ou doação
     */
    public CardAnuncio(Anuncio anuncio) {
        this.anuncio = anuncio;
        carregarImagensCoracao(); // Carrega as imagens

        setSpacing(2);
        setAlignment(Pos.TOP_CENTER);
        getStyleClass().add("card-produto");
        setCursor(javafx.scene.Cursor.HAND);

        getChildren().addAll(
                criarAreaImagem(),
                criarTitulo(),
                criarPreco(),
                criarFooter()
        );
        setOnMouseClicked(e -> {
            if (e.getTarget() != btnHeart) {
                abrirDetalhes();
            }
        });
    }

    /**
     * Navega para a tela de detalhes completa do produto atual
     */
    private void abrirDetalhes() {
        Stage stage = (Stage) getScene().getWindow();
        new TelaDetalhes().start(stage, anuncio);
    }

    /**
     * Carrega os recursos gráficos do ícone de favorito na memória estática
     * Evita recarregamento de disco a cada nova instância de card
     */
    private void carregarImagensCoracao() {

        if (coracaoBranco == null || coracaoVermelho == null) {
            try {
                coracaoBranco = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/white.png")));
                coracaoVermelho = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/red.png")));
            } catch (Exception e) {
                System.err.println("⚠️ Imagens de coração não encontradas");
            }
        }
    }

    /**
     * Monta o container da imagem principal incluindo recorte arredondado e botão de favorito
     *
     * @return O painel empilhado contendo imagem e botão
     */
    private StackPane criarAreaImagem() {
        StackPane container = new StackPane();
        container.setPrefSize(TAMANHO_IMAGEM, TAMANHO_IMAGEM);
        container.setMinSize(TAMANHO_IMAGEM, TAMANHO_IMAGEM);
        container.setMaxSize(TAMANHO_IMAGEM, TAMANHO_IMAGEM);
        container.setAlignment(Pos.CENTER);

        Rectangle clip = new Rectangle(TAMANHO_IMAGEM, TAMANHO_IMAGEM);
        clip.setArcWidth(25);
        clip.setArcHeight(25);
        container.setClip(clip);

        ImageView imgView = criarImageView();
        if (imgView != null) {
            container.getChildren().add(imgView);
        } else {
            container.setStyle("-fx-background-color: #cccccc;");
        }

        btnHeart = new ImageView();
        btnHeart.setFitWidth(TAMANHO_CORACAO);
        btnHeart.setFitHeight(TAMANHO_CORACAO);
        btnHeart.setPreserveRatio(true);
        btnHeart.setCursor(javafx.scene.Cursor.HAND);
        atualizarCoracao();

        // Hover: mostra vermelho ao passar o mouse
        btnHeart.setOnMouseEntered(e -> {
            if (!FavoritosManager.isFavorito(anuncio)) {
                btnHeart.setImage(coracaoVermelho);
                btnHeart.setOpacity(0.7);
            }
        });

        btnHeart.setOnMouseExited(e -> {
            atualizarCoracao();
            btnHeart.setOpacity(1.0);
        });


        btnHeart.setOnMouseClicked(e -> {
            e.consume(); // Impede que o clique propague para o card

            // 1. Cria a animação de "Pulso"
            ScaleTransition pulse = new ScaleTransition(Duration.millis(100), btnHeart);
            pulse.setFromX(1.0); pulse.setFromY(1.0);
            pulse.setToX(1.3); pulse.setToY(1.3); // Aumenta 30%
            pulse.setCycleCount(2); // Vai e volta
            pulse.setAutoReverse(true);
            pulse.play();

            // 2. Executa a lógica original
            FavoritosManager.alternar(anuncio);
            atualizarCoracao();
        });

        StackPane.setAlignment(btnHeart, Pos.TOP_RIGHT);
        StackPane.setMargin(btnHeart, new Insets(10));
        container.getChildren().add(btnHeart);

        return container;
    }

    /**
     * Atualiza o ícone visual do coração conforme o estado de favorito
     */
    private void atualizarCoracao() {
        if (FavoritosManager.isFavorito(anuncio)) {
            btnHeart.setImage(coracaoVermelho);
        } else {
            btnHeart.setImage(coracaoBranco);
        }
    }

    /**
     * Converte e redimensiona a imagem Base64 do anúncio para exibição
     *
     * @return O componente de imagem configurado ou nulo se não houver foto
     */
    private ImageView criarImageView() {
        if (anuncio.getImagens() == null || anuncio.getImagens().isEmpty()) {
            return null;
        }
        try {
            byte[] imgBytes = Base64.getDecoder().decode(anuncio.getImagens().get(0).getFotoBase64());
            Image img = new Image(new ByteArrayInputStream(imgBytes));
            ImageView view = new ImageView(img);

            double escala = Math.max(TAMANHO_IMAGEM / img.getWidth(), TAMANHO_IMAGEM / img.getHeight());
            view.setFitWidth(img.getWidth() * escala);
            view.setFitHeight(img.getHeight() * escala);
            view.setPreserveRatio(true);
            view.setSmooth(true);

            return view;
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Cria o rótulo do título removendo tags de sistema como DOACAO
     *
     * @return Label formatado com o nome do produto
     */
    private Label criarTitulo() {
        // Remove a tag [DOACAO] do titulo
        String tituloLimpo = anuncio.getTitulo()
                .replace("[DOAÇÃO]", "")
                .replace("[DOACAO]", "")
                .trim();

        Label lbl = new Label(tituloLimpo);
        lbl.getStyleClass().add("card-titulo");
        lbl.setWrapText(true);
        lbl.setMaxWidth(TAMANHO_IMAGEM);
        return lbl;
    }

    /**
     * Gera o rótulo de preço ou o texto indicativo de doação
     *
     * @return Label estilizado com o valor
     */
    private Label criarPreco() {
        // Verifica se é doacao
        if (anuncio.getPreco() == 0.0 || anuncio.getTitulo().toUpperCase().contains("[DOAÇÃO]")) {
            Label lbl = new Label("Doação");
            lbl.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
            return lbl;
        }

        Label lbl = new Label(String.format("R$ %.2f", anuncio.getPreco()));
        lbl.getStyleClass().add("card-preco");
        return lbl;
    }

    /**
     * Monta o rodapé do card contendo a data de criação e localização
     *
     * @return Label com as informações secundárias
     */
    private Label criarFooter() {
        String data = anuncio.getCriadoEm() != null
                ? anuncio.getCriadoEm().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                : "Hoje";
        String local = (anuncio.getCidade() != null ? anuncio.getCidade() : "Local")
                + (anuncio.getEstado() != null ? " - " + anuncio.getEstado() : "");

        Label lbl = new Label(data + "  " + local);
        lbl.getStyleClass().add("card-footer");
        return lbl;
    }
}