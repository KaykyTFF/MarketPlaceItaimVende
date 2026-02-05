package org.example.util;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import org.example.model.Anuncio;

/**
 * Helper de interface responsável por construir a visualização detalhada das especificações do produto
 * Processa a string de detalhes formatada e organiza os atributos e etiquetas em containers visuais flexíveis
 */
public class ProdutoDetalhesRenderer {

    /**
     * Constrói o painel completo de especificações técnicas e tags do anúncio
     * Realiza o parse da string de detalhes, separando atributos chave-valor de etiquetas visuais e organizando-os em grades responsivas
     *
     * @param anuncio O objeto contendo os dados brutos e a string formatada de detalhes
     * @return O container vertical contendo os grids de atributos e tags prontos para exibição
     */
    public static VBox montarAreaDetalhes(Anuncio anuncio) {
        VBox containerGeral = new VBox(15);

        // 1. Grid para Atributos
        FlowPane gridAtributos = new FlowPane();
        gridAtributos.setHgap(40);
        gridAtributos.setVgap(15);
        gridAtributos.setPrefWrapLength(450);

        // 2. Grid para Tags
        FlowPane gridTags = new FlowPane();
        gridTags.setHgap(8);
        gridTags.setVgap(8);

        // Adiciona fixos
        if (anuncio.getCategoria() != null) {
            gridAtributos.getChildren().add(criarItemGrade("Categoria", anuncio.getCategoria()));
        }

        // Processa String "Marca:X|Tags:Y"
        if (anuncio.getDetalhes() != null && !anuncio.getDetalhes().isEmpty()) {
            String[] pares = anuncio.getDetalhes().split("\\|");
            for (String par : pares) {
                String[] kv = par.split(":", 2);
                if (kv.length < 2) continue;

                String chave = kv[0].trim();
                String valor = kv[1].trim();

                if (chave.equalsIgnoreCase("Etiquetas")) {
                    for (String t : valor.split(",")) {
                        Label tag = new Label(t.trim());
                        tag.getStyleClass().add("tag-chip");
                        gridTags.getChildren().add(tag);
                    }
                } else {
                    gridAtributos.getChildren().add(criarItemGrade(chave, valor));
                }
            }
        }

        if (!gridAtributos.getChildren().isEmpty()) containerGeral.getChildren().add(gridAtributos);

        if (!gridTags.getChildren().isEmpty()) {
            Label lblTags = new Label("Tags");
            lblTags.getStyleClass().add("subtitulo-info");
            lblTags.setPadding(new Insets(10, 0, 0, 0));
            containerGeral.getChildren().addAll(lblTags, gridTags);
        }

        return containerGeral;
    }

    /**
     * Gera um componente visual individual para um par chave-valor de atributo
     * Aplica estilização específica para diferenciar o rótulo do conteúdo
     *
     * @param chave O nome do atributo
     * @param valor O conteúdo do atributo
     * @return O componente VBox estilizado representando o item da grade
     */
    private static VBox criarItemGrade(String chave, String valor) {
        VBox item = new VBox(2);
        Label lblChave = new Label(chave);
        lblChave.getStyleClass().add("grade-chave");
        Label lblValor = new Label(valor);
        lblValor.getStyleClass().add("grade-valor");
        lblValor.setWrapText(true);
        lblValor.setMaxWidth(150);
        item.getChildren().addAll(lblChave, lblValor);
        return item;
    }
}