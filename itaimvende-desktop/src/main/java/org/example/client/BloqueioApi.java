package org.example.client;

import org.example.app.AppConfig;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.CompletableFuture;

/**
 * Cliente HTTP para endpoints de bloqueio.
 * Faz bloquear, desbloquear e checar se existe bloqueio entre dois usuários.
 */
public class BloqueioApi {

    private final HttpClient client;
    private final String baseUrl;

    /**
     * Inicializa o client e monta a URL base do módulo de bloqueios.
     */
    public BloqueioApi() {
        this.client = HttpClient.newHttpClient();
        this.baseUrl = AppConfig.URL_API + "/bloqueios";
    }

    /**
     * Faz o bloqueio de um usuário pelo outro.
     *
     * @param euId id de quem está bloqueando
     * @param outroId id de quem será bloqueado
     * @return true se o backend aceitar a operação
     */
    public boolean bloquear(Long euId, Long outroId) {
        String url = String.format("%s?bloqueadorId=%d&bloqueadoId=%d", baseUrl, euId, outroId);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200 || response.statusCode() == 201;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Remove o bloqueio entre dois usuários.
     *
     * @param euId id de quem bloqueou
     * @param outroId id de quem foi bloqueado
     * @return true se o backend aceitar a operação
     */
    public boolean desbloquear(Long euId, Long outroId) {
        String url = String.format("%s?bloqueadorId=%d&bloqueadoId=%d", baseUrl, euId, outroId);

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .DELETE()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            return response.statusCode() == 200 || response.statusCode() == 204;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Verifica se existe bloqueio entre dois usuários.
     *
     * @param euId id do usuário 1
     * @param outroId id do usuário 2
     * @return future com true se existir bloqueio
     */
    public CompletableFuture<Boolean> verificarBloqueio(Long euId, Long outroId) {
        String url = String.format("%s/status?usuario1=%d&usuario2=%d", baseUrl, euId, outroId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        return Boolean.parseBoolean(response.body());
                    }
                    return false;
                })
                .exceptionally(e -> false);
    }
}