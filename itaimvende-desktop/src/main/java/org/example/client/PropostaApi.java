package org.example.client;

import org.example.app.AppConfig;
import org.example.model.Proposta;
import org.example.util.JsonUtils;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Cliente da API para ações de proposta.
 */
public class PropostaApi {

    private final HttpClient client;
    private final String baseUrl;

    /**
     * Inicializa o cliente e define a rota base de propostas.
     */
    public PropostaApi() {
        this.client = HttpClient.newHttpClient();
        this.baseUrl = AppConfig.URL_API + "/propostas";
    }

    /**
     * Busca o status de uma proposta pelo id.
     *
     * @param propostaId id da proposta
     * @return status da proposta ou ERRO
     */
    public CompletableFuture<String> buscarStatusProposta(Long propostaId) {
        String url = baseUrl + "/" + propostaId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            // Lê a proposta e pega só o status
                            Proposta p = JsonUtils.fromJson(response.body(), Proposta.class);
                            return p != null ? p.getStatus() : "ERRO";
                        } catch (Exception e) {
                            return "ERRO";
                        }
                    }
                    return "ERRO";
                })
                .exceptionally(e -> "ERRO");
    }

    /**
     * Envia uma nova proposta para a API.
     *
     * @param proposta dados da proposta
     * @param usuarioLogadoId id do usuário logado
     * @return proposta criada ou null
     */
    public Proposta criar(Proposta proposta, Long usuarioLogadoId) {
        try {
            String json = JsonUtils.toJson(proposta);
            String url = baseUrl + "?usuarioLogadoId=" + usuarioLogadoId;

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return JsonUtils.fromJson(response.body(), Proposta.class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Responde uma proposta aceitando ou recusando.
     *
     * @param propostaId id da proposta
     * @param aceitar true para aceitar, false para recusar
     * @return null se der certo, ou uma mensagem de erro
     */
    public String responder(Long propostaId, boolean aceitar) {
        try {
            // Envia só o campo aceitar no corpo
            Map<String, Boolean> payload = new HashMap<>();
            payload.put("aceitar", aceitar);
            String json = JsonUtils.toJson(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/" + propostaId + "/responder"))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return null; // Sucesso
            } else {
                return response.body();
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Erro de conexão: " + e.getMessage();
        }
    }

    /**
     * Lista propostas recebidas por um usuário.
     *
     * @param usuarioId id do usuário
     * @return lista de propostas recebidas
     */
    public List<Proposta> listarRecebidas(Long usuarioId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/recebidas/" + usuarioId))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return JsonUtils.fromJsonToList(response.body(), Proposta[].class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }

    /**
     * Lista propostas enviadas por um usuário.
     *
     * @param usuarioId id do usuário
     * @return lista de propostas enviadas
     */
    public List<Proposta> listarEnviadas(Long usuarioId) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/enviadas/" + usuarioId))
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return JsonUtils.fromJsonToList(response.body(), Proposta[].class);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return Collections.emptyList();
    }
}
