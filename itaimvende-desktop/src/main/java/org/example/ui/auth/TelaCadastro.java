package org.example.ui.auth;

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
import org.example.app.Navegacao;
import org.example.model.UsuarioDTO;
import org.example.service.AuthService;
import org.example.util.MascaraUtils;
import org.example.util.ValidadorUtils;

/**
 * Tela de cadastro de usuário.
 */
public class TelaCadastro {

    private static final int LARGURA_CAMPO = 600;

    private TextField txtNome;
    private TextField txtNascimento;
    private TextField txtCpf;
    private ComboBox<String> comboCidade;
    private TextField txtBairro;
    private TextField txtTelefone;
    private TextField txtUsername;
    private TextField txtEmail;
    private PasswordField txtSenha;
    private PasswordField txtConfirma;
    private Label lblStatus;

    private final AuthService authService = new AuthService();

    /**
     * Monta e exibe a tela de cadastro.
     *
     * @param stage janela principal
     */
    public void start(Stage stage) {
        inicializarCampos();

        HBox topo = criarTopo();
        VBox formulario = criarFormulario(stage);

        ScrollPane scroll = new ScrollPane(formulario);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        scroll.setPannable(true);

        VBox painelInferior = new VBox(scroll);
        painelInferior.getStyleClass().add("painel-inferior");
        painelInferior.setPadding(new Insets(30, 20, 20, 20));

        VBox.setVgrow(painelInferior, Priority.ALWAYS);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox layout = new VBox(topo, painelInferior);
        layout.setStyle("-fx-background-color: white;");

        Scene scene = new Scene(layout);
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-login.css").toExternalForm());
        } catch (Exception ignored) {}

