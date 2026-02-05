package org.example.ui.produto;

import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.client.UsuarioApi;
import org.example.model.Anuncio;
import org.example.session.FavoritosManager;
import org.example.session.Sessao;
import org.example.ui.home.TelaPrincipal;
import org.example.ui.profile.TelaMeuPerfil;
import org.example.ui.profile.TelaPerfilPublico;
import org.example.util.*;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

/**
 * Controlador da tela de visualização detalhada de um anúncio
 * Responsável por apresentar todas as informações do produto, galeria de imagens e opções de contato com o vendedor
 * Gerencia também a lógica de favoritos e a navegação para o perfil do anunciante
 */
public class TelaDetalhes {

    private ImageView imgPrincipalView;
    private final UsuarioApi usuarioApi = new UsuarioApi();
    private Image imgHeartRed;
    private Image imgHeartWhite;
    private String currentBase64Image;
    private int indiceFotoAtual = 0;
    private Anuncio anuncioAtual;
    private Button btnSetaEsq, btnSetaDir;

    /**
     * Inicializa a interface gráfica organizando o layout em três colunas principais
     * Configura a barra de navegação superior e carrega os estilos CSS específicos
     *
     * @param stage O palco principal onde a cena será renderizada
     * @param anuncio O objeto contendo os dados do produto a ser exibido
     */
    public void start(Stage stage, Anuncio anuncio) {
        this.anuncioAtual = anuncio;
        carregarRecursos();

        HBox topBar = new HBox(criarBotaoVoltar(stage));
        topBar.setPadding(new Insets(20, 0, 10, 80));

        VBox colFotos = criarGaleriaFotos(stage);
        VBox colInfo = criarInfoCentro(anuncio);
        VBox colAcoes = criarCardDireito(anuncio, stage);  // Passa o stage

        HBox.setHgrow(colInfo, Priority.ALWAYS);

        HBox layout = new HBox(40, colFotos, colInfo, colAcoes);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(10, 80, 50, 80));

