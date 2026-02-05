package org.example.ui.componets;

import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Componente reutilizável de formulário contendo rótulo e caixa de entrada
 * Facilita a criação de linhas de input padronizadas na interface
 */
public class CampoFormulario extends VBox {

    private final TextField campo;

    /**
     * Instancia um novo campo de formulário vertical
     *
     * @param labelTexto O texto a ser exibido acima do campo
     * @param isSenha Define se o campo deve ocultar os caracteres digitados
     */
    public CampoFormulario(String labelTexto, boolean isSenha) {
        setSpacing(5);
        setMaxWidth(320);

        Label label = new Label(labelTexto);
        label.getStyleClass().add("label-campo");

        if (isSenha) {
            campo = new PasswordField();} else {
            campo = new TextField();
        }
        campo.getStyleClass().add("campo-texto");

        getChildren().addAll(label, campo);
    }

    /**
     * Recupera o controle JavaFX original para manipulação avançada
     *
     * @return O objeto TextField ou PasswordField interno
     */
    public TextField getCampo() {
        return campo;
    }

    /**
     * Obtém o conteúdo textual inserido pelo usuário
     *
     * @return A String contida no campo
     */
    public String getTexto() {
        return campo.getText();
    }
}