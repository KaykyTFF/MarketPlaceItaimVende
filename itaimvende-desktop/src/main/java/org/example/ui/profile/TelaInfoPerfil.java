package org.example.ui.profile;

import javafx.scene.image.Image;

import org.example.session.FotoPerfilObserver;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import org.example.app.AppConstants;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.UsuarioDTO;
import org.example.session.Sessao;
import org.example.util.FormatadorUtils;
import org.example.util.ImagemUtils;

import java.io.File;

import static org.example.app.AppConstants.NAO_INFORMADO;
import static org.example.util.FormatadorUtils.valorOuPadrao;

/**
 * Controlador da tela de informações pessoais do usuário
 * Exibe os dados cadastrais e gerencia o fluxo de atualização da foto de perfil com suporte a corte e zoom
 */
public class TelaInfoPerfil {

    private StackPane root;
    private ImageView imgAvatar;

    /**
     * Inicializa a interface gráfica montando o layout principal com cabeçalho e área de conteúdo
     * Configura o scroll e aplica os estilos visuais necessários
     *
     *
     * @param stage O palco principal onde a cena será exibida
     */
    public void start(Stage stage) {
        HBox header = criarCabecalho(stage);
        HBox conteudo = criarAreaCards(stage);

        VBox layoutPrincipal = new VBox(30, header, conteudo);
        layoutPrincipal.setPadding(new Insets(40, 60, 40, 60));
        layoutPrincipal.setAlignment(Pos.TOP_CENTER);

        root = new StackPane(layoutPrincipal);
        root.getStyleClass().add("fundo-perfil");
        root.setMinHeight(Region.USE_PREF_SIZE);

        ScrollPane scroll = criarScrollPane(root);
        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);

