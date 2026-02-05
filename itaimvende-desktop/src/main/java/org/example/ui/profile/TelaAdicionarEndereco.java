package org.example.ui.profile;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.Cidade;
import org.example.model.Endereco;
import org.example.service.CidadeService;
import org.example.session.EnderecoManager;

/**
 * Tela responsável pelo cadastro e edição de endereços do usuário
 * Pode funcionar de duas formas: como uma tela de navegação comum no perfil ou como uma janela flutuante quando chamada pelo fluxo de venda
 */
public class TelaAdicionarEndereco {

    private final Endereco enderecoEditando;
    private final Runnable onSalvar;
    private final CidadeService cidadeService = new CidadeService();

    // Controle de modo (Se true, apenas fecha a janela ao terminar)
    private boolean modoDialogo = false;

    // Componentes de UI
    private ComboBox<Cidade> cmbCidade;
    private TextField txtEstado, txtCep, txtBairro, txtRua, txtNumero, txtComplemento;

    /**
     * Inicializa a tela em branco para criação de um novo registro
     */
    public TelaAdicionarEndereco() {
        this(null, null);
    }

    /**
     * Inicializa a tela preenchendo os campos com os dados de um endereço existente para edição
     *
     * @param endereco O objeto contendo os dados a serem alterados
     * @param onSalvar Ação de callback executada após a persistência dos dados
     */
    public TelaAdicionarEndereco(Endereco endereco, Runnable onSalvar) {
        this.enderecoEditando = endereco;
        this.onSalvar = onSalvar;
    }

    /**
     * Define se a tela deve se comportar como uma janela modal que apenas fecha ao terminar
     * Isso é útil quando a tela é aberta a partir do formulário de vendas para não perder os dados preenchidos lá
     *
     * @param modoDialogo Verdadeiro para fechar a janela ao salvar falso para navegar para a lista
     * @return A própria instância para encadeamento de métodos
     */
    public TelaAdicionarEndereco setModoDialogo(boolean modoDialogo) {
        this.modoDialogo = modoDialogo;
        return this;
    }

    /**
     * Configura e exibe a interface gráfica
     * Se estiver em modo de diálogo exibe apenas a janela sem alterar o histórico de navegação principal
     *
     * @param stage O palco onde a cena será renderizada
     */
    public void start(Stage stage) {
        VBox conteudo = criarConteudo(stage);
        ScrollPane scroll = new ScrollPane(conteudo);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll-pane-enderecos");

        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);

        String titulo = enderecoEditando != null ? "Editar Endereço" : "Novo Endereço";

