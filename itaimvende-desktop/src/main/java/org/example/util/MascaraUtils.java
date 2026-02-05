package org.example.util;

import javafx.application.Platform;
import javafx.scene.control.TextField;

/**
 * Classe utilitária para manipulação de máscaras em componentes de texto JavaFX
 * Centraliza a lógica de formatação em tempo real para documentos datas e contatos
 */
public class MascaraUtils {

    /**
     * Aplica a formatação de Cadastro de Pessoa Física enquanto o usuário digita
     * Restringe a entrada apenas a números e insere automaticamente os pontos e o hífen
     *
     * @param tf O campo de texto alvo da máscara
     */
    public static void aplicarMascaraCPF(TextField tf) {
        tf.textProperty().addListener((obs, oldV, newV) -> {
            if (newV == null || newV.equals(oldV)) return;

            String digitos = newV.replaceAll("[^0-9]", "");
            if (digitos.length() > 11) digitos = digitos.substring(0, 11);

            StringBuilder fmt = new StringBuilder();
            if (digitos.length() > 0) {
                fmt.append(digitos.substring(0, Math.min(3, digitos.length())));
                if (digitos.length() > 3) fmt.append(".").append(digitos.substring(3, Math.min(6, digitos.length())));
                if (digitos.length() > 6) fmt.append(".").append(digitos.substring(6, Math.min(9, digitos.length())));
                if (digitos.length() > 9) fmt.append("-").append(digitos.substring(9));
            }

            String resultado = fmt.toString();
            if (!resultado.equals(tf.getText())) {
                Platform.runLater(() -> {
                    tf.setText(resultado);
                    tf.positionCaret(resultado.length());
                });
            }
        });
    }

    /**
     * Configura o campo para aceitar apenas números e formatar como data dia mês e ano
     * Insere as barras oblíquas automaticamente conforme o progresso da digitação
     *
     * @param tf O campo de texto que receberá a formatação de data
     */
    public static void aplicarMascaraData(TextField tf) {
        tf.textProperty().addListener((obs, oldV, newV) -> {
            if (newV == null || newV.equals(oldV)) return;

            String digitos = newV.replaceAll("[^0-9]", "");
            if (digitos.length() > 8) digitos = digitos.substring(0, 8);

            StringBuilder fmt = new StringBuilder();
            if (digitos.length() > 0) {
                fmt.append(digitos.substring(0, Math.min(2, digitos.length())));
                if (digitos.length() > 2) fmt.append("/").append(digitos.substring(2, Math.min(4, digitos.length())));
                if (digitos.length() > 4) fmt.append("/").append(digitos.substring(4));
            }

            String resultado = fmt.toString();
            if (!resultado.equals(tf.getText())) {
                Platform.runLater(() -> {
                    tf.setText(resultado);
                    tf.positionCaret(resultado.length());
                });
            }
        });
    }

    /**
     * Formata a entrada para o padrão de telefone celular com código de área
     * Adiciona parênteses para o DDD e o hífen separador dos dígitos finais
     *
     * @param tf O campo de texto para aplicação da máscara de telefone
     */
    public static void aplicarMascaraTelefone(TextField tf) {
        tf.textProperty().addListener((obs, oldV, newV) -> {
            if (newV == null || newV.equals(oldV)) return;

            String digitos = newV.replaceAll("[^0-9]", "");
            if (digitos.length() > 11) digitos = digitos.substring(0, 11);

            StringBuilder fmt = new StringBuilder();
            if (digitos.length() > 0) {
                fmt.append("(").append(digitos.substring(0, Math.min(2, digitos.length())));
                if (digitos.length() > 2) {
                    fmt.append(") ").append(digitos.substring(2, Math.min(7, digitos.length())));
                    if (digitos.length() > 7) fmt.append("-").append(digitos.substring(7));
                }
            }

            String resultado = fmt.toString();
            if (!resultado.equals(tf.getText())) {
                Platform.runLater(() -> {
                    tf.setText(resultado);
                    tf.positionCaret(resultado.length());
                });
            }
        });
    }
}