package org.example.ui.componets;

import javafx.animation.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.util.Duration;

/**
 * Componente de layout que permite expandir e recolher conteúdo interno mediante clique
 */
public class CardExpansivel extends VBox {

    private boolean isExpandido = false;
    private final Label lblSeta;
    private final ScrollPane wrapperAnimacao;
    private final Region conteudoInterno;

    /**
     * Inicializa o componente com título e conteúdo oculto
     *
     * @param titulo Texto a ser exibido no cabeçalho
     * @param conteudo Elemento visual que será exibido ao expandir
     */
    public CardExpansivel(String titulo, Region conteudo) {
        this.conteudoInterno = conteudo;
        this.getStyleClass().add("card-opcao-linha");
        this.setPadding(Insets.EMPTY); // O padding fica nos filhos

        // --- 1. Cabeçalho (Sempre visível) ---
        HBox header = new HBox();
        header.setPadding(new Insets(10, 25, 10, 25));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setCursor(javafx.scene.Cursor.HAND);
        header.setOnMouseClicked(e -> alternarExpansao());

        Label lblTexto = new Label(titulo);
        lblTexto.getStyleClass().add("texto-opcao");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblSeta = new Label("›");
        lblSeta.getStyleClass().add("seta-opcao");
        lblSeta.setMinWidth(20);
        lblSeta.setAlignment(Pos.CENTER);

        header.getChildren().addAll(lblTexto, spacer, lblSeta);

        // --- 2. Wrapper de Animação (Esconde o conteúdo) ---
        wrapperAnimacao = new ScrollPane(conteudo);
        wrapperAnimacao.getStyleClass().add("scroll-animacao"); // CSS que esconde barras
        wrapperAnimacao.setFitToWidth(true);
        wrapperAnimacao.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        wrapperAnimacao.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        wrapperAnimacao.setPrefHeight(0); // Começa fechado
        wrapperAnimacao.setMinHeight(0);

        this.getChildren().addAll(header, wrapperAnimacao);
    }

    /**
     * Alterna o estado de expansão do componente executando animações de altura e rotação
     */
    private void alternarExpansao() {
        // Calcula altura necessária (+ margem de segurança)
        double alturaAlvo = isExpandido ? 0 : conteudoInterno.getBoundsInLocal().getHeight() + 40;

        // Animação da Seta
        RotateTransition girarSeta = new RotateTransition(Duration.millis(300), lblSeta);
        girarSeta.setToAngle(isExpandido ? 0 : 90);

        // Animação da Altura
        Timeline deslizar = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(wrapperAnimacao.prefHeightProperty(), wrapperAnimacao.getPrefHeight())),
                new KeyFrame(Duration.millis(350), new KeyValue(wrapperAnimacao.prefHeightProperty(), alturaAlvo, Interpolator.EASE_BOTH))
        );

        ParallelTransition pt = new ParallelTransition(girarSeta, deslizar);
        pt.play();

        isExpandido = !isExpandido;
    }
}