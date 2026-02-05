package org.example.ui.profile;

import org.example.util.DialogUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.Endereco;
import org.example.model.UsuarioDTO;
import org.example.session.EnderecoManager;
import org.example.session.Sessao;

import java.util.List;
import java.util.Optional;

/**
 * Tela responsável por listar os endereços cadastrados do usuário
 * Permite definir o endereço principal editar excluir e adicionar novos locais de entrega
 */
public class TelaEnderecos {

    private VBox listaEnderecos;
    private Stage stage;

    /**
     * Configura e exibe a tela de listagem de endereços no palco principal
     * Carrega os estilos e define o título da janela para navegação
     *
     * @param stage O palco onde a cena será renderizada
     */
    public void start(Stage stage) {
        this.stage = stage;
        VBox conteudo = criarConteudo(stage);

        ScrollPane scroll = new ScrollPane(conteudo);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll-pane-enderecos");

        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);
        Navegacao.configurarJanela(stage, scene, "Endereços", true);
    }

    /**
     * Monta a estrutura visual da tela incluindo o cabeçalho a lista de cards e o botão de adicionar
     * Organiza o layout principal com espaçamento e alinhamento centralizado
     *
     * @param stage Referência necessária para os botões de navegação
     * @return O container vertical com todo o conteúdo montado
     */
    private VBox criarConteudo(Stage stage) {
        VBox container = new VBox(20);
        container.setPadding(new Insets(30, 50, 50, 50));
        container.setAlignment(Pos.TOP_CENTER);
        container.getStyleClass().add("fundo-enderecos");

        Button btnVoltar = new Button("⬅");
        btnVoltar.getStyleClass().add("btn-voltar-endereco");
        btnVoltar.setOnAction(e -> new TelaPerfil().start(stage));

        HBox containerBotao = new HBox(btnVoltar);
        containerBotao.setAlignment(Pos.TOP_LEFT);

        Label titulo = new Label("Endereços");
        titulo.getStyleClass().add("titulo-enderecos");

        HBox containerTitulo = new HBox(titulo);
        containerTitulo.setAlignment(Pos.CENTER);
        containerTitulo.setMaxWidth(500);

        listaEnderecos = new VBox(15);
        listaEnderecos.setAlignment(Pos.TOP_CENTER);

        carregarEnderecos();

        Button btnAdicionar = criarBotaoAdicionar();

        container.getChildren().addAll(containerBotao, containerTitulo, listaEnderecos, btnAdicionar);
        return container;
    }

    /**
     * Busca os dados no gerenciador e atualiza a lista visual
     * Exibe uma mensagem caso não existam endereços cadastrados ou popula a lista com cards
     */
    private void carregarEnderecos() {
        listaEnderecos.getChildren().clear();
        Label lblCarregando = new Label("Carregando endereços...");
        lblCarregando.setStyle("-fx-text-fill: gray;");
        listaEnderecos.getChildren().add(lblCarregando);

        EnderecoManager.getInstance().carregarEnderecos(() -> {
            listaEnderecos.getChildren().clear();
            List<Endereco> enderecos = EnderecoManager.getInstance().getEnderecos();

            if (enderecos.isEmpty()) {
                Label vazio = new Label("Nenhum endereço cadastrado");
                vazio.getStyleClass().add("label-vazio");
                listaEnderecos.getChildren().add(vazio);
            } else {
                for (Endereco endereco : enderecos) {
                    VBox card = criarCardEndereco(endereco);
                    listaEnderecos.getChildren().add(card);
                }
            }
        });
    }

    /**
     * Gera o componente visual de um único endereço
     * Inclui a lógica para definir como padrão via radio button e os links de ação para editar e excluir
     *
     * @param endereco O objeto contendo os dados do local
     * @return O painel formatado como um cartão
     */
    private VBox criarCardEndereco(Endereco endereco) {
        VBox card = new VBox(5);
        card.getStyleClass().add("card-endereco");
        card.setPadding(new Insets(15, 20, 15, 20));

        // Selecao de Endereco Padrao
        RadioButton rbPrincipal = new RadioButton("Endereço Padrão");
        rbPrincipal.setStyle("-fx-text-fill: #59AA59; -fx-font-weight: bold; -fx-cursor: hand;");

        UsuarioDTO usuario = Sessao.getUsuario();
        boolean ehPadrao = usuario != null
                && usuario.getEnderecoPadraoId() != null
                && usuario.getEnderecoPadraoId().equals(endereco.getId());

        rbPrincipal.setSelected(ehPadrao);

        rbPrincipal.setOnAction(e -> {
            if (rbPrincipal.isSelected()) {
                EnderecoManager.getInstance().definirComoPrincipal(endereco.getId(), this::carregarEnderecos);
            }
        });

        // Dados
        Label lblRua = new Label(endereco.getRua() + ", " + endereco.getNumero());
        lblRua.getStyleClass().add("endereco-rua");

        Label lblCep = new Label(String.format("CEP %s - %s - %s",
                endereco.getCep(), endereco.getEstado(), endereco.getCidade()));
        lblCep.getStyleClass().add("endereco-cep");

        // Rodape com Acoes (Editar e Excluir)
        HBox boxAcoes = new HBox(20); // Espacamento entre os botoes
        boxAcoes.setAlignment(Pos.CENTER_LEFT);

        // Botao Editar
        Label lblEditar = new Label("Editar");
        lblEditar.getStyleClass().add("link-editar");
        lblEditar.setOnMouseClicked(e -> new TelaAdicionarEndereco(endereco, this::carregarEnderecos).start(stage));

        // Botao Excluir (Novo)
        Label lblExcluir = new Label("Excluir");
        lblExcluir.getStyleClass().add("link-excluir");
        lblExcluir.setOnMouseClicked(e -> confirmarExclusao(endereco));

        // Espacador para jogar o Excluir para a direita (opcional, ou manter juntos)
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        boxAcoes.getChildren().addAll(lblEditar, spacer, lblExcluir);

        card.getChildren().addAll(rbPrincipal, lblRua, lblCep, new Separator(), boxAcoes);
        return card;
    }

    /**
     * Abre uma caixa de diálogo pedindo confirmação antes de remover o endereço permanentemente
     * Se confirmado chama o gerenciador para apagar o registro
     *
     * @param endereco O objeto a ser removido
     */
    private void confirmarExclusao(Endereco endereco) {
        // Chama o nosso novo diálogo personalizado
        DialogUtils.mostrarConfirmacaoExclusao(stage, () -> {
            // Esta é a ação (Runnable) que será executada apenas se clicar em "Excluir"
            EnderecoManager.getInstance().remover(endereco, this::carregarEnderecos);
        });
    }

    /**
     * Cria o botão estilizado no rodapé para navegar até a tela de cadastro de novo endereço
     *
     * @return O botão configurado com ícone e texto
     */
    private Button criarBotaoAdicionar() {
        Button btn = new Button();
        btn.getStyleClass().add("btn-adicionar-endereco");

        Label iconePlus = new Label("+");
        iconePlus.getStyleClass().add("icone-plus");

        HBox conteudo = new HBox(10, iconePlus, new Label("adicionar novo endereço"));
        conteudo.setAlignment(Pos.CENTER);
        conteudo.getStyleClass().add("conteudo-btn-adicionar");

        btn.setGraphic(conteudo);
        btn.setOnAction(e -> new TelaAdicionarEndereco(null, this::carregarEnderecos).start(stage));

        return btn;
    }

    /**
     * Importa a folha de estilos CSS para garantir a aparência correta dos componentes
     *
     * @param scene A cena onde o estilo será aplicado
     */
    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-enderecos.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Erro ao carregar CSS");
        }
    }
}