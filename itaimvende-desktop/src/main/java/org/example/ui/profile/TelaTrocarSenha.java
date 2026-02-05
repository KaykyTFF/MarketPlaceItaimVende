package org.example.ui.profile;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.app.AppConfig;
import org.example.session.Sessao;
// IMPORTANTE: Importando o componente que criamos
import org.example.ui.componets.CampoSenha;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Interface gráfica responsável por exibir o diálogo modal de alteração de senha
 * Gerencia a validação dos campos de entrada e a comunicação com a API para atualizar as credenciais do usuário
 */
public class TelaTrocarSenha {

    private Stage dialog;

    private CampoSenha txtAntiga;
    private CampoSenha txtNova;
    private CampoSenha txtConfirma;

    private Label lblErro;
    private Button btnSalvar;

    /**
     * Inicializa e exibe a janela modal de troca de senha sobre a janela pai fornecida
     * Configura os componentes visuais define o layout em cartões e centraliza o diálogo na tela
     *
     * @param ownerStage O palco principal da aplicação que servirá de dono para este modal
     */
    public void start(Stage ownerStage) {
        dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(ownerStage);
        dialog.initStyle(StageStyle.TRANSPARENT);

        // --- CARD 1: Senha Atual ---
        VBox cardTop = new VBox(10);
        cardTop.getStyleClass().add("card-modal-senha");

        Label lblTitulo = new Label("Trocar senha");
        lblTitulo.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-alignment: center;");
        VBox boxTitulo = new VBox(lblTitulo);
        boxTitulo.setAlignment(Pos.CENTER);

        // USANDO SEU COMPONENTE
        txtAntiga = new CampoSenha("Digite a senha atual...");

        cardTop.getChildren().addAll(
                boxTitulo,
                criarLabel("Digite a senha antiga:"),
                txtAntiga
        );

        // --- CARD 2: Nova Senha ---
        VBox cardBottom = new VBox(10);
        cardBottom.getStyleClass().add("card-modal-senha");

        // USANDO SEU COMPONENTE
        txtNova = new CampoSenha("Nova senha...");
        txtConfirma = new CampoSenha("Repita a nova senha...");

        cardBottom.getChildren().addAll(
                criarLabel("Nova senha:"),
                txtNova,
                criarLabel("Confirme a senha:"),
                txtConfirma
        );

        // --- MENSAGEM DE ERRO ---
        lblErro = new Label();
        lblErro.setStyle("-fx-text-fill: #e53935; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblErro.setWrapText(true);

        // --- BOTÕES ---
        btnSalvar = new Button("Salvar");
        btnSalvar.getStyleClass().add("btn-salvar");
        btnSalvar.setPrefWidth(120);
        btnSalvar.setOnAction(e -> processarTroca());

        Button btnCancelar = new Button("Cancelar");
        btnCancelar.getStyleClass().add("btn-cancelar");
        btnCancelar.setStyle("-fx-background-color: white; -fx-text-fill: #555; -fx-border-color: #ccc; -fx-border-radius: 5;");
        btnCancelar.setPrefWidth(120);
        btnCancelar.setOnAction(e -> dialog.close());

        VBox boxBotoes = new VBox(10, lblErro, btnSalvar, btnCancelar);
        boxBotoes.setAlignment(Pos.CENTER);
        boxBotoes.setPadding(new Insets(10, 0, 0, 0));

        // --- ROOT ---
        VBox root = new VBox(15, cardTop, cardBottom, boxBotoes);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: rgba(0, 0, 0, 0.4); -fx-background-radius: 15;");

        Scene scene = new Scene(root);
        scene.setFill(Color.TRANSPARENT);

        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-seguranca.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-vender.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Erro CSS: " + e.getMessage());
        }

        dialog.setScene(scene);

        // Centraliza
        dialog.setOnShown(e -> {
            dialog.setX(ownerStage.getX() + (ownerStage.getWidth() / 2) - (dialog.getWidth() / 2));
            dialog.setY(ownerStage.getY() + (ownerStage.getHeight() / 2) - (dialog.getHeight() / 2));
        });

        dialog.showAndWait();
    }

    /**
     * Método utilitário para criar rótulos de texto padronizados com o estilo CSS correto
     *
     * @param texto O conteúdo a ser exibido no rótulo
     * @return O componente Label configurado
     */
    private Label criarLabel(String texto) {
        Label l = new Label(texto);
        l.getStyleClass().add("label-campo-senha");
        return l;
    }

    /**
     * Executa a validação local dos dados inseridos nos campos de senha
     * Verifica se os campos estão preenchidos e se a confirmação coincide antes de enviar para o servidor
     */
    private void processarTroca() {
        lblErro.setText("");

        // Recupera o texto usando o método que criamos dentro de CampoSenha
        String antiga = txtAntiga.getText();
        String nova = txtNova.getText();
        String confirma = txtConfirma.getText();

        if (antiga.isEmpty() || nova.isEmpty() || confirma.isEmpty()) {
            lblErro.setText("Preencha todos os campos.");
            return;
        }
        if (!nova.equals(confirma)) {
            lblErro.setText("A nova senha e a confirmação não conferem.");
            return;
        }
        if (nova.length() < 3) {
            lblErro.setText("A nova senha é muito curta.");
            return;
        }

        enviarParaBackend(antiga, nova);
    }

    /**
     * Realiza a requisição HTTP assíncrona para a API de usuários
     * Trata a resposta na thread da interface gráfica exibindo mensagens de sucesso ou erro conforme o código de status retornado
     *
     * @param antiga A senha atual para verificação
     * @param nova A nova credencial desejada
     */
    private void enviarParaBackend(String antiga, String nova) {
        btnSalvar.setDisable(true);
        btnSalvar.setText("Enviando...");

        String json = String.format("{\"senhaAntiga\":\"%s\", \"novaSenha\":\"%s\"}", antiga, nova);
        Long userId = Sessao.getUsuario().getId();
        String url = AppConfig.URL_API + "/usuarios/" + userId + "/trocar-senha";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> Platform.runLater(() -> {
                    btnSalvar.setDisable(false);
                    btnSalvar.setText("Salvar");

                    if (res.statusCode() == 200) {
                        dialog.close();
                        Alert alert = new Alert(Alert.AlertType.INFORMATION);
                        alert.setTitle("Sucesso");
                        alert.setHeaderText(null);
                        alert.setContentText("Senha alterada com sucesso!");
                        alert.showAndWait();
                    } else {
                        // Mostra erro vindo do backend
                        lblErro.setText(res.body());
                    }
                }))
                .exceptionally(e -> {
                    Platform.runLater(() -> {
                        btnSalvar.setDisable(false);
                        btnSalvar.setText("Salvar");
                        lblErro.setText("Erro de conexão.");
                    });
                    return null;
                });
    }
}