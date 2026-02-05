package org.example.ui.componets;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.app.AppConfig;
import org.example.session.Sessao;
import org.example.ui.auth.TelaLogin;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Optional;

/**
 * Painel responsável pelas configurações críticas da conta do usuário
 * Permite realizar ações sensíveis como desativar temporariamente ou excluir permanentemente o cadastro
 */
public class FormularioPrivacidade extends VBox {

    private final Label lblErro;

    /**
     * Monta a interface visual com os avisos e botões de ação
     * Organiza os elementos verticalmente separando as ações de desativar e excluir
     */
    public FormularioPrivacidade() {
        // Configuração básica do layout com espaçamento interno
        this.setSpacing(10);
        this.setPadding(new Insets(20, 25, 30, 25));
        this.setAlignment(Pos.TOP_LEFT);

        // Linha divisória para separar do resto do conteúdo da tela
        Separator separator = new Separator();
        separator.setPadding(new Insets(5, 0, 15, 0));

        // Seção para desativar a conta temporariamente
        Label lblDescDesativar = new Label("Oculta seus anúncios e perfil temporariamente.");
        lblDescDesativar.getStyleClass().add("label-descricao");

        Button btnDesativar = new Button("Desativar conta temporariamente");
        btnDesativar.getStyleClass().add("btn-outline-laranja"); // Usa laranja pois não é uma ação destrutiva
        btnDesativar.setMaxWidth(Double.MAX_VALUE);
        btnDesativar.setOnAction(e -> confirmarDesativacao());

        // Seção para exclusão permanente da conta
        // Cria um espaço vazio para afastar o botão de excluir e evitar cliques errados
        Label spacer = new Label("");
        spacer.setMinHeight(15);

        Label lblDescExcluir = new Label("A exclusão da conta é irreversível. Todos os seus dados serão perdidos.");
        lblDescExcluir.getStyleClass().add("label-descricao");
        // Aplica cor vermelha direto no estilo para alertar sobre o perigo
        lblDescExcluir.setStyle("-fx-text-fill: #D32F2F; -fx-font-size: 12px;");

        Button btnExcluir = new Button("Excluir conta permanentemente");
        btnExcluir.getStyleClass().add("btn-outline-vermelho"); // Vermelho para indicar perigo real
        btnExcluir.setMaxWidth(Double.MAX_VALUE);
        btnExcluir.setOnAction(e -> confirmarExclusao());

        // Label reservado para feedback de erro caso a API falhe
        lblErro = new Label();
        lblErro.setStyle("-fx-text-fill: red; -fx-font-size: 12px; -fx-padding: 10 0 0 0;");

        // Adiciona todos os elementos na ordem correta
        this.getChildren().addAll(
                separator,
                lblDescDesativar, btnDesativar,
                spacer,
                lblDescExcluir, btnExcluir,
                lblErro
        );
    }

    /**
     * Exibe um popup de confirmação antes de desativar a conta
     * Se o usuário confirmar chama a requisição de PUT na API
     */
    private void confirmarDesativacao() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Desativar Conta");
        alert.setHeaderText("Deseja pausar sua conta?");
        alert.setContentText("Seus anúncios ficarão invisíveis. Você pode reativar fazendo login novamente.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            enviarRequisicao("PUT", "/desativar");
        }
    }

    /**
     * Exibe um popup crítico de confirmação antes de excluir a conta
     * Se o usuário confirmar chama a requisição de DELETE na API
     */
    private void confirmarExclusao() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Excluir Conta");
        alert.setHeaderText("Tem certeza absoluta?");
        alert.setContentText("Essa ação não pode ser desfeita. Tudo será apagado.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            enviarRequisicao("DELETE", "");
        }
    }

    /**
     * Método genérico para comunicar com o backend
     * Monta a URL baseada no ID do usuário logado e no tipo de ação
     *
     * @param metodo O verbo HTTP a ser usado PUT ou DELETE
     * @param sufixoUrl O final da URL específico para a ação desejada
     */
    private void enviarRequisicao(String metodo, String sufixoUrl) {
        Long userId = Sessao.getUsuario().getId();
        String url = AppConfig.URL_API + "/usuarios/" + userId + sufixoUrl;

        HttpRequest.Builder builder = HttpRequest.newBuilder().uri(URI.create(url));

        if (metodo.equals("PUT")) builder.PUT(HttpRequest.BodyPublishers.noBody());
        else if (metodo.equals("DELETE")) builder.DELETE();

        HttpClient.newHttpClient().sendAsync(builder.build(), HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> Platform.runLater(() -> {
                    if (res.statusCode() == 200) {
                        logout("Conta " + (metodo.equals("PUT") ? "desativada" : "excluída") + " com sucesso.");
                    } else {
                        lblErro.setText("Erro: " + res.body());
                    }
                }))
                .exceptionally(e -> {
                    Platform.runLater(() -> lblErro.setText("Erro de conexão."));
                    return null;
                });
    }

    /**
     * Limpa os dados da sessão local e redireciona o usuário para a tela de login
     *
     * @param msg Mensagem de despedida a ser exibida ao usuário
     */
    private void logout(String msg) {
        Sessao.limpar();
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Até logo");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();

        Stage stageAtual = (Stage) this.getScene().getWindow();
        new TelaLogin().start(stageAtual);
    }
}