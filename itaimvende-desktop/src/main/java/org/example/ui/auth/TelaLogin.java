package org.example.ui.auth;

import org.example.session.FavoritosManager;
import java.util.Optional;
import javafx.scene.control.ButtonType;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.app.Navegacao;
import org.example.service.AuthService;
import org.example.ui.componets.CampoFormulario;
import org.example.ui.home.TelaPrincipal;

/**
 * Tela inicial de login do sistema.
 */
public class TelaLogin {

    private final AuthService authService = new AuthService();
    private Label lblStatus;
    private final org.example.client.AuthApi authApi = new org.example.client.AuthApi();

    /**
     * Monta e exibe a tela.
     *
     * @param stage janela principal
     */
    public void start(Stage stage) {
        HBox topo = criarTopo();
        VBox painelInferior = criarPainelFormulario(stage);

        VBox.setVgrow(painelInferior, Priority.ALWAYS);

        VBox layoutPrincipal = new VBox(topo, painelInferior);
        layoutPrincipal.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(layoutPrincipal);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-login.css").toExternalForm());
        } catch (Exception ignored) {}

        Navegacao.configurarJanela(stage, scene, "Login - ItaimVende", false);
        Platform.runLater(painelInferior::requestFocus);
    }

    /**
     * Cria o topo com a logo.
     *
     * @return container do topo
     */
    private HBox criarTopo() {
        ImageView logoView = new ImageView();
        try {
            Image image = new Image(getClass().getResourceAsStream("/images/header-logo.png"));
            logoView.setImage(image);
            logoView.setFitHeight(290);
            logoView.setPreserveRatio(true);
        } catch (Exception e) {
            logoView.setFitHeight(0);
        }

        HBox topo = new HBox(logoView);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(20, 0, 20, 0));
        topo.setStyle("-fx-background-color: white;");
        return topo;
    }

    /**
     * Monta o formulário de login.
     *
     * @param stage janela principal
     * @return painel do formulário
     */
    private VBox criarPainelFormulario(Stage stage) {
        Label lblTitulo = new Label("LOGIN");
        lblTitulo.getStyleClass().add("titulo-login");

        CampoFormulario campoEmail = new CampoFormulario("E-mail:", false);
        CampoFormulario campoSenha = new CampoFormulario("Senha:", true);

        Hyperlink linkEsqueceu = new Hyperlink("Esqueceu a senha?");
        linkEsqueceu.getStyleClass().add("link-esqueceu");
        linkEsqueceu.setOnAction(e -> new TelaRecuperarSenha().start(stage));
        HBox boxLink = new HBox(linkEsqueceu);
        boxLink.setAlignment(Pos.CENTER_RIGHT);
        boxLink.setMaxWidth(320);

        Button btnEntrar = criarBotao("ENTRAR", "btn-entrar");
        Button btnCadastrar = criarBotao("CADASTRE-SE", "btn-cadastrar");

        Label lblOu = new Label("ou");
        lblOu.getStyleClass().add("label-ou");

        lblStatus = new Label("");
        lblStatus.setStyle("-fx-text-fill: #ff6b6b; -fx-font-weight: bold;");

        btnEntrar.setOnAction(e -> fazerLogin(campoEmail.getTexto(), campoSenha.getTexto(), stage));
        btnCadastrar.setOnAction(e -> new TelaCadastro().start(stage));
        campoEmail.getCampo().setOnAction(e -> campoSenha.getCampo().requestFocus());
        campoSenha.getCampo().setOnAction(e -> btnEntrar.fire());

        VBox painel = new VBox(15);
        painel.getStyleClass().add("painel-inferior");
        painel.setAlignment(Pos.TOP_CENTER);
        painel.setPadding(new Insets(120, 20, 20, 20));
        painel.getChildren().addAll(
                lblTitulo, campoEmail, campoSenha, boxLink,
                btnEntrar, lblOu, btnCadastrar, lblStatus
        );

        return painel;
    }

    /**
     * Cria um botão padrão da tela.
     *
     * @param texto texto do botão
     * @param styleClass classe CSS
     * @return botão configurado
     */
    private Button criarBotao(String texto, String styleClass) {
        Button btn = new Button(texto);
        btn.getStyleClass().add(styleClass);
        btn.setPrefWidth(250);
        btn.setPrefHeight(45);
        return btn;
    }

    /**
     * Faz login e abre a tela principal.
     *
     * @param email email digitado
     * @param senha senha digitada
     * @param stage janela principal
     */
    private void fazerLogin(String email, String senha, Stage stage) {
        lblStatus.setText("Verificando...");
        lblStatus.setStyle("-fx-text-fill: #ff6b6b; -fx-font-weight: bold;");

        authService.login(email, senha)
                .thenAccept(user -> Platform.runLater(() -> {
                    FavoritosManager.carregarDoServidor();
                    new TelaPrincipal().start(stage);
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        String msgErro = ex.getMessage();

                        if (msgErro != null && msgErro.contains("CONTA_INATIVA")) {
                            lblStatus.setText("");
                            mostrarPopupReativar(email, senha);
                        } else {
                            lblStatus.setText("E-mail ou senha incorretos.");
                        }
                    });
                    return null;
                });
    }

    /**
     * Mostra um popup perguntando se deseja reativar a conta.
     *
     * @param email email digitado
     * @param senha senha digitada
     */
    private void mostrarPopupReativar(String email, String senha) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conta Desativada");
        alert.setHeaderText("Esta conta está desativada temporariamente.");
        alert.setContentText("Deseja reativar sua conta agora?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            executarReativacao(email, senha);
        }
    }

    /**
     * Envia a solicitação de reativação para o backend.
     *
     * @param email email digitado
     * @param senha senha digitada
     */
    private void executarReativacao(String email, String senha) {
        lblStatus.setText("Reativando conta...");
        lblStatus.setStyle("-fx-text-fill: #59AA59;");

        authApi.reativarConta(email, senha)
                .thenAccept(res -> Platform.runLater(() -> {
                    Alert info = new Alert(Alert.AlertType.INFORMATION);
                    info.setTitle("Sucesso");
                    info.setHeaderText(null);
                    info.setContentText("Conta reativada com sucesso! Clique em ENTRAR novamente.");
                    info.showAndWait();

                    lblStatus.setText("");
                }))
                .exceptionally(ex -> {
                    Platform.runLater(() -> {
                        lblStatus.setStyle("-fx-text-fill: #ff6b6b;");
                        lblStatus.setText("Erro ao reativar: " + ex.getMessage());
                    });
                    return null;
                });
    }
}
