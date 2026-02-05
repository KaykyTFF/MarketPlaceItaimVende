package org.example.ui.auth;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.client.AuthApi;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tela de confirmação do cadastro por código enviado no e mail.
 */
public class TelaConfirmacao {

    private VBox conteudoDinamico;
    private Label lblStatus;
    private Timeline timeline;

    private final AuthApi authApi = new AuthApi();

    /**
     * Monta e exibe a tela de confirmação.
     *
     * @param stage janela principal
     * @param email email usado no cadastro
     */
    public void start(Stage stage, String email) {
        HBox topo = criarTopo();

        conteudoDinamico = new VBox(20);
        conteudoDinamico.setAlignment(Pos.CENTER);

        lblStatus = new Label("");
        lblStatus.getStyleClass().add("label-erro");
        lblStatus.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        VBox painelInferior = new VBox(20, conteudoDinamico, lblStatus);
        painelInferior.getStyleClass().add("painel-inferior");
        painelInferior.setAlignment(Pos.CENTER);
        painelInferior.setPadding(new Insets(40));
        VBox.setVgrow(painelInferior, Priority.ALWAYS);

        VBox layoutPrincipal = new VBox(topo, painelInferior);
        layoutPrincipal.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(layoutPrincipal);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-login.css").toExternalForm());
        } catch (Exception ignored) {}

