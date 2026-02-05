package org.example.app;

import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.ui.home.TelaPrincipal;

/**
 * Layout base das telas do sistema.
 * Centraliza o uso do cabeçalho e do menu lateral.
 */
public class LayoutPadrao {

    private VBox menuLateral;
    private boolean menuAberto = false;

    /**
     * Cria a cena padrão envolvendo o conteúdo da tela
     * com cabeçalho e menu lateral.
     */
    public Scene criarCena(Stage stage, Region conteudoEspecifico) {

        // Menu lateral começa escondido fora da tela
        menuLateral = new MenuLateral().criar(stage, this::alternarMenu);
        menuLateral.setMinWidth(280);
        menuLateral.setMaxWidth(280);
        menuLateral.setTranslateX(-280);

        // Campo de busca usado no cabeçalho
        TextField txtBusca = new TextField();
        txtBusca.setOnAction(e -> {
            try {
                new TelaPrincipal().start(stage);
            } catch (Exception ex) {
            }
        });

        // Cabeçalho da aplicação
        HBox topo = Cabecalho.criar(stage, txtBusca, this::alternarMenu);

        // Conteúdo principal da tela
        VBox layoutConteudo = new VBox(topo, conteudoEspecifico);
        VBox.setVgrow(conteudoEspecifico, Priority.ALWAYS);
        layoutConteudo.setStyle("-fx-background-color: #f0f2f5;");

        // StackPane permite que o menu fique sobre o conteúdo
        StackPane root = new StackPane(layoutConteudo, menuLateral);
        root.setAlignment(Pos.CENTER_LEFT);
        StackPane.setAlignment(menuLateral, Pos.CENTER_LEFT);

        Scene scene = new Scene(
                root,
                AppConfig.LARGURA_INICIAL,
                AppConfig.ALTURA_INICIAL
        );

        // CSS global da aplicação
        try {
            scene.getStylesheets()
                    .add(getClass().getResource("/styles/styles.css").toExternalForm());
        } catch (Exception e) {
        }

        return scene;
    }

    /**
     * Abre ou fecha o menu lateral com animação.
     */
    private void alternarMenu() {
        TranslateTransition transition =
                new TranslateTransition(Duration.millis(300), menuLateral);

        if (menuAberto) {
            transition.setToX(-280);
            menuAberto = false;
        } else {
            transition.setToX(0);
            menuAberto = true;
        }

        transition.play();
    }
}