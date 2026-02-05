package org.example.ui.home;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Componente responsável por renderizar a barra de categorias na tela principal
 * Gerencia a lista de ícones e seus respectivos eventos de clique para filtragem de produtos
 */
public class CategoriasHome {

    private final Map<String, String> categorias = new LinkedHashMap<>();

    /**
     * Inicializa o mapa de dados com as categorias fixas do sistema e seus respectivos ícones
     */
    public CategoriasHome() {
        // Nome da categoria -> caminho do PNG
        categorias.put("Eletrônicos", "/images/cat-eletronicos.png");
        categorias.put("Decoração", "/images/cat-decoracao.png");
        categorias.put("Móveis", "/images/cat-moveis.png");
        categorias.put("Moda", "/images/cat-moda.png");
        categorias.put("Infantil", "/images/cat-infantil.png");
        categorias.put("Esportes", "/images/cat-esportes.png");
        categorias.put("Hobbies", "/images/cat-hobbies.png");
        categorias.put("Serviços", "/images/cat-servicos.png");
    }

    /**
     * Gera o componente visual completo contendo a lista horizontal rolável
     * Configura o layout flexível para se adaptar a diferentes tamanhos de tela sem exibir barras de rolagem padrão
     *
     * @param aoClicar A ação a ser executada quando o usuário seleciona uma categoria específica
     * @return O painel de rolagem configurado pronto para ser adicionado à cena
     */
    public ScrollPane criar(Consumer<String> aoClicar) {
        HBox container = new HBox(20);
        container.getStyleClass().add("container-categorias");
        container.setAlignment(Pos.CENTER);

        for (Map.Entry<String, String> entry : categorias.entrySet()) {
            String nome = entry.getKey();
            String path = entry.getValue();

            VBox item = criarItemCategoria(nome, path, aoClicar);
            container.getChildren().add(item);
        }

        ScrollPane scroll = new ScrollPane(container);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setPannable(true);

        return scroll;
    }

    /**
     * Constrói o elemento visual de uma única categoria com ícone circular e texto
     * Trata falhas de carregamento de imagem para evitar quebras na interface caso o arquivo não exista
     *
     * @param nome O título da categoria a ser exibido
     * @param imagePath O caminho relativo do recurso de imagem
     * @param aoClicar Callback acionado no evento de mouse
     * @return O container vertical representando o item individual
     */
    private VBox criarItemCategoria(String nome, String imagePath, Consumer<String> aoClicar) {
        StackPane circulo = new StackPane();
        circulo.getStyleClass().add("circulo-icon-categoria");

        ImageView icon = new ImageView();
        icon.setFitWidth(57);
        icon.setFitHeight(57);
        icon.setPreserveRatio(true);
        icon.setSmooth(true);

        try {
            var stream = getClass().getResourceAsStream(imagePath);
            if (stream != null) {
                icon.setImage(new Image(stream));
            } else {
                System.err.println("Imagem nao encontrada: " + imagePath);
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar imagem: " + imagePath + " - " + e.getMessage());
        }

        circulo.getChildren().add(icon);

        Label lblNome = new Label(nome);
        lblNome.getStyleClass().add("label-categoria");

        VBox item = new VBox(10, circulo, lblNome);
        item.getStyleClass().add("item-categoria");
        item.setAlignment(Pos.CENTER);

        item.setOnMouseClicked(e -> {
            if (aoClicar != null) aoClicar.accept(nome);
        });

        return item;
    }
}