        VBox root = new VBox(5, topBar, layout);
        root.getStyleClass().add("fundo-pagina");

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("scroll-pane");

        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);

        String tituloJanela = anuncio.getTitulo().replace("[DOAÇÃO]", "").trim();
        Navegacao.configurarJanela(stage, scene, tituloJanela, true);
    }

    /**
     * Pré-carrega os recursos gráficos estáticos como ícones de favorito
     * Evita atrasos na interface durante a interação do usuário
     */
    private void carregarRecursos() {
        try {
            imgHeartRed = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/red.png")));
            imgHeartWhite = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/images/white.png")));
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagens de coracao");
        }
    }

    /**
     * Monta o componente de galeria com a imagem principal e controles de navegação
     * Inclui o botão de favoritar sobreposto e a faixa de miniaturas na parte inferior
     *
     * @param stage Necessário para abrir o modo de tela cheia ao clicar na imagem
     * @return O container vertical com a estrutura da galeria montada
     */
    private VBox criarGaleriaFotos(Stage stage) {
        imgPrincipalView = new ImageView();
        imgPrincipalView.setFitWidth(300);
        imgPrincipalView.setFitHeight(400);
        imgPrincipalView.setPreserveRatio(true);
        imgPrincipalView.setStyle("-fx-cursor: hand;");

        imgPrincipalView.setOnMouseClicked(e -> {
            if (currentBase64Image != null) abrirImagemTelaCheia(stage, currentBase64Image);
        });

        ImageView iconHeart = new ImageView();
        iconHeart.setFitWidth(28);
        iconHeart.setFitHeight(28);
        iconHeart.getStyleClass().add("img-coracao");
        configurarLogicaFavorito(iconHeart);

        // Cria os botoes antes de chamar atualizarFotoPrincipal para evitar NullPointer
        btnSetaEsq = criarBotaoSeta("←", -1);
        btnSetaDir = criarBotaoSeta("→", 1);

        if (anuncioAtual.getImagens() != null && !anuncioAtual.getImagens().isEmpty()) {
            atualizarFotoPrincipal(0);
        } else {
            btnSetaEsq.setVisible(false);
            btnSetaDir.setVisible(false);
        }

        StackPane frame = new StackPane(imgPrincipalView, iconHeart, btnSetaEsq, btnSetaDir);
        frame.getStyleClass().add("frame-foto-branca");
        frame.setPrefSize(380, 450);

        StackPane.setAlignment(iconHeart, Pos.TOP_RIGHT);
        StackPane.setMargin(iconHeart, new Insets(15));
        StackPane.setAlignment(btnSetaEsq, Pos.CENTER_LEFT);
        StackPane.setMargin(btnSetaEsq, new Insets(0, 0, 0, 5));
        StackPane.setAlignment(btnSetaDir, Pos.CENTER_RIGHT);
        StackPane.setMargin(btnSetaDir, new Insets(0, 5, 0, 0));

        return new VBox(frame, criarMiniaturas());
    }

    /**
     * Cria os botões laterais para navegar entre as fotos da galeria
     *
     * @param texto Símbolo a ser exibido no botão
     * @param direcao Valor inteiro para incrementar ou decrementar o índice atual
     * @return O botão configurado com evento de clique
     */
    private Button criarBotaoSeta(String texto, int direcao) {
        Button btn = new Button(texto);
        btn.getStyleClass().add("btn-seta-navegacao");
        btn.setOnAction(e -> {
            int novoIndice = indiceFotoAtual + direcao;
            int qtdFotos = anuncioAtual.getImagens().size();
            if (novoIndice >= 0 && novoIndice < qtdFotos) {
                atualizarFotoPrincipal(novoIndice);
            }
        });
        return btn;
    }

    /**
     * Atualiza a imagem exibida no visualizador principal
     * Controla a visibilidade das setas de navegação dependendo da posição na lista
     *
     * @param indice Posição da imagem na lista de fotos do anúncio
     */
    private void atualizarFotoPrincipal(int indice) {
        if (anuncioAtual.getImagens() == null || anuncioAtual.getImagens().isEmpty()) return;
        this.indiceFotoAtual = indice;
        this.currentBase64Image = anuncioAtual.getImagens().get(indice).getFotoBase64();
        ImagemUtils.carregarEmImageView(imgPrincipalView, this.currentBase64Image);
        atualizarVisibilidadeSetas();
    }

    private void atualizarVisibilidadeSetas() {
        int qtd = anuncioAtual.getImagens() != null ? anuncioAtual.getImagens().size() : 0;
        btnSetaEsq.setVisible(indiceFotoAtual > 0);
        btnSetaDir.setVisible(indiceFotoAtual < qtd - 1);
    }

    /**
     * Gera a faixa horizontal de miniaturas abaixo da foto principal
     * Limita a exibição às primeiras 5 imagens para manter o layout consistente
     *
     * @return Container horizontal com as imagens reduzidas
     */
    private HBox criarMiniaturas() {
        HBox box = new HBox(10);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(10, 0, 0, 0));

        if (anuncioAtual.getImagens() == null) return box;

        int max = Math.min(anuncioAtual.getImagens().size(), 5);
        for (int i = 0; i < max; i++) {
            final int indice = i;
            String base64 = anuncioAtual.getImagens().get(i).getFotoBase64();

            ImageView thumbView = new ImageView();
            thumbView.setFitWidth(50);
            thumbView.setFitHeight(50);
            thumbView.setPreserveRatio(true);
            ImagemUtils.carregarEmImageView(thumbView, base64);

            StackPane thumbContainer = new StackPane(thumbView);
            thumbContainer.getStyleClass().add("thumb-foto");
            thumbContainer.setStyle("-fx-cursor: hand;");

            // Clip arredonda as bordas da miniatura
            Rectangle clip = new Rectangle(50, 50);
            clip.setArcWidth(8);
            clip.setArcHeight(8);
            thumbContainer.setClip(clip);

            thumbContainer.setOnMouseClicked(e -> atualizarFotoPrincipal(indice));
            box.getChildren().add(thumbContainer);
        }
        return box;
    }

    /**
     * Define o comportamento do botão de favorito
     * Gerencia a animação de pulso ao clicar e a persistência do estado no gerenciador
     *
     * @param btnHeart O componente visual da imagem do coração
     */
    private void configurarLogicaFavorito(ImageView btnHeart) {
        if (imgHeartWhite != null) btnHeart.setImage(imgHeartWhite);
        if (Sessao.getUsuario() == null) {
            btnHeart.setVisible(false);
            return;
        }

        boolean isFav = FavoritosManager.isFavorito(anuncioAtual);
        btnHeart.setImage(isFav ? imgHeartRed : imgHeartWhite);
        btnHeart.setUserData(isFav);

        btnHeart.setOnMouseClicked(e -> {
            ScaleTransition pulse = new ScaleTransition(Duration.millis(100), btnHeart);
            pulse.setFromX(1.0);
            pulse.setFromY(1.0);
            pulse.setToX(1.2);
            pulse.setToY(1.2);
            pulse.setCycleCount(2);
            pulse.setAutoReverse(true);
            pulse.play();

            FavoritosManager.alternar(anuncioAtual);

            boolean novoEstado = FavoritosManager.isFavorito(anuncioAtual);
            btnHeart.setImage(novoEstado ? imgHeartRed : imgHeartWhite);
            btnHeart.setUserData(novoEstado);
        });
    }

    /**
     * Constrói a coluna central com as informações textuais do anúncio
     * Formata datas, localização e organiza a descrição e os detalhes técnicos
     *
     * @param anuncio O modelo de dados contendo as informações
     * @return O painel vertical preenchido com os textos formatados
     */
    private VBox criarInfoCentro(Anuncio anuncio) {
        String tituloLimpo = anuncio.getTitulo().replace("[DOAÇÃO]", "").trim();
        Label lblTitulo = styleLabel(tituloLimpo, "titulo-principal");
        lblTitulo.setWrapText(true);

        String dataFormatada = "Recentemente";
        if (anuncio.getCriadoEm() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            dataFormatada = anuncio.getCriadoEm().format(formatter);
        }
        Label lblData = styleLabel("Publicado em " + dataFormatada, "texto-comum");
        lblData.setStyle("-fx-font-size: 12px; -fx-text-fill: #888;");

        String textoLocal = anuncio.getCidade() + " - " + anuncio.getEstado();
        if (anuncio.getBairro() != null && !anuncio.getBairro().isEmpty()) {
            textoLocal = anuncio.getBairro() + ", " + textoLocal;
        }
        Label lblLocal = styleLabel("📍 " + textoLocal, "texto-localizacao");

        Label lblDescricao = styleLabel(anuncio.getDescricao(), "texto-descricao");
        lblDescricao.setWrapText(true);

        VBox boxDetalhesExtras = montarAreaDetalhes(anuncio);

        VBox box = new VBox(15,
                lblTitulo,
                new HBox(15, lblLocal, lblData),
                new Separator(),
                styleLabel("Informações do produto", "titulo-secao"),
                boxDetalhesExtras,
                new Separator(),
                styleLabel("Descrição", "titulo-secao"),
                lblDescricao
        );
        box.setMaxWidth(500);
        return box;
    }

    /**
     * Processa a string de detalhes técnicos e renderiza etiquetas ou grades de atributos
     * Separa tags de condição e categorias em componentes visuais distintos
     *
     * @param anuncio O anúncio contendo a string codificada de detalhes
     * @return Container com os atributos renderizados
     */
    private VBox montarAreaDetalhes(Anuncio anuncio) {
        VBox container = new VBox(15);
        FlowPane gridAtributos = new FlowPane();
        gridAtributos.setHgap(40);
        gridAtributos.setVgap(20);
        gridAtributos.setPrefWrapLength(450);

        if (anuncio.getCategoria() != null)
            gridAtributos.getChildren().add(criarItemGrade("Categoria", anuncio.getCategoria()));

        String condicao = (anuncio.getTipo() != null) ? anuncio.getTipo() : "Usado";
        gridAtributos.getChildren().add(criarItemGrade("Condição", condicao));

        FlowPane tagsPane = new FlowPane();
        tagsPane.setHgap(8);
        tagsPane.setVgap(8);

        // Processa os detalhes extras salvos no formato chave:valor|chave:valor
        if (anuncio.getDetalhes() != null && !anuncio.getDetalhes().isEmpty()) {
            String[] pares = anuncio.getDetalhes().split("\\|");

            for (String par : pares) {
                if (par.contains(":")) {
                    String[] kv = par.split(":", 2);
                    if (kv.length == 2) {
                        String chave = kv[0].trim();
                        String valor = kv[1].trim();

                        // Tags recebem tratamento especial como chips
                        if (chave.equalsIgnoreCase("Etiquetas")) {
                            String[] tags = valor.split(",");
                            for(String t : tags) {
                                Label chip = new Label(t.trim());
                                chip.getStyleClass().add("tag-condicao");
                                tagsPane.getChildren().add(chip);
                            }
                        } else {
                            gridAtributos.getChildren().add(criarItemGrade(chave, valor));
                        }
                    }
                }
            }
        }

        container.getChildren().add(gridAtributos);

        if (!tagsPane.getChildren().isEmpty()) {
            VBox boxTags = new VBox(5, styleLabel("Tags", "subtitulo-info"), tagsPane);
            container.getChildren().add(boxTags);
        }

        return container;
    }

    private VBox criarItemGrade(String chave, String valor) {
        VBox item = new VBox(3);
        Label lblChave = styleLabel(chave, "grade-chave");
        Label lblValor = styleLabel(valor, "grade-valor");
        lblValor.setWrapText(true);
        lblValor.setMaxWidth(150);
        item.getChildren().addAll(lblChave, lblValor);
        return item;
    }

    /**
     * Cria a coluna direita com o resumo de preço e botões de ação
     * Implementa validações críticas para impedir que o usuário negocie consigo mesmo ou sem estar logado
     *
     * @param anuncio O anúncio atual
     * @param stage O palco para renderização de diálogos ou novas telas
     * @return Painel vertical com as ações de conversão
     */
    private VBox criarCardDireito(Anuncio anuncio, Stage stage) {
        boolean isDoacao = anuncio.getPreco() == 0.0 || (anuncio.getTitulo() != null && anuncio.getTitulo().contains("[DOAÇÃO]"));
        Label lblValor;
        Label lblSubtexto;

        if (isDoacao) {
            lblValor = styleLabel("Doação", "preco-grande");
            lblValor.setStyle("-fx-text-fill: #59AA59;");
            lblSubtexto = styleLabel("Item gratuito", "texto-negociavel");
        } else {
            lblValor = styleLabel(FormatadorUtils.formatarPreco(anuncio.getPreco()), "preco-grande");
            lblSubtexto = styleLabel("Preço negociável com o vendedor", "texto-negociavel");
        }

        VBox boxPreco = new VBox(5, lblValor, lblSubtexto);
        boxPreco.getStyleClass().add("card-preco-box");
        boxPreco.setAlignment(Pos.CENTER);

        // --- INÍCIO DA CORREÇÃO ---

        // 1. Cria o botão e define a ação
        Button btnChat = criarBotaoAcao("CHAT COM O VENDEDOR", "btn-chat", "/images/chat.png");

        btnChat.setOnAction(e -> {
            // A. Verifica se o usuário está logado
            if (Sessao.getUsuario() == null) {
                DialogUtils.mostrarAlerta("Login Necessário", "Você precisa entrar na sua conta para negociar.", true);
                return;
            }

            // B. Verifica se o usuário está tentando comprar o próprio item
            if (anuncio.getUsuarioId().equals(Sessao.getUsuario().getId())) {
                DialogUtils.mostrarAlerta("Ação Inválida", "Você não pode iniciar um chat no seu próprio anúncio!", true);
                return;
            }

            // C. Abre a tela de chat passando o Anúncio e o ID do Dono do Anúncio
            try {
                new org.example.ui.chat.TelaChatUnificada(anuncio, anuncio.getUsuarioId()).start(stage);
            } catch (Exception ex) {
                ex.printStackTrace();
                DialogUtils.mostrarErro("Erro", "Não foi possível abrir o chat.");
            }
        });

        // 2. Adiciona o botão ao layout
        VBox boxBotoes = new VBox(15,
                btnChat,
                criarBotaoAcao("WHATSAPP", "btn-whatsapp", "/images/wpp.png")
        );
        boxBotoes.setPadding(new Insets(10, 0, 10, 0));

        // --- FIM DA CORREÇÃO ---

        HBox boxVendedor = criarSecaoVendedor(anuncio, stage);
        VBox container = new VBox(15, boxPreco, boxBotoes, boxVendedor);
        container.setPrefWidth(300);
        container.setMaxWidth(300);
        container.setAlignment(Pos.TOP_CENTER);
        return container;
    }

    /**
     * Monta o bloco com informações do vendedor incluindo avatar e status
     * Carrega os dados do usuário assincronamente caso não estejam presentes no objeto anúncio
     *
     * @param anuncio O anúncio contendo o ID do usuário vendedor
     * @param stage O palco usado para navegar até o perfil público
     * @return O componente visual clicável com os dados do vendedor
     */
    private HBox criarSecaoVendedor(Anuncio anuncio, Stage stage) {  // Recebe o stage como parametro
        Label lblNome = styleLabel("Carregando...", "nome-vendedor");
        Label lblStatus = styleLabel("Vendedor verificado", "info-vendas");
        ImageView imgAvatar = AvatarUtils.criarAvatar(null, 56);

        StackPane avatarContainer = new StackPane(imgAvatar);
        avatarContainer.setStyle("-fx-cursor: hand;");

        VBox txtVendedor = new VBox(2, lblNome, lblStatus);
        txtVendedor.setStyle("-fx-cursor: hand;");

        HBox box = new HBox(15, avatarContainer, txtVendedor);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(10, 0, 0, 0));
        box.setStyle("-fx-cursor: hand;");

        Runnable abrirPerfil = () -> {
            if (anuncio.getUsuario() != null) {
                new TelaPerfilPublico(anuncio.getUsuario()).start(stage);  // Usa o stage recebido
            } else if (anuncio.getUsuarioId() != null) {
                usuarioApi.buscarPorId(anuncio.getUsuarioId()).thenAccept(usuarioDTO -> {
                    if (usuarioDTO != null) {
                        Platform.runLater(() -> {
                            anuncio.setUsuario(usuarioDTO);
                            new TelaPerfilPublico(usuarioDTO).start(stage);
                        });
                    }
                });
            }
        };

        avatarContainer.setOnMouseClicked(e -> abrirPerfil.run());
        txtVendedor.setOnMouseClicked(e -> abrirPerfil.run());
        box.setOnMouseClicked(e -> abrirPerfil.run());

        if (anuncio.getUsuario() != null) {
            lblNome.setText(anuncio.getUsuario().getNome());
            atualizarFotoVendedor(imgAvatar, anuncio.getUsuario().getFotoPerfil());
        } else if (anuncio.getUsuarioId() != null) {
            usuarioApi.buscarPorId(anuncio.getUsuarioId()).thenAccept(usuarioDTO -> {
                if (usuarioDTO != null) {
                    Platform.runLater(() -> {
                        lblNome.setText(usuarioDTO.getNome());
                        anuncio.setUsuario(usuarioDTO);
                        atualizarFotoVendedor(imgAvatar, usuarioDTO.getFotoPerfil());
                    });
                } else {
                    Platform.runLater(() -> lblNome.setText("Vendedor"));
                }
            });
        } else {
            lblNome.setText(anuncio.getContato() != null ? anuncio.getContato() : "Vendedor");
        }

        return box;
    }

    private void abrirPerfilVendedor(org.example.model.UsuarioDTO vendedor) {
        // Busca o Stage corretamente
        Stage stage = (Stage) imgPrincipalView.getScene().getWindow();
        new TelaPerfilPublico(vendedor).start(stage);
    }

    private void atualizarFotoVendedor(ImageView viewExistente, String base64) {
        ImageView novoAvatar = AvatarUtils.criarAvatar(base64, 56);
        viewExistente.setImage(novoAvatar.getImage());
        javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(28, 28, 28);
        viewExistente.setClip(clip);
    }

    /**
     * Exibe um modal em tela cheia com a imagem selecionada em alta resolução
     * Cria uma camada de sobreposição escura com botão de fechar
     *
     * @param stage O palco onde o overlay será adicionado
     * @param base64 A string da imagem a ser renderizada
     */
    private void abrirImagemTelaCheia(Stage stage, String base64) {
        StackPane overlay = new StackPane();
        overlay.setStyle("-fx-background-color: rgba(0, 0, 0, 0.85);");
        overlay.setAlignment(Pos.CENTER);

        ImageView fullScreenImage = new ImageView();
        fullScreenImage.setPreserveRatio(true);
        fullScreenImage.setFitWidth(stage.getScene().getWidth() * 0.9);
        fullScreenImage.setFitHeight(stage.getScene().getHeight() * 0.9);
        ImagemUtils.carregarEmImageView(fullScreenImage, base64);

        Button closeBtn = new Button("X");
        closeBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 24px; -fx-font-weight: bold; -fx-cursor: hand;");
        StackPane.setAlignment(closeBtn, Pos.TOP_RIGHT);
        StackPane.setMargin(closeBtn, new Insets(30));

        Runnable closeAction = () -> ((Pane) stage.getScene().getRoot()).getChildren().remove(overlay);
        overlay.setOnMouseClicked(e -> closeAction.run());
        closeBtn.setOnAction(e -> closeAction.run());
        fullScreenImage.setOnMouseClicked(e -> e.consume());

        overlay.getChildren().addAll(fullScreenImage, closeBtn);
        ((Pane) stage.getScene().getRoot()).getChildren().add(overlay);
    }

    private Button criarBotaoVoltar(Stage stage) {
        Button btn = new Button("⬅");
        btn.getStyleClass().add("btn-voltar-circulo");
        btn.setOnAction(e -> new TelaPrincipal().start(stage));
        return btn;
    }

    private Button criarBotaoAcao(String texto, String classeCss, String iconePath) {
        Button btn = new Button(texto);
        btn.getStyleClass().add(classeCss);
        btn.setMaxWidth(Double.MAX_VALUE);
        ImageView icone = IconeUtils.carregar(iconePath, 20);
        if (icone != null) {
            btn.setGraphic(icone);
        }
        return btn;
    }

    private Label styleLabel(String texto, String classeCss) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add(classeCss);
        return lbl;
    }

    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-detalhes.css").toExternalForm());
        } catch (Exception ignored) {}
    }
}