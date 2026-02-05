package org.example.session;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import javafx.application.Platform;
import org.example.client.StompClient;
import org.example.model.ChatMessage;
import org.example.model.UsuarioDTO;
import org.example.model.ChatResumoDTO;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.function.Consumer;
import com.fasterxml.jackson.core.type.TypeReference;

/**
 * Gerencia conexão, envio e recebimento de mensagens do chat.
 */
public class ChatManager {

    private static final String BASE_URL = "http://localhost:8096/api";
    private static final StompClient stompClient = new StompClient();

    // Mapper configurado para lidar com datas do chat
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

    // Listener usado pela tela para receber novas mensagens
    private static Consumer<ChatMessage> onNovaMensagem;

    // Evita múltiplas conexões ao mesmo tempo
    private static boolean isConectado = false;

    /**
     * Inicia a conexão com o WebSocket do chat.
     */
    public static void conectar() {
        if (isConectado) return;

        UsuarioDTO user = Sessao.getUsuario();
        if (user == null) return;

        System.out.println("🔄 ChatManager: Iniciando conexão...");

        // Recebe mensagens cruas vindas do WebSocket
        stompClient.connect(user.getId(), rawBody -> {
            System.out.println("📩 JSON RECEBIDO: " + rawBody);

            try {
                // Converte o JSON em ChatMessage
                ChatMessage msg = mapper.readValue(rawBody, ChatMessage.class);

                if (onNovaMensagem != null) {
                    Platform.runLater(() -> onNovaMensagem.accept(msg));
                }
            } catch (Exception e) {
                System.err.println("❌ ERRO AO CONVERTER JSON: " + e.getMessage());
                e.printStackTrace();
            }
        });

        // Aguarda a conexão antes de se inscrever no tópico
        new Thread(() -> {
            try {
                Thread.sleep(1500);
                if (stompClient.isConnected()) {
                    String meuTopico = "/topic/user/" + user.getId();
                    stompClient.subscribe(meuTopico);
                    isConectado = true;
                    System.out.println("✅ Inscrito no tópico: " + meuTopico);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    /**
     * Reseta o estado do chat localmente.
     */
    public static void desconectar() {
        isConectado = false;
        onNovaMensagem = null;
    }

    /**
     * Registra quem vai receber novas mensagens.
     */
    public static void registrarListener(Consumer<ChatMessage> listener) {
        onNovaMensagem = listener;
    }

    /**
     * Envia uma mensagem para o backend via WebSocket.
     */
    public static void enviarMensagem(ChatMessage msg, Long productId) {
        try {
            msg.setProductId(productId);

            String json = mapper.writeValueAsString(msg);
            stompClient.send("/app/chat", json);

            System.out.println("📤 Enviando: " + json);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Carrega o histórico de mensagens entre dois usuários.
     */
    public static void carregarHistorico(Long productId, Long outroUserId, Consumer<List<ChatMessage>> callback) {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null) return;

        HttpClient client = HttpClient.newHttpClient();
        String url = String.format("%s/chat/historico/%d/%d/%d", BASE_URL, productId, user.getId(), outroUserId);
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            List<ChatMessage> lista = mapper.readValue(response.body(), new TypeReference<>() {});
                            Platform.runLater(() -> callback.accept(lista));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    /**
     * Busca a lista de chats do usuário logado.
     */
    public static void buscarMeusChats(Consumer<List<ChatResumoDTO>> callback) {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null) return;

        HttpClient client = HttpClient.newHttpClient();
        String url = BASE_URL + "/chat/meus-chats/" + user.getId();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            List<ChatResumoDTO> lista = mapper.readValue(response.body(), new TypeReference<>() {});
                            Platform.runLater(() -> callback.accept(lista));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
    }

    /**
     * Marca as mensagens de um chat como lidas.
     */
    public static void marcarComoLida(String chatId) {
        if (Sessao.getUsuario() == null) return;
        Long usuarioId = Sessao.getUsuario().getId();

        // Executa em background para não travar a interface
        new Thread(() -> {
            try {
                String url = "http://localhost:8096/api/chat/" + chatId + "/ler/" + usuarioId;

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(url))
                        .PUT(HttpRequest.BodyPublishers.noBody())
                        .build();

                client.send(request, HttpResponse.BodyHandlers.discarding());
            } catch (Exception e) {
                System.err.println("Erro ao marcar como lida: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Remove a conversa do histórico do usuário.
     */
    public static void deletarConversa(String chatId, Consumer<Boolean> callback) {
        if (Sessao.getUsuario() == null) return;
        Long usuarioId = Sessao.getUsuario().getId();

        String url = String.format("%s/chat/%s/usuario/%d", BASE_URL, chatId, usuarioId);

        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .DELETE()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(response -> {
                    boolean sucesso = response.statusCode() == 200;
                    if (callback != null) {
                        Platform.runLater(() -> callback.accept(sucesso));
                    }
                })
                .exceptionally(e -> {
                    e.printStackTrace();
                    if (callback != null) {
                        Platform.runLater(() -> callback.accept(false));
                    }
                    return null;
                });
    }
}
