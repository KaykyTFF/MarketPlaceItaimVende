package org.example.app;

import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Centraliza a troca de telas e mantém o comportamento da janela consistente.
 * A ideia é não repetir esse ajuste de tamanho em toda tela.
 */
public class Navegacao {

    /**
     * Configura o Stage com a nova Scene.
     * Mantém o tamanho que o usuário deixou quando a janela já estava aberta.
     *
     * @param stage stage principal
     * @param scene nova cena
     * @param titulo título da tela
     * @param maximizadoPadrao se deve abrir maximizado quando for a primeira tela
     */
    public static void configurarJanela(Stage stage, Scene scene, String titulo, boolean maximizadoPadrao) {
        stage.setTitle(titulo + " - " + AppConfig.NOME_APP);

        // Guarda o estado atual antes de trocar a cena
        boolean estavaVisivel = stage.isShowing();
        boolean estavaMaximizado = stage.isMaximized();
        double larguraAtual = stage.getWidth();
        double alturaAtual = stage.getHeight();

        // Troca a cena
        stage.setScene(scene);

        // Mantém um tamanho mínimo pra não quebrar layout
        stage.setMinWidth(AppConfig.LARGURA_MINIMA);
        stage.setMinHeight(AppConfig.ALTURA_MINIMA);

        // Se já estava aberta, tenta manter o tamanho que o usuário deixou
        if (estavaVisivel) {
            stage.setWidth(larguraAtual);
            stage.setHeight(alturaAtual);
            stage.setMaximized(estavaMaximizado);
        } else {
            // Quando é a primeira tela, usa o tamanho padrão do app
            stage.setWidth(AppConfig.LARGURA_INICIAL);
            stage.setHeight(AppConfig.ALTURA_INICIAL);

            if (maximizadoPadrao) {
                stage.setMaximized(true);
            } else {
                stage.centerOnScreen();
            }
        }

        stage.show();
    }
}