package org.example.client;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;

/**
 * Cliente simples de WebSocket usando frames STOMP.
 */
public class StompClient {

    private WebSocket webSocket;
    private Consumer<String> onMessageReceived;

    // Volatile pra evitar estado antigo entre threads
    private volatile boolean connected = false;

    private static final String WS_URL = "ws://localhost:8096/ws";

    /**
     * Abre a conexão com o WebSocket e registra o callback de mensagem.
     *
     * @param userId id do usuário
     * @param onMessage callback chamado quando chega mensagem
     */
    public void connect(Long userId, Consumer<String> onMessage) {
        this.onMessageReceived = onMessage;

        HttpClient client = HttpClient.newHttpClient();
        client.newWebSocketBuilder()
                .header("Origin", "http://localhost:8096")
                .buildAsync(URI.create(WS_URL), new WebSocketListener())
                .thenAccept(ws -> {
                    this.webSocket = ws;
                    // Marca como conectado assim que o socket abre
                    this.connected = true;
                    sendConnectFrame();
                })
                .exceptionally(ex -> {
                    System.err.println("❌ Erro ao conectar WS: " + ex.getMessage());
                    return null;
                });
    }

    /**
     * Indica se o socket está marcado como conectado.
     *
     * @return true se estiver conectado
     */
    public boolean isConnected() {
        return this.connected;
    }

    /**
     * Envia o frame CONNECT do STOMP.
     */
    private void sendConnectFrame() {
        String connect = "CONNECT\naccept-version:1.1,1.0\nheart-beat:10000,10000\n\n\0";
        webSocket.sendText(connect, true);
    }

    /**
     * Assina um destino para receber mensagens.
     *
     * @param destination destino STOMP
     */
    public void subscribe(String destination) {
        if (webSocket == null) return;
        // Id fixo, por enquanto só uma inscrição
        String sub = "SUBSCRIBE\nid:sub-0\ndestination:" + destination + "\n\n\0";
        webSocket.sendText(sub, true);
    }

    /**
     * Envia uma mensagem para um destino.
     *
     * @param destination destino STOMP
     * @param jsonBody corpo em json
     */
    public void send(String destination, String jsonBody) {
        if (webSocket == null) return;
        String send = "SEND\ndestination:" + destination + "\ncontent-type:application/json\n\n" + jsonBody + "\0";
        webSocket.sendText(send, true);
    }

    /**
     * Listener do WebSocket para tratar eventos e mensagens.
     */
    private class WebSocketListener implements WebSocket.Listener {
        @Override
        public void onOpen(WebSocket webSocket) {
            System.out.println("🔗 WebSocket Aberto!");
            WebSocket.Listener.super.onOpen(webSocket);
        }

        @Override
        public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
            String message = data.toString();

            // Trata o frame MESSAGE e entrega só o corpo
            if (message.startsWith("MESSAGE")) {
                int bodyStart = message.indexOf("\n\n");
                if (bodyStart != -1) {
                    String body = message.substring(bodyStart + 2).replace("\0", "");
                    if (onMessageReceived != null) {
                        onMessageReceived.accept(body);
                    }
                }
            } else if (message.startsWith("CONNECTED")) {
                System.out.println("✅ Conectado ao STOMP!");
                connected = true;
            }

            return WebSocket.Listener.super.onText(webSocket, data, last);
        }

        @Override
        public CompletionStage<?> onClose(WebSocket webSocket, int statusCode, String reason) {
            System.out.println("❌ WebSocket Fechado: " + reason);
            connected = false;
            return WebSocket.Listener.super.onClose(webSocket, statusCode, reason);
        }

        @Override
        public void onError(WebSocket webSocket, Throwable error) {
            System.err.println("❌ Erro WebSocket: " + error.getMessage());
            connected = false;
        }
    }
}