        montarTelaCodigo(stage, email);
        stage.setScene(scene);
    }

    /**
     * Cria o topo com a logo.
     *
     * @return container do topo
     */
    private HBox criarTopo() {
        ImageView logoView = new ImageView();
        try {
            logoView.setImage(new Image(getClass().getResourceAsStream("/images/header-logo.png")));
            logoView.setFitHeight(150);
            logoView.setPreserveRatio(true);
        } catch (Exception e) {
            logoView.setFitHeight(0);
        }

        HBox topo = new HBox(logoView);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(10, 0, 10, 0));
        topo.setStyle("-fx-background-color: white;");
        return topo;
    }

    /**
     * Monta a tela para digitar o código.
     *
     * @param stage janela principal
     * @param email email do usuário
     */
    private void montarTelaCodigo(Stage stage, String email) {
        conteudoDinamico.getChildren().clear();
        lblStatus.setText("");

        Label lblTitulo = new Label("VERIFICAÇÃO DE CONTA");
        lblTitulo.getStyleClass().add("titulo-login");

        Label lblInstrucao = new Label("Enviamos um código de 6 dígitos para:");
        lblInstrucao.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 14px;");

        Label lblEmail = new Label(email);
        lblEmail.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 0 0 10 0;");

        TextField txtCodigo = new TextField();
        txtCodigo.setPromptText("CÓDIGO (Ex: 123456)");
        txtCodigo.getStyleClass().add("campo-texto");
        txtCodigo.setMaxWidth(400);
        txtCodigo.setAlignment(Pos.CENTER);
        txtCodigo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Button btnConfirmar = new Button("ATIVAR CONTA");
        btnConfirmar.getStyleClass().add("btn-entrar");
        btnConfirmar.setPrefWidth(400);
        btnConfirmar.setPrefHeight(50);

        Button btnReenviar = new Button("Aguarde 60s");
        btnReenviar.setStyle("-fx-background-color: transparent; -fx-text-fill: #bdc3c7; -fx-cursor: hand; -fx-font-size: 12px;");
        btnReenviar.setDisable(true);

        Hyperlink linkVoltar = new Hyperlink("E-mail errado? Voltar e corrigir");
        linkVoltar.setStyle("-fx-text-fill: white; -fx-font-size: 14px; -fx-underline: true; -fx-cursor: hand;");

        iniciarContagemRegressiva(btnReenviar);

        btnReenviar.setOnAction(e -> {
            reenviarCodigo(email);
            iniciarContagemRegressiva(btnReenviar);
        });

        btnConfirmar.setOnAction(e -> {
            if (txtCodigo.getText().isEmpty()) {
                atualizarStatus("Por favor, digite o código.", "#e74c3c");
            } else {
                confirmarCodigo(stage, email, txtCodigo.getText());
            }
        });

        linkVoltar.setOnAction(e -> {
            pararTimer();
            new TelaCadastro().start(stage);
        });

        conteudoDinamico.getChildren().addAll(
                lblTitulo, lblInstrucao, lblEmail, txtCodigo,
                btnConfirmar, btnReenviar, linkVoltar
        );

        Platform.runLater(txtCodigo::requestFocus);
    }

    /**
     * Monta a tela de sucesso após a confirmação.
     *
     * @param stage janela principal
     */
    private void montarTelaSucesso(Stage stage) {
        conteudoDinamico.getChildren().clear();
        lblStatus.setText("");

        Label lblTitulo = new Label("CONTA ATIVADA!");
        lblTitulo.getStyleClass().add("titulo-login");
        lblTitulo.setStyle("-fx-font-size: 24px; -fx-text-fill: #44BD32;");

        Label lblMensagem = new Label("Seu cadastro foi concluído com sucesso.\nAgora você pode acessar o sistema.");
        lblMensagem.setStyle("-fx-text-fill: white; -fx-text-alignment: center; -fx-font-size: 16px;");
        lblMensagem.setWrapText(true);

        Button btnIrLogin = new Button("FAZER LOGIN");
        btnIrLogin.getStyleClass().add("btn-entrar");
        btnIrLogin.setPrefWidth(300);
        btnIrLogin.setPrefHeight(50);
        btnIrLogin.setOnAction(e -> new TelaLogin().start(stage));

        conteudoDinamico.getChildren().addAll(lblTitulo, lblMensagem, btnIrLogin);
    }

    /**
     * Envia o código para validação no backend.
     *
     * @param stage janela principal
     * @param email email do usuário
     * @param codigo código digitado
     */
    private void confirmarCodigo(Stage stage, String email, String codigo) {
        atualizarStatus("Verificando...", "#f1c40f");

        authApi.confirmarCadastro(email, codigo)
                .thenAccept(sucesso -> Platform.runLater(() -> {
                    if (sucesso) {
                        pararTimer();
                        montarTelaSucesso(stage);
                    } else {
                        atualizarStatus("Código incorreto ou expirado.", "#ff6b6b");
                    }
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> atualizarStatus("Erro de conexão.", "#ff6b6b"));
                    return null;
                });
    }

    /**
     * Solicita o reenvio do código para o email.
     *
     * @param email email do usuário
     */
    private void reenviarCodigo(String email) {
        authApi.reenviarCodigo(email)
                .thenAccept(sucesso -> Platform.runLater(() -> {
                    if (sucesso) {
                        Alert info = new Alert(Alert.AlertType.INFORMATION);
                        info.setTitle("Reenvio");
                        info.setHeaderText(null);
                        info.setContentText("Novo código enviado para seu e-mail.");
                        info.show();
                    }
                }));
    }

    /**
     * Inicia a contagem para liberar o botão de reenviar.
     *
     * @param btn botão de reenviar
     */
    private void iniciarContagemRegressiva(Button btn) {
        pararTimer();
        btn.setDisable(true);
        AtomicInteger segundos = new AtomicInteger(60);

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            int s = segundos.decrementAndGet();
            btn.setText("Reenviar em " + s + "s");
            if (s <= 0) {
                timeline.stop();
                btn.setText("REENVIAR CÓDIGO");
                btn.setDisable(false);
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    /**
     * Para o timer de contagem regressiva.
     */
    private void pararTimer() {
        if (timeline != null) timeline.stop();
    }

    /**
     * Atualiza a mensagem de status na tela.
     *
     * @param texto texto do status
     * @param cor cor usada no texto
     */
    private void atualizarStatus(String texto, String cor) {
        lblStatus.setText(texto);
        lblStatus.setStyle("-fx-text-fill: " + cor + "; -fx-font-size: 14px; -fx-font-weight: bold;");
    }
}
