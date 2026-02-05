package org.example.ui.chat;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.client.BloqueioApi; // IMPORTANTE
import org.example.model.ChatResumoDTO;
import org.example.session.Sessao; // IMPORTANTE
import org.example.util.AvatarUtils;

/**
 * Renderiza os itens da lista de conversas na lateral do chat.
 */
public class ChatSidebarRenderer {

    /**
     * Ações que a tela principal do chat executa a partir do item.
     */
    public interface ChatActionHandler {
        /**
         * Abre uma conversa.
         *
         * @param dto resumo do chat
         */
        void onAbrir(ChatResumoDTO dto);

        /**
         * Bloqueia o outro usuário do chat.
         *
         * @param dto resumo do chat
         */
        void onBloquear(ChatResumoDTO dto);

        /**
         * Desbloqueia o outro usuário do chat.
         *
         * @param dto resumo do chat
         */
        void onDesbloquear(ChatResumoDTO dto);

        /**
         * Envia denúncia relacionada ao chat.
         *
         * @param dto resumo do chat
         */
        void onDenunciar(ChatResumoDTO dto);

        /**
         * Exclui ou oculta a conversa.
         *
         * @param dto resumo do chat
         */
        void onExcluir(ChatResumoDTO dto);
    }

    /**
     * Cria o item visual de um chat na lista lateral.
     *
     * @param dto dados do chat
     * @param handler callbacks de ações
     * @return item pronto para a sidebar
     */
    public static HBox criarItemLista(ChatResumoDTO dto, ChatActionHandler handler) {
        HBox item = new HBox(12);
        item.getStyleClass().add("sidebar-item");
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(12, 15, 12, 15));
        item.setUserData(dto);

        ImageView imgAvatar = AvatarUtils.criarAvatar(dto.getFotoOutroUsuario(), 45);

        Label lblNome = new Label(dto.getNomeOutroUsuario());
        lblNome.getStyleClass().add("sidebar-nome");

        Label lblProduto = new Label(dto.getNomeProduto());
        lblProduto.getStyleClass().add("sidebar-produto");

        String textoMsg = dto.getUltimaMensagem() != null ? dto.getUltimaMensagem() : "";
        if (textoMsg.startsWith(":::PROPOSTA")) textoMsg = "💰 Proposta Recebida";
        if (textoMsg.length() > 25) textoMsg = textoMsg.substring(0, 25) + "...";

        Label lblMsg = new Label(textoMsg);
        lblMsg.getStyleClass().add("sidebar-msg");

        VBox info = new VBox(2, lblNome, lblProduto, lblMsg);
        HBox.setHgrow(info, Priority.ALWAYS);

        if (dto.getMensagensNaoLidas() > 0) {
            Label badge = new Label(String.valueOf(dto.getMensagensNaoLidas()));
            badge.getStyleClass().add("badge-contador");
            item.getChildren().addAll(imgAvatar, info, badge);
            lblMsg.setStyle("-fx-font-weight: bold; -fx-text-fill: white;");
        } else {
            item.getChildren().addAll(imgAvatar, info);
        }

        // Clique normal abre a conversa e já limpa o badge na lista
        item.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY) {
                handler.onAbrir(dto);
                removerBadgeVisualmente(item);
            }
        });

        // Clique direito monta o menu de acordo com o status de bloqueio
        item.setOnContextMenuRequested(e -> {
            BloqueioApi apiLocal = new BloqueioApi();

            apiLocal.verificarBloqueio(Sessao.getUsuario().getId(), dto.getOutroUsuarioId())
                    .thenAccept(isBloqueado -> Platform.runLater(() -> {

                        ContextMenu contextMenu = new ContextMenu();

                        MenuItem mnDenunciar = new MenuItem("🚨 Denunciar");
                        mnDenunciar.setOnAction(evt -> handler.onDenunciar(dto));

                        MenuItem mnExcluir = new MenuItem("🗑 Deletar Conversa");
                        mnExcluir.setOnAction(evt -> handler.onExcluir(dto));

                        MenuItem mnBloqueio;
                        if (isBloqueado) {
                            mnBloqueio = new MenuItem("🔓 Desbloquear Usuário");
                            mnBloqueio.setOnAction(evt -> handler.onDesbloquear(dto));
                        } else {
                            mnBloqueio = new MenuItem("🚫 Bloquear Usuário");
                            mnBloqueio.setOnAction(evt -> handler.onBloquear(dto));
                        }

                        contextMenu.getItems().addAll(mnDenunciar, mnExcluir, new SeparatorMenuItem(), mnBloqueio);

                        contextMenu.show(item, e.getScreenX(), e.getScreenY());
                    }));
        });

        return item;
    }

    /**
     * Remove o badge e volta o estilo do texto para o normal.
     *
     * @param itemSidebar item onde o badge será removido
     */
    public static void removerBadgeVisualmente(HBox itemSidebar) {
        itemSidebar.getChildren().removeIf(node ->
                node instanceof Label && node.getStyleClass().contains("badge-contador")
        );
        VBox infoBox = (VBox) itemSidebar.getChildren().stream()
                .filter(n -> n instanceof VBox).findFirst().orElse(null);
        if (infoBox != null && infoBox.getChildren().size() >= 3) {
            ((Label) infoBox.getChildren().get(2)).setStyle("");
        }
    }
}
