package org.example.ui.home;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.app.AppConfig;
import org.example.app.Cabecalho;
import org.example.app.MenuLateral;
import org.example.app.Navegacao;
import org.example.client.AnuncioApi;
import org.example.model.Anuncio;
import org.example.ui.componets.CardAnuncio;
import org.example.ui.produto.TelaDetalhes;
import org.example.ui.busca.TelaBusca;

import java.util.ArrayList;
import java.util.List;

/**
 * Tela principal da aplicação que funciona como a vitrine virtual
 * Centraliza a navegação, exibe destaques, categorias e a grade de produtos disponíveis
 * Gerencia a responsividade e o carregamento inicial de dados
 */
public class TelaPrincipal {

    // Componentes de UI
    private FlowPane gradeProdutos; // ← MUDEI PARA FlowPane
    private VBox menuLateral;
    private boolean menuAberto = false;

    // Dependências
    private final AnuncioApi anuncioApi = new AnuncioApi();
    private BannerHome bannerHome;

    /**
     * Inicializa a estrutura completa da Home e define os comportamentos visuais
     * Configura o layout responsivo que se adapta ao redimensionamento da janela
     *
     * @param stage O palco principal onde a cena será montada
     */
    public void start(Stage stage) {
        // --- 1. Configuração da Busca ---
        TextField txtBusca = new TextField();

        // --- 2. Estrutura Base ---
        menuLateral = new MenuLateral().criar(stage, this::alternarMenu);
        menuLateral.setMinWidth(280);
        menuLateral.setMaxWidth(280);
        menuLateral.setTranslateX(-280);

        HBox topo = Cabecalho.criar(stage, txtBusca, this::alternarMenu);

        // --- 3. Componentes da Home (Vitrine) ---

        // A. Banner
        bannerHome = new BannerHome();
        VBox banner = bannerHome.criar(stage);

        // B. Barra de Categorias
        CategoriasHome categoriasHome = new CategoriasHome();
        ScrollPane barraCategorias = categoriasHome.criar(catClicada -> {
            new TelaBusca(catClicada).start(stage);
        });
        VBox.setMargin(barraCategorias, new Insets(10, 0, 10, 0));

        // C. Grade de Produtos (Mostra tudo inicialmente ou destaques)
        gradeProdutos = criarGrade();

        // --- 4. Layout Final ---
        VBox conteudoRolavel = new VBox(10);
        conteudoRolavel.setStyle("-fx-background-color: #f4f4f4;");
        conteudoRolavel.getChildren().addAll(banner, barraCategorias, gradeProdutos);
        conteudoRolavel.setPadding(new Insets(40, 0, 30, 0));

        ScrollPane scrollPane = criarScrollPane(conteudoRolavel);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox layoutVertical = new VBox(topo, scrollPane);

        StackPane root = new StackPane(layoutVertical, menuLateral);
        root.setAlignment(Pos.CENTER_LEFT);
        StackPane.setAlignment(menuLateral, Pos.CENTER_LEFT);

        Scene scene = new Scene(root, AppConfig.LARGURA_INICIAL, AppConfig.ALTURA_INICIAL);
        carregarEstilos(scene);

        // Listener para ajustar padding responsivamente
        // Monitora a largura da janela para calcular as margens laterais dinamicamente
        scene.widthProperty().addListener((obs, oldVal, newVal) -> {
            double largura = newVal.doubleValue();
            double paddingLateral;

            if (largura >= 1600) {
                paddingLateral = 80; // Telas grandes
            } else if (largura >= 1366) {
                paddingLateral = 60; // Tela padrão
            } else if (largura >= 1200) {
                paddingLateral = 40;  // Tela média
            } else if (largura >= 1000) {
                paddingLateral = 30;  // Tela pequena
            } else {
                paddingLateral = 20;  // Tela muito pequena
            }

            gradeProdutos.setPadding(new Insets(0, paddingLateral, 30, paddingLateral));
        });

        Navegacao.configurarJanela(stage, scene, "Home - ItaimVende", true);

        // Carrega a vitrine inicial (sem filtros)
        carregarAnunciosIniciais();
    }

    /**
     * Configura o container de fluxo onde os cards de produtos serão inseridos
     * Define o espaçamento entre itens e o alinhamento padrão
     *
     * @return O painel FlowPane pronto para receber conteúdo
     */
    private FlowPane criarGrade() {
        FlowPane grade = new FlowPane();
        grade.setHgap(20);
        grade.setVgap(20);
        grade.setPadding(new Insets(0, 60, 30, 60)); // Padding reduzido
        grade.setAlignment(Pos.CENTER_LEFT); // Centraliza verticalmente, alinha à esquerda horizontalmente
        grade.getChildren().add(new Label("Carregando ofertas..."));
        return grade;
    }

    /**
     * Envolve o conteúdo principal em uma área de rolagem vertical
     * Remove o fundo padrão para manter a consistência visual da tela
     *
     * @param conteudo O componente que pode exceder a altura da tela
     * @return ScrollPane configurado
     */
    private ScrollPane criarScrollPane(Region conteudo) {
        ScrollPane sp = new ScrollPane(conteudo);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background: #f4f4f4; -fx-background-color: transparent;");
        sp.setPannable(true);
        return sp;
    }

    /**
     * Executa a animação de deslizar o menu lateral
     * Alterna entre os estados visível e oculto movendo o componente no eixo X
     */
    private void alternarMenu() {
        TranslateTransition t = new TranslateTransition(Duration.millis(300), menuLateral);
        t.setToX(menuAberto ? -280 : 0);
        menuAberto = !menuAberto;
        t.play();
    }

    /**
     * Realiza a chamada assíncrona para buscar os produtos iniciais da vitrine
     * Atualiza a interface na thread principal após o retorno da API
     */
    private void carregarAnunciosIniciais() {
        anuncioApi.buscarTodos()
                .thenAccept(lista -> {
                    Platform.runLater(() -> atualizarGrid(lista));
                })
                .exceptionally(ex -> {
                    Platform.runLater(() -> gradeProdutos.getChildren().setAll(new Label("Erro de conexão.")));
                    return null;
                });
    }

    /**
     * Renderiza a lista de anúncios recebida no painel de grade
     * Cria os cards individuais e configura os eventos de clique para detalhes
     *
     * @param listaAnuncios Lista de objetos contendo os dados dos produtos
     */
    private void atualizarGrid(List<Anuncio> listaAnuncios) {
        gradeProdutos.getChildren().clear();

        if (listaAnuncios == null || listaAnuncios.isEmpty()) {
            VBox emptyState = new VBox(10);
            emptyState.setAlignment(Pos.CENTER);
            emptyState.setPadding(new Insets(50));
            emptyState.getChildren().add(new Label("Nenhuma oferta no momento."));
            gradeProdutos.getChildren().add(emptyState);
            return;
        }

        for (Anuncio a : listaAnuncios) {
            CardAnuncio card = new CardAnuncio(a);
            card.setOnMouseClicked(e -> new TelaDetalhes().start((Stage) card.getScene().getWindow(), a));
            gradeProdutos.getChildren().add(card);
        }
    }

    /**
     * Carrega as folhas de estilo CSS para compor o visual da tela
     * Inclui estilos específicos para banners busca e categorias
     *
     * @param scene A cena onde os estilos serão aplicados
     */
    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-banner.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-categorias.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-scrollbar.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/styles/styles-busca.css").toExternalForm());

        } catch (Exception ignored) {
            System.err.println("Erro ao carregar CSS");
        }
    }
}