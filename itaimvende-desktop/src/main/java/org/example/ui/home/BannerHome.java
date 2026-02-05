package org.example.ui.home;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.animation.FadeTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Componente de interface responsável pelo carrossel de imagens na tela inicial
 * Gerencia a navegação automática e manual entre os banners promocionais
 * Aplica efeitos visuais de transição e indicadores de progresso
 */
public class BannerHome {

    // Lista de caminhos das imagens
    private final List<String> banners = new ArrayList<>();
    private int indiceAtual = 0;

    // Elementos da UI
    private ImageView imgBanner;
    private HBox containerIndicadores;
    private Timeline timeline;

    /**
     * Constrói a estrutura visual do carrossel incluindo botões de navegação e indicadores
     * Inicializa o temporizador para rotação automática das imagens
     *
     * @param stage O palco principal da aplicação para referência de layout
     * @return O container vertical contendo o banner completo
     */
    public VBox criar(Stage stage) {
        carregarDados(); // Carrega os caminhos das imagens

        // Botão Esquerdo
        Button btnEsq = new Button("❮");
        btnEsq.getStyleClass().add("btn-nav-banner");
        btnEsq.setOnAction(e -> { pararTimer(); voltarSlide(); });

        // O Card Central (Agora é só uma área de imagem)
        StackPane areaBanner = criarAreaBanner();

        // Botão Direito
        Button btnDir = new Button("❯");
        btnDir.getStyleClass().add("btn-nav-banner");
        btnDir.setOnAction(e -> { pararTimer(); proximoSlide(); });

        // Wrapper (Botão <  Banner  > Botão)
        HBox wrapperCarrossel = new HBox(20, btnEsq, areaBanner, btnDir);
        wrapperCarrossel.getStyleClass().add("container-banner-wrapper");
        wrapperCarrossel.setAlignment(Pos.CENTER);

        // Indicadores (Barrinhas em baixo)
        containerIndicadores = new HBox();
        containerIndicadores.getStyleClass().add("indicador-container");
        atualizarIndicadores();

        // Raiz
        VBox root = new VBox(wrapperCarrossel, containerIndicadores);
        root.setAlignment(Pos.CENTER);

        // Inicia
        iniciarTimer();
        atualizarConteudoUI();

        return root;
    }

    /**
     * Configura o container de exibição da imagem com recorte arredondado e dimensões fixas
     * Garante que o layout não quebre mesmo se a imagem demorar a carregar
     *
     * @return StackPane configurado com a View da imagem
     */
    private StackPane criarAreaBanner() {
        StackPane container = new StackPane();
        // Tamanho fixo para garantir que o layout não quebre
        container.setPrefSize(1000, 220);
        container.setMaxSize(1000, 220);

        // CSS para o fundo cinza (caso não tenha imagem) e bordas
        container.getStyleClass().add("banner-card-vazio");

        // Configuração da Imagem
        imgBanner = new ImageView();
        imgBanner.setFitWidth(1000);
        imgBanner.setFitHeight(220);
        imgBanner.setPreserveRatio(false); // Estica para preencher o retângulo exato
        imgBanner.setSmooth(true);

        // Aplica o recorte arredondado na imagem e no container
        Rectangle clip = new Rectangle(1000, 220);
        clip.setArcWidth(20);
        clip.setArcHeight(20);
        container.setClip(clip);

        container.getChildren().add(imgBanner);
        return container;
    }

    /**
     * Popula a lista de banners com os caminhos dos recursos estáticos
     */
    private void carregarDados() {
        // Coloca os caminhos do banners
        banners.add("/images/banner1.png");
        banners.add("/images/banner2.png");
        banners.add("/images/banner3.png");
    }

    /**
     * Atualiza a imagem exibida com base no índice atual da lista
     * Verifica se o recurso existe antes de tentar renderizar para evitar erros visuais
     */
    private void atualizarConteudoUI() {
        if (banners.isEmpty()) return;

        String path = banners.get(indiceAtual);
        try {
            var stream = getClass().getResourceAsStream(path);
            if (stream != null) {
                Image novaImagem = new Image(stream);
                animarTrocaBanner(novaImagem);
            } else {
                imgBanner.setImage(null); // Mostra o fundo cinza do CSS
            }
        } catch (Exception e) {
            imgBanner.setImage(null);
        }
        atualizarIndicadores();
    }

    /**
     * Executa a transição visual entre os banners combinando efeitos de transparência e deslocamento lateral
     * Cria uma sensação de fluidez na troca de slides
     *
     * @param novaImagem O objeto Image que será exibido após a animação
     */
    private void animarTrocaBanner(Image novaImagem) {
        // Animação de Fade Out (desaparece)
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), imgBanner);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        // Animação de Slide (desliza para esquerda)
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), imgBanner);
        slideOut.setFromX(0);
        slideOut.setToX(-100); // Desliza 100px para esquerda

        // Quando terminar o fade out, troca a imagem
        fadeOut.setOnFinished(e -> {
            imgBanner.setImage(novaImagem);
            imgBanner.setTranslateX(100); // Começa 100px à direita

            // Animação de Fade In (aparece)
            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), imgBanner);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);

            // Animação de Slide In (desliza para posição)
            TranslateTransition slideIn = new TranslateTransition(Duration.millis(300), imgBanner);
            slideIn.setFromX(100);
            slideIn.setToX(0);

            fadeIn.play();
            slideIn.play();
        });

        fadeOut.play();
        slideOut.play();
    }

    private void proximoSlide() {
        indiceAtual = (indiceAtual + 1) % banners.size();
        atualizarConteudoUI();
    }

    private void voltarSlide() {
        indiceAtual = (indiceAtual - 1 + banners.size()) % banners.size();
        atualizarConteudoUI();
    }

    /**
     * Redesenha a barra de progresso inferior destacando o item ativo no momento
     */
    private void atualizarIndicadores() {
        containerIndicadores.getChildren().clear();
        for (int i = 0; i < banners.size(); i++) {
            Rectangle rect = new Rectangle(25, 4); // Barrinha
            rect.setArcWidth(4); rect.setArcHeight(4); // Arredonda a barrinha
            rect.getStyleClass().add(i == indiceAtual ? "indicador-ativo" : "indicador-inativo");
            containerIndicadores.getChildren().add(rect);
        }
    }

    /**
     * Inicia o ciclo de rotação automática dos banners
     */
    private void iniciarTimer() {
        timeline = new Timeline(new KeyFrame(Duration.seconds(5), e -> proximoSlide()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Pausa e reinicia o temporizador quando o usuário interage manualmente
     * Garante que a imagem não mude imediatamente após o usuário clicar
     */
    private void pararTimer() {
        if (timeline != null) {
            timeline.stop();
            timeline.playFromStart();
        }
    }
}