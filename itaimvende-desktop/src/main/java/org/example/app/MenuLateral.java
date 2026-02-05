package org.example.app;

import javafx.animation.FadeTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.session.Sessao;
import org.example.ui.auth.TelaLogin;
import org.example.ui.busca.TelaBusca;
import org.example.ui.favoritos.TelaFavoritos;
import org.example.ui.chat.TelaChatUnificada;

import java.util.Arrays;
import java.util.List;

/**
 * Menu lateral do app.
 * Tem atalhos principais e uma lista de categorias que abre/fecha.
 */
public class MenuLateral {

    private final List<String> categorias = Arrays.asList(
            "Imóveis", "Autos e Peças", "Celulares e Telefonia",
            "Casa e Decoração", "Esportes e Fitness", "Serviços",
            "Moda e Beleza", "Infantil", "Animais", "Música e Hobbies",
            "Agro e Indústria", "Comércio e Escritório"
    );

    private boolean categoriasAbertas = false;
    private VBox containerSubcategorias;
    private Label setaCategorias;

    /**
     * Monta o menu lateral completo.
     *
     * @param stage stage principal
     * @param acaoFechar ação que fecha o menu (vem do LayoutPadrao)
     * @return VBox do menu
     */
    public VBox criar(Stage stage, Runnable acaoFechar) {
        VBox menu = new VBox();
        menu.setPrefWidth(AppConstants.MENU_LATERAL_LARGURA);
        menu.getStyleClass().add("menu-lateral");

        menu.getChildren().addAll(
                criarBotaoFecharSutil(acaoFechar),
                criarHeader(acaoFechar),
                criarItensMenu(stage, acaoFechar),
                criarEspacador(),
                criarRodape(stage)
        );

        carregarEstilos(menu);
        return menu;
    }

