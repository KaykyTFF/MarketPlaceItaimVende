package org.example.ui.produto;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.example.app.AppConfig;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.Anuncio;
import org.example.model.UsuarioDTO;
import org.example.session.Sessao;
import org.example.util.ImagemUtils;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.example.app.AppConstants;

/**
 * Controlador responsável pela gestão dos anúncios criados pelo usuário logado
 * Permite visualizar editar e excluir publicações próprias através de uma interface em grade
 * Conecta com a API para buscar e manipular os dados persistidos
 */
public class TelaMeusAnuncios {

    private static final String API_URL = AppConfig.URL_ANUNCIOS;
    private static final double CARD_LARGURA = AppConstants.CARD_ANUNCIO_LARGURA;
    private static final double CARD_IMAGEM_LARGURA = AppConstants.CARD_ANUNCIO_IMAGEM_LARGURA;
    private static final double CARD_IMAGEM_ALTURA = AppConstants.CARD_ANUNCIO_IMAGEM_ALTURA;

    private FlowPane gridAnuncios;

    // 1. Atributo para guardar a janela atual
    private Stage stage;

    /**
     * Inicializa a interface gráfica de gerenciamento e configura o layout da grade de anúncios
     * Salva a referência da janela para permitir a navegação correta para a tela de edição posteriormente
     *
     * @param stage Janela principal onde a cena será renderizada
     */
    public void start(Stage stage) {
        // 2. Guarda a referência do stage recebido
        this.stage = stage;

        Label lblTitulo = new Label("Gerenciar Meus Anúncios");
        lblTitulo.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #333;");

        HBox containerTitulo = new HBox(lblTitulo);
        containerTitulo.setPadding(new Insets(20, 0, 0, 30));

        gridAnuncios = new FlowPane();
        gridAnuncios.setHgap(20);
        gridAnuncios.setVgap(20);
        gridAnuncios.setPadding(new Insets(30));
        gridAnuncios.setAlignment(Pos.TOP_LEFT);

        ScrollPane scrollPane = new ScrollPane(gridAnuncios);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        VBox layoutConteudo = new VBox(containerTitulo, scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        Scene scene = new LayoutPadrao().criarCena(stage, layoutConteudo);
        Navegacao.configurarJanela(stage, scene, "Gerenciar Meus Anúncios", true);

        carregarMeusAnuncios();
    }

    /**
     * Realiza a busca assíncrona dos anúncios na API e filtra apenas aqueles pertencentes ao usuário da sessão atual
     * Utiliza o Jackson para desserializar a lista e atualiza a interface na thread principal
     */
    private void carregarMeusAnuncios() {
        UsuarioDTO usuarioLogado = Sessao.getUsuario();

        if (usuarioLogado == null) {
            Platform.runLater(() -> {
                gridAnuncios.getChildren().clear();
                gridAnuncios.getChildren().add(new Label("Faça login para ver seus anúncios."));
            });
            return;
        }

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .GET()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            ObjectMapper mapper = new ObjectMapper();
                            mapper.registerModule(new JavaTimeModule());
                            mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
                            List<Anuncio> todos = mapper.readValue(response.body(), new TypeReference<List<Anuncio>>() {});

                            List<Anuncio> meus = todos.stream()
                                    .filter(a -> a.getUsuarioId() != null && a.getUsuarioId().equals(usuarioLogado.getId()))
                                    .collect(Collectors.toList());

                            Platform.runLater(() -> atualizarTela(meus));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    /**
     * Renderiza os cartões de anúncio no painel ou exibe mensagem caso a lista esteja vazia
     *
     * @param anuncios Lista filtrada de anúncios do usuário
     */
    private void atualizarTela(List<Anuncio> anuncios) {
        gridAnuncios.getChildren().clear();

        if (anuncios.isEmpty()) {
            Label lbl = new Label("Você ainda não tem anúncios ativos.");
            lbl.setStyle("-fx-font-size: 16px; -fx-text-fill: gray;");
            gridAnuncios.getChildren().add(lbl);
            return;
        }

        for (Anuncio a : anuncios) {
            gridAnuncios.getChildren().add(criarCardGerencia(a));
        }
    }

    /**
     * Constrói o componente visual do anúncio contendo imagem título preço e botões de ação
     * Aplica sombreamento e bordas arredondadas para destacar o item na grade
     *
     * @param anuncio Objeto contendo os dados a serem exibidos
     * @return O container vertical formatado como um cartão
     */
    private VBox criarCardGerencia(Anuncio anuncio) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.08), 10, 0, 0, 0); -fx-background-radius: 12;");
        card.setPrefWidth(CARD_LARGURA);
        card.setMinWidth(CARD_LARGURA);
        card.setMaxWidth(CARD_LARGURA);

