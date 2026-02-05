package org.example.ui.componets;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.example.model.Endereco;
import org.example.session.EnderecoManager;
import org.example.ui.profile.TelaAdicionarEndereco;

import java.util.List;

/**
 * Componente de diálogo modal para seleção de endereço de entrega ou retirada
 * Permite visualizar a lista de endereços cadastrados e inserir novos locais sem sair do fluxo atual
 * Implementa lógica de movimentação de janela personalizada restrita à área do aplicativo pai
 */
public class DialogoSelecaoEndereco extends Dialog<Endereco> {

    private final VBox listaContainer;
    private final ToggleGroup toggleGroup;

    // Variáveis para controlar o arrasto
    private double xOffset = 0;
    private double yOffset = 0;

    /**
     * Inicializa a janela de seleção com estilo sem bordas e configura a lógica de arraste
     * Define os botões de ação e carrega a folha de estilos específica
     *
     * @param donoDoApp Estágio principal da aplicação usado para cálculo de limites de movimento
     */
    public DialogoSelecaoEndereco(Stage donoDoApp) {
        // Configura janela sem bordas do sistema operacional
        initStyle(StageStyle.UNDECORATED);

        // Define o dono para calcularmos os limites de tela depois
        if (donoDoApp != null) initOwner(donoDoApp);

        setTitle("Selecionar Localização");
        setHeaderText(null);
        setGraphic(null);

        // Carrega CSS
        try {
            getDialogPane().getStylesheets().add(getClass().getResource("/styles/styles-enderecos.css").toExternalForm());
        } catch (Exception ignored) {}

        // --- BOTÕES DE AÇÃO ---
        ButtonType btnConfirmarType = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelarType = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(btnConfirmarType, btnCancelarType);

        // Estiliza os botões nativos
        Button btnConfirmar = (Button) getDialogPane().lookupButton(btnConfirmarType);
        btnConfirmar.getStyleClass().add("btn-dialogo-confirmar");

        Button btnCancelar = (Button) getDialogPane().lookupButton(btnCancelarType);
        btnCancelar.getStyleClass().add("btn-dialogo-cancelar");

        // --- CONTEÚDO ---
        Label titulo = new Label("Onde você está?");
        titulo.getStyleClass().add("titulo-dialogo");

        Label subtitulo = new Label("Escolha o endereço para o anúncio");
        subtitulo.getStyleClass().add("subtitulo-dialogo");

        VBox header = new VBox(5, titulo, subtitulo);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(0, 0, 15, 0));

        listaContainer = new VBox(12);
        listaContainer.setAlignment(Pos.TOP_CENTER);
        listaContainer.setStyle("-fx-background-color: transparent;");

        ScrollPane scroll = new ScrollPane(listaContainer);
        scroll.setFitToWidth(true);
        scroll.setPrefHeight(320);
        scroll.setPrefWidth(500);
        scroll.getStyleClass().add("scroll-pane-clean");

        Button btnAdicionar = new Button("+ Adicionar novo endereço");
        btnAdicionar.getStyleClass().add("btn-verde-cheio"); // Estilo verde sólido
        btnAdicionar.setMaxWidth(Double.MAX_VALUE);
        btnAdicionar.setOnAction(e -> abrirTelaCriacaoEndereco());

        VBox root = new VBox(0, header, scroll, new Separator(), btnAdicionar);
        root.setSpacing(15);
        root.setPadding(new Insets(25));
        // NOTA: Removemos o style de background daqui pois o CSS dialog-pane já cuida disso

        getDialogPane().setContent(root);