        Navegacao.configurarJanela(stage, scene, "Novo Cadastro", false);
    }

    /**
     * Inicializa os campos e aplica as máscaras.
     */
    private void inicializarCampos() {
        txtNome = new TextField();
        txtNome.setPromptText("Seu nome completo");

        txtNascimento = new TextField();
        txtNascimento.setPromptText("DD/MM/AAAA");
        MascaraUtils.aplicarMascaraData(txtNascimento);

        txtCpf = new TextField();
        txtCpf.setPromptText("000.000.000-00");
        MascaraUtils.aplicarMascaraCPF(txtCpf);

        comboCidade = new ComboBox<>();
        comboCidade.getItems().addAll(
                "Paulistana", "Acauã", "Betânia do Piauí", "Curral Novo",
                "Jacobina", "Queimada Nova", "Patos", "Simões",
                "Caridade", "Marcolândia", "Jaicós", "Massapê", "Picos", "Petrolina"
        );
        comboCidade.setMaxWidth(LARGURA_CAMPO);
        comboCidade.setPrefHeight(45);

        txtBairro = new TextField();
        txtBairro.setPromptText("Seu Bairro");

        txtTelefone = new TextField();
        txtTelefone.setPromptText("(00) 00000-0000");
        MascaraUtils.aplicarMascaraTelefone(txtTelefone);

        txtUsername = new TextField();
        txtUsername.setPromptText("ex: joaosilva");

        txtEmail = new TextField();
        txtEmail.setPromptText("email@exemplo.com");

        txtSenha = new PasswordField();
        txtSenha.setPromptText("Mín 8 chars, 1 Maiúscula, 1 Símbolo");

        txtConfirma = new PasswordField();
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
        } catch (Exception ignored) {}

        HBox topo = new HBox(logoView);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(15));
        topo.setStyle("-fx-background-color: white;");
        return topo;
    }

    /**
     * Monta o formulário e os botões.
     *
     * @param stage janela principal
     * @return container do formulário
     */
    private VBox criarFormulario(Stage stage) {
        lblStatus = new Label("");
        lblStatus.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold; -fx-font-size: 14px;");
        lblStatus.setWrapText(true);
        lblStatus.setMaxWidth(LARGURA_CAMPO);

        Button btnCadastrar = new Button("CONCLUIR CADASTRO");
        btnCadastrar.getStyleClass().add("btn-entrar");
        btnCadastrar.setPrefWidth(LARGURA_CAMPO);
        btnCadastrar.setPrefHeight(50);
        btnCadastrar.setOnAction(e -> cadastrar(stage));

        Button btnVoltar = new Button("Voltar ao Login");
        btnVoltar.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-underline: true; -fx-cursor: hand; -fx-font-size: 14px;");
        btnVoltar.setOnAction(e -> new TelaLogin().start(stage));

        VBox boxBotoes = new VBox(15, lblStatus, btnCadastrar, btnVoltar);
        boxBotoes.setAlignment(Pos.CENTER);
        boxBotoes.setPadding(new Insets(20, 0, 0, 0));

        VBox formulario = new VBox(15);
        formulario.setAlignment(Pos.TOP_CENTER);
        formulario.getChildren().addAll(
                criarTituloSecao("DADOS PESSOAIS"),
                criarGrupoInput("Nome Completo:", txtNome),
                criarGrupoInput("Data de Nascimento:", txtNascimento),
                criarGrupoInput("CPF:", txtCpf),

                criarTituloSecao("LOCALIZAÇÃO E CONTATO"),
                criarGrupoInput("Cidade:", comboCidade),
                criarGrupoInput("Bairro:", txtBairro),
                criarGrupoInput("WhatsApp / Contato:", txtTelefone),

                criarTituloSecao("DADOS DA CONTA"),
                criarGrupoInput("Nome de Usuário (@):", txtUsername),
                criarGrupoInput("E-mail:", txtEmail),
                criarGrupoInput("Senha:", txtSenha),
                criarGrupoInput("Confirmar Senha:", txtConfirma),
                boxBotoes
        );

        return formulario;
    }

    /**
     * Valida os dados e envia o cadastro para o backend.
     *
     * @param stage janela principal
     */
    private void cadastrar(Stage stage) {
        String erro = validarFormulario();
        if (erro != null) {
            lblStatus.setText(erro);
            return;
        }

        lblStatus.setText("Verificando dados...");

        UsuarioDTO usuario = montarUsuario();

        authService.cadastrar(usuario)
                .thenAccept(sucesso -> Platform.runLater(() ->
                        new TelaConfirmacao().start(stage, txtEmail.getText())))
                .exceptionally(ex -> {
                    Platform.runLater(() -> lblStatus.setText("Erro: " + ex.getCause().getMessage()));
                    return null;
                });
    }

    /**
     * Valida os campos do formulário.
     *
     * @return mensagem de erro ou null
     */
    private String validarFormulario() {
        if (txtNome.getText().isEmpty() || txtCpf.getText().isEmpty() ||
                txtUsername.getText().isEmpty() || txtEmail.getText().isEmpty() ||
                txtSenha.getText().isEmpty()) {
            return "Preencha todos os campos obrigatórios.";
        }

        if (!ValidadorUtils.isCPFValido(txtCpf.getText())) {
            return "CPF inválido. Verifique os números.";
        }

        if (!ValidadorUtils.isSenhaForte(txtSenha.getText())) {
            return "Senha fraca: use 8 caracteres, 1 maiúscula e 1 símbolo.";
        }

        if (!txtSenha.getText().equals(txtConfirma.getText())) {
            return "As senhas não coincidem.";
        }

        if (ValidadorUtils.converterDataParaAPI(txtNascimento.getText()) == null) {
            return "Data inválida. Use DD/MM/AAAA.";
        }

        return null;
    }

    /**
     * Monta o objeto de usuário a partir dos campos.
     *
     * @return usuário preenchido
     */
    private UsuarioDTO montarUsuario() {
        UsuarioDTO u = new UsuarioDTO();
        u.setNome(txtNome.getText());
        u.setDataNascimento(ValidadorUtils.converterDataParaAPI(txtNascimento.getText()));
        u.setCpf(txtCpf.getText());
        u.setCidade(comboCidade.getValue() != null ? comboCidade.getValue() : "");
        u.setBairro(txtBairro.getText());
        u.setTelefone(txtTelefone.getText());
        u.setUsername(txtUsername.getText());
        u.setEmail(txtEmail.getText());
        u.setSenha(txtSenha.getText());
        return u;
    }

    /**
     * Cria o título visual de uma seção do formulário.
     *
     * @param texto texto da seção
     * @return label configurado
     */
    private Label criarTituloSecao(String texto) {
        Label l = new Label(texto);
        l.setStyle("-fx-text-fill: #44BD32; -fx-font-weight: bold; -fx-font-size: 16px; -fx-padding: 20 0 5 0;");
        return l;
    }

    /**
     * Cria um grupo de label e input.
     *
     * @param label texto do label
     * @param input campo do formulário
     * @return container do grupo
     */
    private VBox criarGrupoInput(String label, Control input) {
        Label l = new Label(label);
        l.getStyleClass().add("label-campo");
        input.getStyleClass().add("campo-texto");
        if (input instanceof TextField) ((TextField) input).setPrefHeight(45);
        if (input instanceof ComboBox) ((ComboBox<?>) input).setPrefHeight(45);
        VBox v = new VBox(5, l, input);
        v.setMaxWidth(LARGURA_CAMPO);
        return v;
    }
}
