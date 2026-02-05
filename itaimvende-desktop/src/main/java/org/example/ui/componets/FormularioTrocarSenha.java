package org.example.ui.componets;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.example.app.AppConfig;
import org.example.session.Sessao;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Painel que contém o formulário para o usuário redefinir sua senha de acesso
 * Gerencia a validação dos campos e a comunicação com a API para persistir a alteração
 */
public class FormularioTrocarSenha extends VBox {

    private final CampoSenha txtAntiga;
    private final CampoSenha txtNova;
    private final CampoSenha txtConfirma;
    private final Label lblErro;
    private final Button btnSalvar;

    /**
     * Inicializa os componentes visuais e monta o layout do formulário
     * Define as margens, espaçamentos e o comportamento do botão de ação
     */
    public FormularioTrocarSenha() {
        this.setSpacing(15);
        this.setPadding(new Insets(10, 25, 25, 25));
        this.setAlignment(Pos.TOP_LEFT);

        // Instancia os campos customizados de senha com seus placeholders
        txtAntiga = new CampoSenha("Digite a senha atual...");
        txtNova = new CampoSenha("Nova senha...");
        txtConfirma = new CampoSenha("Repita a nova senha...");

        // Configura o label que será usado para feedback de erros
        lblErro = new Label();
        lblErro.setStyle("-fx-text-fill: #e53935; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblErro.setWrapText(true);

        // Configura o botão de confirmação
        btnSalvar = new Button("Salvar nova senha");
        btnSalvar.getStyleClass().add("btn-verde-largo");
        btnSalvar.setMaxWidth(Double.MAX_VALUE); // Garante que o botão preencha a largura disponível
        btnSalvar.setOnAction(e -> processarTroca());

        // Adiciona os elementos na tela organizados em grupos
        this.getChildren().addAll(
                criarGrupo("Digite a senha antiga:", txtAntiga),
                criarGrupo("Nova senha:", txtNova),
                criarGrupo("Confirme a senha:", txtConfirma),
                lblErro,
                btnSalvar
        );
    }

    /**
     * Método auxiliar para criar um bloco visual contendo rótulo e campo
     * Ajuda a manter o código do construtor mais limpo e padronizado
     *
     * @param titulo Texto que aparece acima do campo
     * @param campo O componente de input a ser adicionado
     * @return Container vertical com os elementos agrupados
     */
    private VBox criarGrupo(String titulo, CampoSenha campo) {
        Label l = new Label(titulo);
        l.setStyle("-fx-font-size: 14px; -fx-text-fill: #555; -fx-padding: 0 0 5 5;");
        return new VBox(5, l, campo);
    }

    /**
     * Realiza as validações locais dos dados antes de enviar
     * Verifica campos vazios, tamanho mínimo e se a confirmação confere
     */
    private void processarTroca() {
        lblErro.setText("");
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
            lblErro.setText("A senha deve ter no mínimo 3 caracteres.");
            return;
        }

        enviarParaBackend(antiga, nova);
    }

    /**
     * Monta o JSON e realiza a requisição HTTP para a API
     * Controla o estado do botão durante o envio e exibe o resultado na thread da UI
     *
     * @param antiga A senha atual digitada pelo usuário
     * @param nova A nova senha desejada
     */
    private void enviarParaBackend(String antiga, String nova) {
        // Bloqueia o botão para evitar cliques múltiplos acidentais
        btnSalvar.setDisable(true);
        btnSalvar.setText("Enviando...");

        String json = String.format("{\"senhaAntiga\":\"%s\", \"novaSenha\":\"%s\"}", antiga, nova);

        if (Sessao.getUsuario() == null) {
            lblErro.setText("Erro de sessão. Faça login novamente.");
            btnSalvar.setDisable(false);
            return;
        }

        String url = AppConfig.URL_API + "/usuarios/" + Sessao.getUsuario().getId() + "/trocar-senha";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        HttpClient.newHttpClient().sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> Platform.runLater(() -> {
                    btnSalvar.setDisable(false);
                    btnSalvar.setText("Salvar nova senha");

                    if (res.statusCode() == 200) {
                        mostrarSucesso();
                    } else {
                        // Mostra a mensagem de erro retornada pelo servidor
                        lblErro.setText(res.body());
                    }
                }))
                .exceptionally(e -> {
                    Platform.runLater(() -> {
                        btnSalvar.setDisable(false);
                        btnSalvar.setText("Salvar nova senha");
                        lblErro.setText("Erro de conexão: " + e.getMessage());
                    });
                    return null;
                });
    }

    /**
     * Exibe um alerta simples informando o sucesso da operação
     */
    private void mostrarSucesso() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Sucesso");
        alert.setHeaderText(null);
        alert.setContentText("Sua senha foi alterada com sucesso!");
        alert.showAndWait();
    }
}