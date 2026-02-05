package org.example.ui.profile;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.ui.componets.CardExpansivel;
import org.example.ui.componets.FormularioTrocarSenha;
import org.example.ui.componets.FormularioPrivacidade;

/**
 * Responsável pela tela de configurações de segurança e privacidade da conta
 * Utiliza componentes expansíveis para organizar formulários de troca de senha e ações críticas como exclusão de conta
 */
public class TelaConfiguracoes {

    /**
     * Inicializa a interface gráfica organizando os painéis de configuração em uma lista vertical
     * Configura o scroll e a navegação padrão da janela
     *
     * @param stage O palco principal onde a cena será exibida
     */
    public void start(Stage stage) {
        VBox root = new VBox();
        root.getStyleClass().add("fundo-seguranca");
        root.setAlignment(Pos.TOP_CENTER);

        // Cabeçalho
        HBox header = criarCabecalho(stage);

        // Container de Opções
        VBox containerOpcoes = new VBox(20); // Espaçamento entre os cards
        containerOpcoes.setMaxWidth(800);
        containerOpcoes.setPadding(new Insets(20, 0, 0, 0));

        // Painel expansível para alteração de credenciais
        CardExpansivel cardSenha = new CardExpansivel(
                "Trocar senha",
                new FormularioTrocarSenha()
        );

        // Painel expansível para gerenciamento de dados e exclusão
        CardExpansivel cardPerigo = new CardExpansivel(
                "Configurações da Conta",
                new FormularioPrivacidade() // Instancia o formulário com ações críticas
        );

        // Adiciona os dois cards no container
        containerOpcoes.getChildren().addAll(cardSenha, cardPerigo);

        // Montagem final
        VBox containerPrincipal = new VBox(30, header, containerOpcoes);
        containerPrincipal.setPadding(new Insets(40, 60, 40, 60));
        containerPrincipal.setAlignment(Pos.TOP_CENTER);
        root.getChildren().add(containerPrincipal);

        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll-pane-padrao");

        Scene scene = new LayoutPadrao().criarCena(stage, scroll);
        carregarEstilos(scene);
        Navegacao.configurarJanela(stage, scene, "Configurações", true);
    }

    /**
     * Monta a barra superior contendo o botão de navegação para retornar ao perfil e o título da seção
     *
     * @param stage Referência ao palco para configurar a ação de voltar
     * @return O container horizontal com os elementos do cabeçalho
     */
    private HBox criarCabecalho(Stage stage) {
        Button btnVoltar = new Button("⬅");
        btnVoltar.getStyleClass().add("btn-voltar-verde");
        btnVoltar.setOnAction(e -> new TelaPerfil().start(stage));

        Label lblTitulo = new Label("Configurações");
        lblTitulo.getStyleClass().add("titulo-seguranca");

        HBox header = new HBox(20, btnVoltar, lblTitulo);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    /**
     * Importa as folhas de estilo CSS necessárias para a renderização correta dos componentes visuais desta tela
     *
     * @param scene A cena onde os estilos serão aplicados
     */
    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-seguranca.css").toExternalForm());
            // Mantendo styles-vender caso use algum estilo de lá igual à tela original
            scene.getStylesheets().add(getClass().getResource("/styles/styles-vender.css").toExternalForm());
        } catch (Exception e) {}
    }
}