        Navegacao.configurarJanela(stage, scene, "Informações Pessoais", true);
    }

    /**
     * Constrói a barra superior contendo o botão de retorno e os títulos descritivos da seção
     *
     * @param stage Referência ao palco para configurar a ação de voltar
     * @return O container horizontal com os elementos do cabeçalho
     */
    private HBox criarCabecalho(Stage stage) {
        Button btnVoltar = new Button("⬅");
        btnVoltar.getStyleClass().add("btn-voltar-verde");
        btnVoltar.setOnAction(e -> new TelaPerfil().start(stage));

        Label lblTitulo = new Label("Informações do seu perfil");
        lblTitulo.getStyleClass().add("titulo-pagina");

        Label lblSub = new Label("Você pode adicionar, alterar ou corrigir suas informações pessoais e os dados da conta.");
        lblSub.getStyleClass().add("subtitulo-pagina");

        VBox boxTextos = new VBox(5, lblTitulo, lblSub);
        HBox header = new HBox(20, btnVoltar, boxTextos);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    /**
     * Organiza o conteúdo central dividindo a tela em dois painéis principais
     * Um painel para a gestão da foto e outro para os dados textuais
     *
     * @param stage Necessário para o fluxo de alteração de foto
     * @return O container horizontal agrupando os cards
     */
    private HBox criarAreaCards(Stage stage) {
        UsuarioDTO user = Sessao.getUsuario();

        VBox cardEsquerda = criarCardFoto(stage, user);
        VBox cardDireita = criarCardDados(user);

        HBox container = new HBox(40, cardEsquerda, cardDireita);
        container.setAlignment(Pos.TOP_CENTER);
        return container;
    }

    /**
     * Monta o painel visual da esquerda contendo o avatar do usuário e seu nome em destaque
     *
     * @param stage Passado para o componente de avatar editável
     * @param user Dados do usuário para exibição do nome
     * @return O painel vertical configurado
     */
    private VBox criarCardFoto(Stage stage, UsuarioDTO user) {
        VBox card = new VBox(20);
        card.getStyleClass().add("card-info-branco");
        card.setPrefSize(AppConstants.CARD_INFO_LARGURA, AppConstants.CARD_INFO_ALTURA);
        card.setAlignment(Pos.CENTER);

        StackPane avatarContainer = criarAvatarEditavel(stage);

        String nomeDisplay = valorOuPadrao(user != null ? user.getNome() : null, AppConstants.USUARIO_PADRAO);
        Label lblNomeDestaque = new Label(nomeDisplay);
        lblNomeDestaque.getStyleClass().add("nome-destaque");

        card.getChildren().addAll(avatarContainer, lblNomeDestaque);
        return card;
    }

    /**
     * Configura o componente de imagem do perfil adicionando uma camada de sobreposição para indicar a possibilidade de edição ao passar o mouse
     *
     * @param stage Usado para abrir o seletor de arquivos
     * @return O container empilhado com a imagem e o overlay
     */
    private StackPane criarAvatarEditavel(Stage stage) {
        StackPane avatarContainer = new StackPane();
        avatarContainer.setPrefSize(AppConstants.AVATAR_EXTRA_GRANDE, AppConstants.AVATAR_EXTRA_GRANDE);
        avatarContainer.setMaxSize(AppConstants.AVATAR_EXTRA_GRANDE, AppConstants.AVATAR_EXTRA_GRANDE);
        avatarContainer.setCursor(javafx.scene.Cursor.HAND);

        imgAvatar = new ImageView();
        carregarFotoAtual();

        VBox overlay = criarOverlayEditar();
        avatarContainer.getChildren().addAll(imgAvatar, overlay);

        double raio = AppConstants.AVATAR_EXTRA_GRANDE / 2;
        avatarContainer.setClip(new Circle(raio, raio, raio));

        avatarContainer.setOnMouseEntered(e -> overlay.setOpacity(1));
        avatarContainer.setOnMouseExited(e -> overlay.setOpacity(0));
        avatarContainer.setOnMouseClicked(e -> abrirSeletorFoto(stage));

        return avatarContainer;
    }

    private VBox criarOverlayEditar() {
        Label iconEdit = new Label("✎");
        iconEdit.getStyleClass().add("icone-editar");

        Label lblEdit = new Label("Editar");
        lblEdit.getStyleClass().add("texto-editar");

        VBox overlay = new VBox(5, iconEdit, lblEdit);
        overlay.setAlignment(Pos.CENTER);
        overlay.getStyleClass().add("avatar-overlay");
        overlay.setOpacity(0);
        return overlay;
    }

    /**
     * Abre o explorador de arquivos do sistema para que o usuário escolha uma nova imagem
     * Inicia o fluxo de corte caso um arquivo seja selecionado e notifica os observadores após a conclusão
     *
     *
     * @param stage A janela pai para o diálogo de arquivo
     */
    private void abrirSeletorFoto(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg")
        );
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            Image imgRaw = new Image(file.toURI().toString());
            new TelaCortarFoto().showModal(root, imgRaw, (Image imagemCortada) -> {
                if (imagemCortada != null) {
                    imgAvatar.setImage(imagemCortada);
                    // Notifica todos os observers incluindo o cabeçalho
                    FotoPerfilObserver.notificarMudanca(imagemCortada);
                }
            });
        }
    }

    /**
     * Gera o painel da direita listando as informações cadastrais como CPF email e telefone em formato de lista
     *
     * @param user Objeto contendo os dados a serem exibidos
     * @return O painel vertical preenchido
     */
    private VBox criarCardDados(UsuarioDTO user) {
        VBox card = new VBox(0);
        card.getStyleClass().add("card-info-branco");
        card.setPrefWidth(AppConstants.CARD_DADOS_LARGURA);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20, 30, 20, 30));

        card.getChildren().addAll(
                criarItemEditavel("Nome de Usuario:", extrairUsername(user), () -> {}),
                criarItemEditavel("Nome:", extrairNome(user), () -> {}),
                criarItemEditavel("Data de nascimento:", extrairDataNascimento(user), () -> {}),
                criarItemEditavel("CPF:", extrairCpf(user), () -> {}),
                criarItemEditavel("E-mail:", extrairEmail(user), () -> {}),
                criarItemEditavel("Telefone:", extrairTelefone(user), () -> {})
        );

        return card;
    }

    private String extrairUsername(UsuarioDTO user) {
        return valorOuPadrao(user != null ? user.getUsername() : null, NAO_INFORMADO);
    }

    private String extrairNome(UsuarioDTO user) {
        return valorOuPadrao(user != null ? user.getNome() : null, NAO_INFORMADO);
    }

    private String extrairEmail(UsuarioDTO user) {
        return valorOuPadrao(user != null ? user.getEmail() : null, NAO_INFORMADO);
    }

    private String extrairTelefone(UsuarioDTO user) {
        return valorOuPadrao(user != null ? user.getTelefone() : null, NAO_INFORMADO);
    }

    private String extrairCpf(UsuarioDTO user) {
        if (user == null || user.getCpf() == null) return NAO_INFORMADO;
        String cpfCensurado = FormatadorUtils.censurarCpf(user.getCpf());
        return cpfCensurado != null ? cpfCensurado : NAO_INFORMADO;
    }

    private String extrairDataNascimento(UsuarioDTO user) {
        if (user == null || user.getDataNascimento() == null) return NAO_INFORMADO;
        String dataFormatada = FormatadorUtils.formatarDataBr(user.getDataNascimento());
        return dataFormatada != null ? dataFormatada : NAO_INFORMADO;
    }

    /**
     * Cria uma linha padronizada para exibição de um dado cadastral
     *
     * @param titulo O rótulo do campo
     * @param valor O conteúdo do campo
     * @param acao Ação a ser executada ao clicar na linha
     * @return O container horizontal formatado
     */
    private HBox criarItemEditavel(String titulo, String valor, Runnable acao) {
        Label lblTit = new Label(titulo);
        lblTit.getStyleClass().add("label-campo");

        Label lblVal = new Label(valor);
        lblVal.getStyleClass().add("valor-campo");

        VBox textos = new VBox(3, lblTit, lblVal);
        textos.setAlignment(Pos.CENTER_LEFT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label seta = new Label("›");
        seta.getStyleClass().add("seta-navegacao");

        HBox container = new HBox(textos, spacer, seta);
        container.setAlignment(Pos.CENTER_LEFT);
        container.getStyleClass().add("item-editavel");
        container.setPadding(new Insets(15, 5, 15, 5));
        container.setOnMouseClicked(e -> acao.run());

        return container;
    }

    /**
     * Busca a imagem de perfil na sessão do usuário ou define um avatar padrão caso não exista foto cadastrada
     */
    private void carregarFotoAtual() {
        UsuarioDTO user = Sessao.getUsuario();
        String base64 = user != null ? user.getFotoPerfil() : null;

        Image imagem = ImagemUtils.fromBase64(base64);
        if (imagem == null) {
            imagem = ImagemUtils.carregarImagemOuPadrao("/peba.png",
                    "https://cdn-icons-png.flaticon.com/512/847/847969.png");
        }

        imgAvatar.setImage(imagem);
        imgAvatar.setFitWidth(AppConstants.AVATAR_EXTRA_GRANDE);
        imgAvatar.setFitHeight(AppConstants.AVATAR_EXTRA_GRANDE);
        imgAvatar.setPreserveRatio(true);
        imgAvatar.setSmooth(true);
    }

    private ScrollPane criarScrollPane(StackPane content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll-pane-info");
        return scroll;
    }

    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-info-perfil.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-crop.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("⚠️ Erro ao carregar CSS: " + e.getMessage());
        }
    }
}