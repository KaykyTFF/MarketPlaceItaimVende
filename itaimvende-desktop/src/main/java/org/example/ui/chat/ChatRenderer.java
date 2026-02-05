package org.example.ui.chat;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.client.PropostaApi; // <--- Importante
import org.example.model.ChatMessage;
import org.example.session.Sessao;

import java.time.format.DateTimeFormatter;

/**
 * Monta os balões do chat, incluindo mensagens comuns e propostas.
 */
public class ChatRenderer {

    /**
     * Callback usado quando o usuário responde uma proposta.
     */
    public interface PropostaActionHandler {
        /**
         * Trata a ação de aceitar ou recusar uma proposta.
         *
         * @param id id da proposta
         * @param aceitar true para aceitar
         * @param containerBotoes container onde ficam os botões
         * @param valor valor da proposta
         */
        void onResponder(Long id, boolean aceitar, HBox containerBotoes, Double valor);
    }

    /**
     * Cria o balão da mensagem de acordo com o conteúdo.
     *
     * @param msg mensagem do chat
     * @param propostaHandler handler das ações de proposta
     * @param propostaApi api usada para buscar status da proposta
     * @return linha com o balão renderizado
     */
    public static HBox criarBalaoMensagem(ChatMessage msg, PropostaActionHandler propostaHandler, PropostaApi propostaApi) {
        String conteudo = msg.getContent();
        boolean souEu = msg.getSenderId().equals(Sessao.getUsuario().getId());

        if (conteudo != null && conteudo.startsWith(":::PROPOSTA_ID:")) {
            return criarCardPropostaInteligente(conteudo, souEu, msg, propostaHandler, propostaApi);
        } else {
            return criarBalaoTexto(conteudo, souEu, msg);
        }
    }

    /**
     * Cria um balão de texto padrão.
     *
     * @param texto conteúdo da mensagem
     * @param souEu indica se a mensagem é do usuário logado
     * @param msg mensagem original
     * @return linha com balão
     */
    private static HBox criarBalaoTexto(String texto, boolean souEu, ChatMessage msg) {
        Label lblTexto = new Label(texto);
        lblTexto.setWrapText(true);
        lblTexto.setMaxWidth(350);
        lblTexto.getStyleClass().add("msg-texto");

        VBox balao = new VBox(2, lblTexto);
        balao.getStyleClass().add(souEu ? "balao-eu" : "balao-outro");
        adicionarHora(balao, msg);

        if (souEu) balao.setAlignment(Pos.BOTTOM_RIGHT);
        HBox linha = new HBox(balao);
        linha.setAlignment(souEu ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return linha;
    }

    /**
     * Cria um card de proposta e busca o status para montar a ação.
     *
     * @param token conteúdo com os dados da proposta
     * @param souEu indica se a proposta foi enviada pelo usuário logado
     * @param msg mensagem original
     * @param handler handler de aceitar ou recusar
     * @param propostaApi api para consultar status
     * @return linha com o card de proposta
     */
    private static HBox criarCardPropostaInteligente(String token, boolean souEu, ChatMessage msg, PropostaActionHandler handler, PropostaApi propostaApi) {
        String dados = token.replace(":::", "");
        long idPropostaTemp = 0;
        String valorTexto = "0.0";
        try {
            for (String parte : dados.split("\\|")) {
                if (parte.startsWith("PROPOSTA_ID:")) idPropostaTemp = Long.parseLong(parte.split(":")[1]);
                if (parte.startsWith("VALOR:")) valorTexto = parte.split(":")[1];
            }
        } catch (Exception e) {
            return criarBalaoTexto("[Erro na proposta]", souEu, msg);
        }

        final long idProposta = idPropostaTemp;
        Double valor = Double.parseDouble(valorTexto);

        VBox card = new VBox(5);
        card.getStyleClass().add("card-chat-proposta");
        card.setStyle("-fx-background-color: white; -fx-padding: 10; -fx-background-radius: 8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 3, 0, 0, 1);");

        Label lblTitulo = new Label(souEu ? "Você fez uma oferta" : "Oferta Recebida");
        lblTitulo.setStyle("-fx-font-size: 10px; -fx-text-fill: #777;");

        Label lblValor = new Label("R$ " + String.format("%.2f", valor));
        lblValor.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");

        StackPane areaAcao = new StackPane();
        ProgressIndicator loading = new ProgressIndicator();
        loading.setMaxSize(15, 15);
        areaAcao.getChildren().add(loading);

        card.getChildren().addAll(lblTitulo, lblValor, new Separator(), areaAcao);

        // Mostra o card rápido e troca o conteúdo assim que o status chegar
        propostaApi.buscarStatusProposta(idProposta).thenAccept(status -> {
            Platform.runLater(() -> {
                areaAcao.getChildren().clear();

                if ("PENDENTE".equalsIgnoreCase(status)) {
                    if (!souEu) {
                        HBox botoes = new HBox(10);
                        botoes.setAlignment(Pos.CENTER);

                        Button btnAceitar = new Button("Aceitar");
                        btnAceitar.getStyleClass().add("btn-chat-aceitar");
                        btnAceitar.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-cursor: hand;");
                        btnAceitar.setOnAction(e -> handler.onResponder(idProposta, true, botoes, valor));

                        Button btnRecusar = new Button("Recusar");
                        btnRecusar.getStyleClass().add("btn-chat-recusar");
                        btnRecusar.setStyle("-fx-background-color: white; -fx-text-fill: #e74c3c; -fx-border-color: #e74c3c; -fx-cursor: hand;");
                        btnRecusar.setOnAction(e -> handler.onResponder(idProposta, false, botoes, valor));

                        botoes.getChildren().addAll(btnAceitar, btnRecusar);
                        areaAcao.getChildren().add(botoes);
                    } else {
                        Label lblEspera = new Label("Aguardando resposta...");
                        lblEspera.setStyle("-fx-font-size: 11px; -fx-text-fill: #999; -fx-font-style: italic;");
                        areaAcao.getChildren().add(lblEspera);
                    }
                } else if ("ACEITA".equalsIgnoreCase(status)) {
                    Label lbl = new Label("✅ Oferta Aceita!");
                    lbl.setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    areaAcao.getChildren().add(lbl);
                } else {
                    Label lbl = new Label("❌ Oferta Recusada");
                    lbl.setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    areaAcao.getChildren().add(lbl);
                }
            });
        });

        adicionarHora(card, msg);

        HBox linha = new HBox(card);
        linha.setAlignment(souEu ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        return linha;
    }

    /**
     * Adiciona a hora no final do balão.
     *
     * @param balao container do balão
     * @param msg mensagem original
     */
    private static void adicionarHora(VBox balao, ChatMessage msg) {
        String hora = "";
        if (msg.getTimestamp() != null) {
            hora = msg.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm"));
        }
        Label lblHora = new Label(hora);
        lblHora.setStyle("-fx-font-size: 10px; -fx-text-fill: #777;");
        balao.getChildren().add(lblHora);
    }
}