        // --- LÓGICA DE ARRASTAR COM LIMITES ---
        getDialogPane().setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        getDialogPane().setOnMouseDragged(event -> {
            Stage stageDialogo = (Stage) getDialogPane().getScene().getWindow();

            // Calcula a posição alvo baseada no movimento do mouse
            double novoX = event.getScreenX() - xOffset;
            double novoY = event.getScreenY() - yOffset;

            // Se tivermos referência da janela principal aplicamos os limites
            if (donoDoApp != null) {
                // Limites da janela principal
                double minX = donoDoApp.getX();
                double minY = donoDoApp.getY();
                double maxX = donoDoApp.getX() + donoDoApp.getWidth() - stageDialogo.getWidth();
                double maxY = donoDoApp.getY() + donoDoApp.getHeight() - stageDialogo.getHeight();

                // Restringe as coordenadas para manter a janela dentro dos limites do pai
                novoX = Math.max(minX, Math.min(novoX, maxX));
                novoY = Math.max(minY, Math.min(novoY, maxY));
            }

            stageDialogo.setX(novoX);
            stageDialogo.setY(novoY);
        });

        toggleGroup = new ToggleGroup();
        carregarEnderecos();

        setResultConverter(btn -> {
            if (btn == btnConfirmarType) {
                return (Endereco) toggleGroup.getSelectedToggle().getUserData();
            }
            return null;
        });
    }

    /**
     * Busca a lista de endereços no gerenciador e atualiza o container visual
     * Exibe mensagem de carregamento ou aviso de lista vazia conforme o estado
     */
    private void carregarEnderecos() {
        listaContainer.getChildren().clear();
        Label carregando = new Label("Carregando...");
        listaContainer.getChildren().add(carregando);

        EnderecoManager.getInstance().carregarEnderecos(() -> {
            listaContainer.getChildren().clear();
            List<Endereco> enderecos = EnderecoManager.getInstance().getEnderecos();

            if (enderecos.isEmpty()) {
                Label vazio = new Label("Nenhum endereço cadastrado");
                vazio.getStyleClass().add("label-vazio");
                listaContainer.getChildren().add(vazio);
            } else {
                for (Endereco end : enderecos) {
                    listaContainer.getChildren().add(criarCardMiniatura(end));
                }
                if (toggleGroup.getToggles().size() > 0) {
                    toggleGroup.getToggles().get(0).setSelected(true);
                }
            }
        });
    }

    /**
     * Gera o componente visual representando um único endereço na lista
     * Configura o comportamento de seleção e a estilização dinâmica ao clicar
     *
     * @param endereco Objeto de dados contendo as informações do local
     * @return Container vertical formatado como cartão selecionável
     */
    private VBox criarCardMiniatura(Endereco endereco) {
        VBox card = new VBox(5);
        card.getStyleClass().add("card-selecao");
        card.setPadding(new Insets(15));
        card.setCursor(javafx.scene.Cursor.HAND);

        RadioButton rb = new RadioButton();
        rb.setUserData(endereco);
        rb.setToggleGroup(toggleGroup);
        rb.getStyleClass().add("radio-verde");

        Label lblRua = new Label(endereco.getRua() + ", " + endereco.getNumero());
        lblRua.getStyleClass().add("texto-rua-card");

        Label lblCep = new Label(String.format("%s - %s/%s",
                endereco.getCep(), endereco.getCidade(), endereco.getEstado()));
        lblCep.getStyleClass().add("texto-cep-card");

        HBox topo = new HBox(10, rb, lblRua);
        topo.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(topo, lblCep);

        rb.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
            if (isSelected) {
                card.setStyle("-fx-background-color: #e8f5e9; -fx-border-color: #59AA59; -fx-border-radius: 8; -fx-background-radius: 8;");
            } else {
                card.setStyle("");
            }
        });

        card.setOnMouseClicked(e -> rb.setSelected(true));

        return card;
    }

    /**
     * Abre uma janela modal auxiliar para cadastro de novo endereço
     * Atualiza a lista automaticamente após o fechamento da janela
     */
    private void abrirTelaCriacaoEndereco() {
        Stage stageNovo = new Stage();
        stageNovo.initModality(Modality.APPLICATION_MODAL);
        new TelaAdicionarEndereco(null, this::carregarEnderecos)
                .setModoDialogo(true)
                .start(stageNovo);
    }
}