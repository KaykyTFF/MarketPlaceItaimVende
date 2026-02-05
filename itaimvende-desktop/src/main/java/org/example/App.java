package org.example;

import javafx.application.Application;
import javafx.stage.Stage;
import org.example.ui.auth.TelaLogin;
import org.example.util.LogUtils;
import org.scenicview.ScenicView;

/**
 * Classe principal responsável por inicializar o ciclo de vida da aplicação JavaFX
 * Configura o estágio primário e direciona o fluxo para a tela de autenticação inicial
 * Também gerencia a integração com ferramentas de inspeção visual em ambiente de desenvolvimento
 */
public class App extends Application {

    /**
     * Método de entrada do framework JavaFX
     * Instancia a interface gráfica inicial carregando a tela de login e anexa o inspecionador de layout
     *
     * @param stage O palco principal fornecido pelo runtime JavaFX
     */
    @Override
    public void start(Stage stage) {
        // Inicia a tela de Login
        new TelaLogin().start(stage);

        // Verifica e inicializa o ScenicView para depuração da árvore de cena
        if (stage.getScene() != null) {
            ScenicView.show(stage.getScene());
        } else {
            System.err.println("ScenicView não abriu porque a cena ainda é nula.");
        }
    }

    /**
     * Ponto de entrada estático da JVM
     * Dispara o lançamento da thread de interface gráfica e registra o log de inicialização do sistema
     *
     * @param args Argumentos de linha de comando passados para a aplicação
     */
    public static void main(String[] args) {
        launch();
        LogUtils.info(App.class, "Aplicação iniciada");
    }
}