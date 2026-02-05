package org.example.ui.favoritos;

import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.app.Cabecalho;
import org.example.app.MenuLateral;
import org.example.model.Anuncio;
import org.example.session.FavoritosManager;
import org.example.ui.componets.CardAnuncio;
import org.example.ui.home.TelaPrincipal;

import java.util.List;

/**
 * Tela responsável por listar todos os anúncios marcados como favoritos pelo usuário
 * Utiliza um layout de grade responsiva e permite navegação rápida para os detalhes dos produtos
 */
public class TelaFavoritos {

    private TilePane gridFavoritos;
    private StackPane root;
    private VBox menuLateral;
    private boolean menuAberto = false;

    /**
     * Configura e exibe a cena principal dos favoritos no palco da aplicação
     * Inicializa a estrutura de sobreposição para o menu lateral e carrega o CSS
     *
     * @param stage Janela principal onde a interface será renderizada
     */
    public void start(Stage stage) {
        root = new StackPane();

        VBox mainContent = new VBox();
        mainContent.setStyle("-fx-background-color: #E8E8E8;");

        TextField txtBusca = new TextField();
        HBox cabecalho = Cabecalho.criar(stage, txtBusca, () -> toggleMenu(stage));

        VBox conteudo = criarConteudo(stage);
        VBox.setVgrow(conteudo, Priority.ALWAYS);

        mainContent.getChildren().addAll(cabecalho, conteudo);
        root.getChildren().add(mainContent);

        Scene scene = new Scene(root, 970, 630);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
        } catch (Exception ignored) {}

        stage.setTitle("ItaimVende - Favoritos");
        stage.setScene(scene);
        stage.show();

        registrarListeners();
    }

    /**
     * Gerencia a animação de abertura e fechamento do menu lateral
     * Desliza o painel para dentro ou fora da tela dependendo do estado atual
     *
     * @param stage Referência ao palco para passar aos componentes de navegação
     */
    private void toggleMenu(Stage stage) {
        if (menuAberto) {
            // Animação de fechar (slide para esquerda)
            TranslateTransition fechar = new TranslateTransition(Duration.millis(250), menuLateral);
            fechar.setToX(-280);
            fechar.setOnFinished(e -> {
                root.getChildren().remove(menuLateral);
                menuAberto = false;
            });
            fechar.play();
        } else {
            menuLateral = new MenuLateral().criar(stage, () -> toggleMenu(stage));

            menuLateral.setMaxWidth(280);
            menuLateral.setMinWidth(280);
            menuLateral.setTranslateX(-280); // Começa fora da tela

            StackPane.setAlignment(menuLateral, Pos.TOP_LEFT);
            root.getChildren().add(menuLateral);

            // Animação de abrir (slide para direita)
            TranslateTransition abrir = new TranslateTransition(Duration.millis(250), menuLateral);
            abrir.setToX(0);
            abrir.play();

            menuAberto = true;
        }
    }

    /**
     * Constrói a área central da tela contendo o título e a grade de produtos
     * Configura o botão de voltar para retornar à tela principal
     *
     * @param stage Necessário para a navegação do botão voltar
     * @return O container vertical com todo o conteúdo montado
     */
    private VBox criarConteudo(Stage stage) {
        VBox container = new VBox(15);
        container.setPadding(new Insets(20, 40, 20, 40));
        container.setAlignment(Pos.TOP_LEFT);

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Button btnVoltar = new Button("⬅");
        btnVoltar.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 18px; " +
                "-fx-background-radius: 50; -fx-min-width: 36; -fx-min-height: 36; -fx-cursor: hand;");
        btnVoltar.setOnAction(e -> new TelaPrincipal().start(stage));

        Label titulo = new Label("Favoritos");
        titulo.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333;");

        header.getChildren().addAll(btnVoltar, titulo);

        gridFavoritos = new TilePane();
        gridFavoritos.setHgap(20);
        gridFavoritos.setVgap(20);
        gridFavoritos.setPadding(new Insets(15, 0, 0, 0));
        gridFavoritos.setPrefColumns(4);
        gridFavoritos.setAlignment(Pos.TOP_LEFT);

        carregarFavoritos();

        ScrollPane scroll = new ScrollPane(gridFavoritos);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        container.getChildren().addAll(header, scroll);
        return container;
    }

    /**
     * Busca a lista de anúncios salvos na sessão e popula a grade visual
     * Caso a lista esteja vazia exibe uma mensagem informativa ao usuário
     */
    private void carregarFavoritos() {
        gridFavoritos.getChildren().clear();

        List<Anuncio> favoritos = FavoritosManager.getFavoritos();

        if (favoritos.isEmpty()) {
            Label vazio = new Label("Nenhum favorito ainda");
            vazio.setStyle("-fx-text-fill: #888; -fx-font-size: 16px;");
            gridFavoritos.getChildren().add(vazio);
        } else {
            for (Anuncio anuncio : favoritos) {
                CardAnuncio card = new CardAnuncio(anuncio);
                gridFavoritos.getChildren().add(card);
            }
        }
    }

    /**
     * Configura observadores para manter a tela atualizada em tempo real
     * Garante que se um item for removido a interface reflita a mudança imediatamente
     */
    private void registrarListeners() {
        FavoritosManager.registrarOnAdd(a -> carregarFavoritos());
        FavoritosManager.registrarOnRemove(a -> carregarFavoritos());
    }
}