package org.example.ui.componets;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

/**
 * Campo de entrada de senha com funcionalidade de alternar visibilidade
 * Sobrepõe um campo de texto e um de senha para criar o efeito visual
 */
public class CampoSenha extends StackPane {

    private final PasswordField passwordField;
    private final TextField textField;
    private final Button btnOlho;
    private boolean visivel = false;

    /**
     * Inicializa o componente de senha com botão de visualização
     *
     * @param placeholder Texto de dica exibido quando o campo está vazio
     */
    public CampoSenha(String placeholder) {
        this.getStyleClass().add("container-campo-senha");
        this.setAlignment(Pos.CENTER_RIGHT); // Alinha itens para podermos colocar o olho na direita

        // Campo de senha (oculto)
        passwordField = new PasswordField();
        passwordField.setPromptText(placeholder);
        passwordField.getStyleClass().add("input-senha-arredondado");

        // Campo de texto (visível)
        textField = new TextField();
        textField.setPromptText(placeholder);
        textField.getStyleClass().add("input-senha-arredondado");
        textField.setVisible(false); // Começa escondido
        textField.setManaged(false); // Não ocupa espaço quando escondido

        // Sincronizar textos
        textField.textProperty().bindBidirectional(passwordField.textProperty());

        // Botão Olho
        btnOlho = new Button("👁"); // Unicode do olho
        btnOlho.getStyleClass().add("btn-olho");
        // Margem para não ficar em cima do texto
        StackPane.setAlignment(btnOlho, Pos.CENTER_RIGHT);
        StackPane.setMargin(btnOlho, new javafx.geometry.Insets(0, 10, 0, 0));

        btnOlho.setOnAction(e -> alternarVisibilidade());

        this.getChildren().addAll(passwordField, textField, btnOlho);
    }

    /**
     * Alterna o estado de exibição entre mascarado e texto plano
     * Atualiza os ícones e a visibilidade dos campos sobrepostos
     */
    private void alternarVisibilidade() {
        visivel = !visivel;
        if (visivel) {
            textField.setVisible(true);
            textField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            btnOlho.setText("🚫"); // Ícone de olho riscado/fechado
        } else {
            textField.setVisible(false);
            textField.setManaged(false);
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            btnOlho.setText("👁");
        }
    }

    /**
     * Retorna a senha atual independente da visibilidade
     *
     * @return O texto contido no campo de senha
     */
    public String getText() {
        return passwordField.getText();
    }
}