    /**
     * Botão de voltar/fechar no topo.
     * Ele só chama a ação recebida de fora.
     */
    private HBox criarBotaoFecharSutil(Runnable acaoFechar) {
        HBox container = new HBox();
        container.setPadding(new Insets(10, 10, 0, 10));
        container.setAlignment(Pos.CENTER_LEFT);

        StackPane btnFechar = new StackPane();
        btnFechar.getStyleClass().add("btn-fechar-sutil");
        btnFechar.setCursor(javafx.scene.Cursor.HAND);

        Label icone = new Label("←");
        icone.getStyleClass().add("icone-fechar-sutil");
        icone.setMouseTransparent(true);

        btnFechar.getChildren().add(icone);

        btnFechar.setOnMouseEntered(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), btnFechar);
            scale.setToX(1.1);
            scale.setToY(1.1);
            scale.play();
        });

        btnFechar.setOnMouseExited(e -> {
            ScaleTransition scale = new ScaleTransition(Duration.millis(150), btnFechar);
            scale.setToX(1.0);
            scale.setToY(1.0);
            scale.play();
        });

        btnFechar.setOnMouseClicked(e -> {
            ScaleTransition click = new ScaleTransition(Duration.millis(80), btnFechar);
            click.setToX(0.9);
            click.setToY(0.9);
            click.setOnFinished(ev -> {
                acaoFechar.run();
            });
            click.play();
        });

        container.getChildren().add(btnFechar);
        return container;
    }

    /**
     * Atalhos principais do menu e a parte de categorias.
     */
    private VBox criarItensMenu(Stage stage, Runnable acaoFechar) {
        VBox container = new VBox(8);
        container.setPadding(new Insets(20));

        container.getChildren().add(criarItemBase("Favoritos", "›", () -> {
            acaoFechar.run();
            new TelaFavoritos().start(stage);
        }));

        container.getChildren().add(criarItemBase("Conversas", "›", () -> {
            acaoFechar.run();
            new TelaChatUnificada().start(stage);
        }));

        HBox btnCategorias = criarItemBase("Categorias", "›", null);

        containerSubcategorias = criarListaSubcategorias(stage, acaoFechar);
        containerSubcategorias.setVisible(false);
        containerSubcategorias.setManaged(false);

        btnCategorias.setOnMouseClicked(e -> toggleCategorias());

        container.getChildren().add(btnCategorias);
        container.getChildren().add(containerSubcategorias);

        return container;
    }

    /**
     * Abre/fecha a lista de categorias com animação.
     */
    private void toggleCategorias() {
        categoriasAbertas = !categoriasAbertas;

        containerSubcategorias.setVisible(categoriasAbertas);
        containerSubcategorias.setManaged(categoriasAbertas);

        if (setaCategorias != null) {
            RotateTransition rotate = new RotateTransition(Duration.millis(250), setaCategorias);
            if (categoriasAbertas) {
                rotate.setToAngle(90);
                setaCategorias.setStyle("-fx-text-fill: #44BD32;");
            } else {
                rotate.setToAngle(0);
                setaCategorias.setStyle("");
            }
            rotate.play();
        }

        if (categoriasAbertas) {
            FadeTransition ft = new FadeTransition(Duration.millis(250), containerSubcategorias);
            ft.setFromValue(0);
            ft.setToValue(1);
            ft.play();
        }
    }

    /**
     * Cria a lista rolável com as categorias.
     */
    private VBox criarListaSubcategorias(Stage stage, Runnable acaoFechar) {
        VBox lista = new VBox(2);
        lista.setPadding(new Insets(5, 0, 0, 18));

        for (String cat : categorias) {
            HBox itemSub = new HBox(12);
            itemSub.setAlignment(Pos.CENTER_LEFT);
            itemSub.setPadding(new Insets(10, 10, 10, 15));

            itemSub.getStyleClass().add("menu-item-sub");
            itemSub.setCursor(javafx.scene.Cursor.HAND);
            itemSub.setPickOnBounds(true);

            itemSub.getChildren().addAll(
                    carregarIconeCategoria(cat),
                    criarLabel(cat, "menu-sub-texto", true)
            );

            itemSub.setOnMouseClicked(e -> {
                System.out.println("Navegar para: " + cat);
                acaoFechar.run();
                new TelaBusca().start(stage, cat);
            });

            lista.getChildren().add(itemSub);
        }

        ScrollPane scroll = new ScrollPane(lista);
        scroll.setFitToWidth(true);
        scroll.setMaxHeight(300);
        scroll.getStyleClass().add("scroll-menu-lateral");

        return new VBox(scroll);
    }

    /**
     * Cria um item padrão do menu (texto + seta).
     */
    private HBox criarItemBase(String texto, String iconeDireita, Runnable acao) {
        Label lblTexto = criarLabel(texto, "menu-item-texto", true);

        Label lblIcone = criarLabel(iconeDireita, "menu-item-seta", true);
        lblIcone.setAlignment(Pos.CENTER);

        StackPane iconContainer = new StackPane(lblIcone);
        iconContainer.setMinSize(30, 30);
        iconContainer.setMaxSize(30, 30);
        iconContainer.setPrefSize(30, 30);
        iconContainer.setAlignment(Pos.CENTER);

        HBox item = new HBox(lblTexto, iconContainer);
        HBox.setHgrow(lblTexto, Priority.ALWAYS);

        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(8, 15, 8, 15));

        item.getStyleClass().add("menu-item");
        item.setCursor(javafx.scene.Cursor.HAND);
        item.setPickOnBounds(true);

        if ("Categorias".equals(texto)) {
            setaCategorias = lblIcone;
        }

        if (acao != null) {
            item.setOnMouseClicked(e -> acao.run());
        }
        return item;
    }

    /**
     * Parte de baixo do menu (configurações e sair).
     */
    private VBox criarRodape(Stage stage) {
        VBox rodape = new VBox(5);
        rodape.setPadding(new Insets(20));
        rodape.getChildren().addAll(
                new Separator(),
                criarItemBase("Configurações", "›", null),
                criarItemBase("Sair", "›", () -> {
                    Sessao.limpar();
                    try { new TelaLogin().start(stage); } catch (Exception ignored) {}
                })
        );
        return rodape;
    }

    /**
     * Header do menu com a logo.
     */
    private StackPane criarHeader(Runnable acaoFechar) {
        StackPane header = new StackPane();
        header.setPadding(new Insets(30, 15, 30, 15));
        header.getStyleClass().add("menu-header");

        ImageView logo = new ImageView();
        try {
            logo.setImage(new Image(getClass().getResourceAsStream("/images/header1-logo.png")));
            logo.setFitWidth(AppConstants.MENU_LOGO_LARGURA);
            logo.setPreserveRatio(true);
        } catch (Exception e) {
            logo.setFitWidth(0);
        }

        StackPane.setAlignment(logo, Pos.CENTER);
        header.getChildren().add(logo);

        return header;
    }

    /**
     * Carrega o ícone da categoria (quando tem).
     */
    private ImageView carregarIconeCategoria(String nome) {
        String path = "/images/cat_default.png";
        if (nome.contains("Imóveis")) path = "/images/cat_house.png";
        else if (nome.contains("Autos")) path = "/images/cat_car.png";
        else if (nome.contains("Celulares")) path = "/images/cat_phone.png";
        else if (nome.contains("Casa")) path = "/images/cat_sofa.png";
        else if (nome.contains("Esportes")) path = "/images/cat_ball.png";
        else if (nome.contains("Moda")) path = "/images/cat_shirt.png";

        ImageView img = new ImageView();
        img.setMouseTransparent(true);
        try {
            var res = getClass().getResourceAsStream(path);
            if (res != null) {
                img.setImage(new Image(res));
                img.setFitWidth(18);
                img.setFitHeight(18);
                img.setOpacity(0.7);
            }
        } catch (Exception ignored) {}
        return img;
    }

    /**
     * Cria label já com a classe de estilo.
     */
    private Label criarLabel(String texto, String estilo, boolean mouseTransparent) {
        Label lbl = new Label(texto);
        lbl.getStyleClass().add(estilo);
        if (mouseTransparent) lbl.setMouseTransparent(true);
        return lbl;
    }

    /**
     * Espaçador pra empurrar o rodapé pro final.
     */
    private VBox criarEspacador() {
        VBox v = new VBox();
        VBox.setVgrow(v, Priority.ALWAYS);
        return v;
    }

    /**
     * Carrega o CSS do menu lateral.
     */
    private void carregarEstilos(VBox menu) {
        try {
            menu.getStylesheets().add(getClass().getResource("/styles/styles-menu.css").toExternalForm());
        } catch (Exception ignored) {}
    }
}