        StackPane imageContainer = criarContainerImagem(anuncio.getFotoCapa());
        Label lblTitulo = criarLabelTitulo(anuncio.getTitulo());
        Label lblPreco = criarLabelPreco(anuncio.getPreco());

        // Passa o objeto completo para criar os botões
        HBox boxBotoes = criarBotoesAcao(anuncio);

        card.getChildren().addAll(imageContainer, lblTitulo, lblPreco, boxBotoes);
        return card;
    }

    /**
     * Gera os botões de controle para editar ou remover o anúncio
     * Configura a navegação para a tela de edição reaproveitando a janela atual
     *
     * @param anuncio O anúncio alvo das ações
     * @return Container horizontal com os botões
     */
    private HBox criarBotoesAcao(Anuncio anuncio) {
        HBox boxBotoes = new HBox(10);
        boxBotoes.setAlignment(Pos.CENTER);

        Button btnEditar = new Button("Editar");
        btnEditar.setStyle("-fx-background-color: #ffc107; -fx-text-fill: black; -fx-font-weight: bold; -fx-cursor: hand;");
        btnEditar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnEditar, Priority.ALWAYS);

        // 3. CORREÇÃO: Usa 'this.stage' para navegar na MESMA janela
        btnEditar.setOnAction(e -> {
            TelaVender telaEdicao = new TelaVender();
            telaEdicao.prepararParaEdicao(anuncio);
            telaEdicao.start(this.stage); // <--- O Pulo do Gato está aqui!
        });

        Button btnExcluir = new Button("Excluir");
        btnExcluir.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        btnExcluir.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnExcluir, Priority.ALWAYS);
        btnExcluir.setOnAction(e -> deletarAnuncio(anuncio.getId()));

        boxBotoes.getChildren().addAll(btnEditar, btnExcluir);
        return boxBotoes;
    }

    // ... (Os métodos criarContainerImagem, criarLabelTitulo, criarLabelPreco, deletarAnuncio continuam iguais)

    /**
     * Configura a área de exibição da imagem do produto com recorte arredondado e redimensionamento proporcional
     * Exibe um fundo padrão caso a imagem não esteja disponível
     *
     * @param capaBase64 String da imagem codificada em Base64
     * @return StackPane contendo a visualização da imagem
     */
    private StackPane criarContainerImagem(String capaBase64) {
        StackPane imageContainer = new StackPane();
        imageContainer.setPrefSize(CARD_IMAGEM_LARGURA, CARD_IMAGEM_ALTURA);
        imageContainer.setMinSize(CARD_IMAGEM_LARGURA, CARD_IMAGEM_ALTURA);
        imageContainer.setMaxSize(CARD_IMAGEM_LARGURA, CARD_IMAGEM_ALTURA);

        Rectangle clip = new Rectangle(CARD_IMAGEM_LARGURA, CARD_IMAGEM_ALTURA);
        clip.setArcWidth(10); clip.setArcHeight(10);
        imageContainer.setClip(clip);

        ImageView imgView = new ImageView();
        if (capaBase64 != null && !capaBase64.isEmpty()) {
            Image imagemReal = ImagemUtils.fromBase64(capaBase64);
            if (imagemReal != null) {
                imgView.setImage(imagemReal);
                double scale = Math.max(CARD_IMAGEM_LARGURA / imagemReal.getWidth(), CARD_IMAGEM_ALTURA / imagemReal.getHeight());
                imgView.setFitWidth(imagemReal.getWidth() * scale);
                imgView.setFitHeight(imagemReal.getHeight() * scale);
                imgView.setPreserveRatio(true);
            } else { imageContainer.setStyle("-fx-background-color: #f0f2f5;"); }
        } else { imageContainer.setStyle("-fx-background-color: #f0f2f5;"); }

        imageContainer.getChildren().add(imgView);
        StackPane.setAlignment(imgView, Pos.CENTER);
        return imageContainer;
    }

    private Label criarLabelTitulo(String titulo) {
        Label lbl = new Label(titulo);
        lbl.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #333;");
        lbl.setWrapText(true);
        lbl.setMaxHeight(40);
        return lbl;
    }

    private Label criarLabelPreco(Double preco) {
        Label lbl = new Label("R$ " + preco);
        lbl.setStyle("-fx-text-fill: green; -fx-font-weight: bold; -fx-font-size: 15px;");
        return lbl;
    }

    /**
     * Envia requisição de exclusão para a API e atualiza a listagem automaticamente após o sucesso
     *
     * @param id Identificador único do anúncio a ser removido
     */
    private void deletarAnuncio(Long id) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + "/" + id))
                .DELETE()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> Platform.runLater(this::carregarMeusAnuncios));
    }
}