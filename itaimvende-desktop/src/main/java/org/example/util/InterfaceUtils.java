package org.example.util;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Classe utilitária para construção e manipulação de componentes visuais JavaFX
 * Centraliza a criação de labels botões e sobreposições de imagem para manter a consistência visual
 */
public class InterfaceUtils {

    /**
     * Cria um rótulo de texto já com a classe de estilo CSS aplicada
     *
     * @param texto O conteúdo a ser exibido no rótulo
     * @param classeCss O nome da classe de estilo definida no arquivo CSS
     * @return O componente Label configurado
     */
    public static Label styleLabel(String texto, String classeCss) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add(classeCss);
        return lbl;
    }

    /**
     * Gera um botão padronizado com texto estilo e um ícone opcional
     * O botão é configurado para ocupar a largura máxima disponível no container pai
     *
     * @param texto O rótulo do botão
     * @param classeCss A classe de estilo para aparência visual
     * @param iconePath Caminho relativo para o recurso de imagem do ícone
     * @return O botão instanciado e configurado
     */
    public static Button criarBotaoAcao(String texto, String classeCss, String iconePath) {
        Button btn = new Button(texto);
        btn.getStyleClass().add(classeCss);
        btn.setMaxWidth(Double.MAX_VALUE);
        ImageView icone = IconeUtils.carregar(iconePath, 20);
        if (icone != null) btn.setGraphic(icone);
        return btn;
    }

    /**
     * Cria uma camada de sobreposição na cena atual para exibir uma imagem em alta resolução
     * Adiciona um fundo escurecido e um botão de fechar para focar a atenção do usuário no conteúdo
     *
     * @param stage O palco principal onde o overlay será injetado
     * @param base64 A string codificada da imagem a ser renderizada
     */
    public static void abrirImagemTelaCheia(Stage stage, String base64) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
        overlay.setAlignment(Pos.CENTER);

        ImageView fullScreenImage = new ImageView();
        fullScreenImage.setPreserveRatio(true);
        fullScreenImage.setFitWidth(stage.getScene().getWidth() * 0.9);
        fullScreenImage.setFitHeight(stage.getScene().getHeight() * 0.9);
        ImagemUtils.carregarEmImageView(fullScreenImage, base64);

        Button closeBtn = new Button("X");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold; -fx-cursor: hand;");
        StackPane.setAlignment(closeBtn, Pos.TOP_RIGHT);
        StackPane.setMargin(closeBtn, new Insets(30));

        Runnable closeAction = () -> ((Pane) stage.getScene().getRoot()).getChildren().remove(overlay);
        overlay.setOnMouseClicked(e -> closeAction.run());
        closeBtn.setOnAction(e -> closeAction.run());
        fullScreenImage.setOnMouseClicked(e -> e.consume());

        overlay.getChildren().addAll(fullScreenImage, closeBtn);
        ((Pane) stage.getScene().getRoot()).getChildren().add(overlay);
    }
}