package org.example.ui.profile;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import org.example.app.LayoutPadrao;
import org.example.app.Navegacao;
import org.example.model.Notificacao;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador da tela de notificações do usuário
 * Gerencia a visualização de alertas avisos de sistema e mensagens de interação em uma lista vertical
 */
public class TelaNotificacoes {

    private VBox listaContainer;
    // Removemos MenuLateral e BorderPane pois o LayoutPadrao resolve isso

    /**
     * Inicializa a interface gráfica das notificações e configura a cena principal
     * Integra o conteúdo central ao layout padrão que já fornece o menu lateral e o cabeçalho
     *
     * @param stage O palco principal onde a cena será renderizada
     */
    public void start(Stage stage) {
        // 1. Criamos apenas o CONTEÚDO central da tela
        VBox conteudoCentral = criarLayoutConteudo(stage);

        // 2. Colocamos no ScrollPane
        ScrollPane scroll = new ScrollPane(conteudoCentral);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("scroll-pane-clean"); // Usa o estilo do CSS novo

        scroll.getStyleClass().add("fundo-notificacoes-scroll");

        // 3. O LayoutPadrao automaticamente adiciona o Cabeçalho e o Menu Lateral
        Scene scene = new LayoutPadrao().criarCena(stage, scroll);

        carregarEstilos(scene);

        Navegacao.configurarJanela(stage, scene, "Notificações", true);

        // Simulação de carregamento
        carregarNotificacoesSimuladas();
    }

    /**
     * Constrói a estrutura central da página contendo o título e o container da lista de avisos
     * Define o espaçamento e o alinhamento dos elementos visuais
     *
     * @param stage Referência ao palco para configurações de layout
     * @return O container vertical com o conteúdo estruturado
     */
    private VBox criarLayoutConteudo(Stage stage) {
        VBox container = new VBox(20);
        container.getStyleClass().add("fundo-notificacoes"); // Fundo cinza definido no CSS
        container.setPadding(new Insets(30, 0, 50, 0));
        container.setAlignment(Pos.TOP_CENTER);
        // Removemos maxWidth fixo aqui para deixar o LayoutPadrao gerenciar
        // ou mantemos se quiser limitar a largura dos cards
        container.setMaxWidth(800);

        // Título da Seção
        Label titulo = new Label("Suas Notificações");
        titulo.getStyleClass().add("titulo-pagina");

        HBox boxTitulo = new HBox(titulo);
        boxTitulo.setAlignment(Pos.CENTER_LEFT);
        boxTitulo.setPadding(new Insets(0, 20, 10, 20));

        // Container da Lista
        listaContainer = new VBox(15);
        listaContainer.setPadding(new Insets(0, 20, 0, 20));
        listaContainer.setAlignment(Pos.TOP_CENTER);

        container.getChildren().addAll(boxTitulo, listaContainer);
        return container;
    }

    /**
     * Gera dados fictícios para popular a lista enquanto a integração com o backend não está concluída
     * Cria diferentes tipos de notificação para testar a renderização visual
     */
    private void carregarNotificacoesSimuladas() {
        List<Notificacao> notificacoes = new ArrayList<>();

        notificacoes.add(new Notificacao(1L, "Preço alterado!", "O iPhone 12 que você favoritou baixou de R$ 3.500 para R$ 3.200.", "ALERTA_PRECO"));
        notificacoes.add(new Notificacao(1L, "Anúncio Editado", "O vendedor alterou a descrição do Sofá 3 lugares. Verifique as novas medidas.", "EDICAO"));

        Notificacao lida = new Notificacao(1L, "Bem-vindo!", "Complete seu perfil para vender mais rápido.", "SISTEMA");
        lida.setLida(true);
        notificacoes.add(lida);

        atualizarLista(notificacoes);
    }

    /**
     * Limpa o container visual e renderiza novamente os itens com base na lista fornecida
     * Exibe uma mensagem informativa caso a lista de notificações esteja vazia
     *
     * @param lista Coleção de objetos de notificação a serem exibidos
     */
    private void atualizarLista(List<Notificacao> lista) {
        listaContainer.getChildren().clear();

        if (lista.isEmpty()) {
            Label vazio = new Label("Você não tem novas notificações.");
            vazio.getStyleClass().add("label-vazio");
            listaContainer.getChildren().add(vazio);
            return;
        }

        for (Notificacao notif : lista) {
            listaContainer.getChildren().add(criarCardNotificacao(notif));
        }
    }

    /**
     * Gera o componente visual de um único aviso
     * Aplica estilos diferentes para itens lidos e não lidos e adiciona botões de ação dependendo do tipo da mensagem
     *
     * @param notif O objeto contendo os dados da notificação
     * @return O container vertical formatado como um cartão
     */
    private VBox criarCardNotificacao(Notificacao notif) {
        VBox card = new VBox(10);
        card.getStyleClass().add("card-notificacao");
        if (notif.isLida()) {
            card.getStyleClass().add("card-lido");
        }

        // --- Cabeçalho do Card ---
        Circle indicador = new Circle(5);
        indicador.getStyleClass().add(notif.isLida() ? "indicador-lido" : "indicador-nao-lido");

        Label lblTitulo = new Label(notif.getTitulo());
        lblTitulo.getStyleClass().add("card-titulo");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblData = new Label("Hoje, 14:30");
        lblData.getStyleClass().add("card-data");

        HBox topo = new HBox(10, indicador, lblTitulo, spacer, lblData);
        topo.setAlignment(Pos.CENTER_LEFT);

        // --- Mensagem ---
        Label lblMsg = new Label(notif.getMensagem());
        lblMsg.setWrapText(true);
        lblMsg.getStyleClass().add("card-mensagem");

        // --- Botão de Ação ---
        HBox rodape = new HBox();
        rodape.setAlignment(Pos.CENTER_RIGHT);

        if (!"SISTEMA".equals(notif.getTipo())) {
            Button btnVer = new Button("Ver Detalhes");
            btnVer.getStyleClass().add("btn-ver-detalhes");
            btnVer.setOnAction(e -> System.out.println("Navegar para anúncio..."));
            rodape.getChildren().add(btnVer);
        }

        card.getChildren().addAll(topo, lblMsg);
        if (!rodape.getChildren().isEmpty()) {
            card.getChildren().add(rodape);
        }

        return card;
    }

    /**
     * Importa a folha de estilos específica para garantir a formatação correta dos componentes
     *
     * @param scene A cena onde o estilo será aplicado
     */
    private void carregarEstilos(Scene scene) {
        try {
            scene.getStylesheets().add(getClass().getResource("/styles/styles-notificacoes.css").toExternalForm());
        } catch (Exception e) {
            System.err.println("Erro ao carregar CSS: " + e.getMessage());
        }
    }
}