        // Se for diálogo, não configura a navegação padrão (menu lateral, etc)
        if (modoDialogo) {
            stage.setScene(scene);
            stage.setTitle(titulo);
            stage.show();
        } else {
            Navegacao.configurarJanela(stage, scene, titulo, true);
        }
    }

    /**
     * Monta a estrutura principal da tela incluindo o cabeçalho e o botão de voltar
     * O comportamento do botão voltar muda dependendo se é uma janela solta ou navegação padrão
     *
     * @param stage Referência ao palco para controle de fechamento ou navegação
     * @return O container vertical com todo o conteúdo visual
     */
    private VBox criarConteudo(Stage stage) {
        VBox container = new VBox(20);
        container.setPadding(new Insets(30, 50, 50, 50));
        container.setAlignment(Pos.TOP_CENTER);
        container.getStyleClass().add("fundo-enderecos");

        Button btnVoltar = new Button("←");
        btnVoltar.getStyleClass().add("btn-voltar-endereco");

        // LÓGICA DE VOLTAR ALTERADA
        btnVoltar.setOnAction(e -> {
            if (modoDialogo) {
                stage.close(); // Se for popup, apenas fecha
            } else {
                new TelaEnderecos().start(stage); // Se for perfil, navega
            }
        });

        HBox containerBotao = new HBox(btnVoltar);
        containerBotao.setAlignment(Pos.TOP_LEFT);

        Label titulo = new Label(enderecoEditando != null ? "Editar Endereço" : "Novo Endereço");
        titulo.getStyleClass().add("titulo-enderecos");

        VBox cardForm = criarFormulario(stage);

        container.getChildren().addAll(containerBotao, new HBox(titulo){{setAlignment(Pos.CENTER);}}, cardForm);
        return container;
    }

    /**
     * Constrói o formulário com os campos de texto e a caixa de seleção de cidades
     * Carrega os dados iniciais do serviço de cidades e configura o preenchimento automático de estado e CEP
     *
     * @param stage Necessário para passar ao botão de salvar
     * @return O cartão visual contendo os inputs
     */
    private VBox criarFormulario(Stage stage) {
        VBox card = new VBox(15);
        card.getStyleClass().add("card-formulario-endereco");
        card.setPadding(new Insets(25, 30, 25, 30));
        card.setMaxWidth(500);

        Label tituloForm = new Label("Dados do Endereço");
        tituloForm.getStyleClass().add("titulo-formulario");

        inicializarCampos();

        cidadeService.carregarCidades(lista -> {
            cmbCidade.getItems().addAll(lista);
            if (enderecoEditando != null) {
                for (Cidade c : lista) {
                    if (c.getNome().equals(enderecoEditando.getCidade())) {
                        cmbCidade.setValue(c);
                        txtEstado.setText(cidadeService.obterNomeEstadoCompleto(c.getEstado()));
                        break;
                    }
                }
            }
        });

        cmbCidade.setOnAction(e -> {
            Cidade selecionada = cmbCidade.getValue();
            if (selecionada != null) {
                String nomeEstado = cidadeService.obterNomeEstadoCompleto(selecionada.getEstado());
                txtEstado.setText(nomeEstado);
                String cepSugerido = cidadeService.obterCepSugerido(selecionada.getNome());
                if (!cepSugerido.isEmpty()) txtCep.setText(cepSugerido);
            }
        });

        Button btnSalvar = criarBotaoSalvar(stage);

        VBox campos = new VBox(10);
        campos.getChildren().addAll(
                criarGrupoCampo("Cidade:", cmbCidade),
                criarGrupoCampo("Estado:", txtEstado),
                criarGrupoCampo("CEP:", txtCep),
                criarGrupoCampo("Bairro:", txtBairro),
                criarGrupoCampo("Rua/logradouro:", txtRua),
                criarGrupoCampo("Número:", txtNumero),
                criarGrupoCampo("Complemento:", txtComplemento)
        );

        card.getChildren().addAll(tituloForm, campos, btnSalvar);
        return card;
    }

    /**
     * Instancia os componentes de entrada de texto e define seus valores iniciais
     * Caso seja uma edição os campos já vêm preenchidos com os dados do objeto
     */
    private void inicializarCampos() {
        cmbCidade = new ComboBox<>();
        cmbCidade.setPromptText("Selecione a cidade...");
        cmbCidade.setMaxWidth(Double.MAX_VALUE);
        cmbCidade.setPrefHeight(45);
        cmbCidade.getStyleClass().add("combo-box-branco");

        txtEstado = criarCampo("Ex: Piauí");
        txtEstado.setEditable(false);
        txtEstado.setStyle("-fx-background-color: #f9f9f9; -fx-text-fill: #555;");

        txtCep = criarCampo("00000-000");
        txtBairro = criarCampo("Digite o bairro...");
        txtRua = criarCampo("Rua, Avenida...");
        txtNumero = criarCampo("123");
        txtComplemento = criarCampo("Apto, Casa, Bloco...");

        if (enderecoEditando != null) {
            txtEstado.setText(cidadeService.obterNomeEstadoCompleto(enderecoEditando.getEstado()));
            txtCep.setText(enderecoEditando.getCep());
            txtBairro.setText(enderecoEditando.getBairro());
            txtRua.setText(enderecoEditando.getRua());
            txtNumero.setText(enderecoEditando.getNumero());
            txtComplemento.setText(enderecoEditando.getComplemento());
        }
    }

    /**
     * Configura o botão de confirmação com toda a lógica de persistência
     * Valida os campos obrigatórios e decide se deve chamar a atualização ou a criação de um novo registro no gerenciador
     *
     * @param stage O palco atual para realizar o fechamento ou navegação após salvar
     * @return O botão configurado e pronto para uso
     */
    private Button criarBotaoSalvar(Stage stage) {
        Button btnSalvar = new Button("Salvar endereço");
        btnSalvar.getStyleClass().add("btn-salvar-endereco");

        btnSalvar.setOnAction(e -> {
            if (cmbCidade.getValue() == null || txtRua.getText().isEmpty() || txtCep.getText().isEmpty()) {
                mostrarAlerta("Preencha Cidade, Rua e CEP.");
                return;
            }

            btnSalvar.setDisable(true);
            btnSalvar.setText("Salvando...");

            Endereco novoEndereco = new Endereco(
                    txtRua.getText(), txtCep.getText(), cmbCidade.getValue().getEstado(),
                    cmbCidade.getValue().getNome(), txtBairro.getText(), txtNumero.getText(), txtComplemento.getText()
            );

            Runnable aposSalvar = () -> {
                if (onSalvar != null) onSalvar.run(); // Atualiza a lista da tela anterior

                // LÓGICA DE SALVAR ALTERADA
                if (modoDialogo) {
                    stage.close(); // Fecha a janelinha e volta pro Vender
                } else {
                    new TelaEnderecos().start(stage); // Navega pro Perfil
                }
            };

            if (enderecoEditando != null) {
                EnderecoManager.getInstance().atualizar(enderecoEditando, novoEndereco, aposSalvar);
            } else {
                EnderecoManager.getInstance().adicionar(novoEndereco, aposSalvar);
            }
        });
        return btnSalvar;
    }

    private TextField criarCampo(String placeholder) {
        TextField campo = new TextField();
        campo.setPromptText(placeholder);
        campo.getStyleClass().add("campo-endereco");
        return campo;
    }

    private VBox criarGrupoCampo(String labelText, Control campo) {
        VBox grupo = new VBox(5);
        Label label = new Label(labelText);
        label.getStyleClass().add("label-campo-endereco");
        grupo.getChildren().addAll(label, campo);
        return grupo;
    }

    private void mostrarAlerta(String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Atenção");
        alert.setContentText(msg);
        alert.show();
    }

    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-enderecos.css").toExternalForm());
        } catch (Exception ignored) {}
    }
}