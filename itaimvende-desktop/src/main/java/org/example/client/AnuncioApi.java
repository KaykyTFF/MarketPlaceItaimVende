package org.example.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.app.AppConfig;
import org.example.model.Anuncio;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Cliente HTTP para consumir os endpoints de anúncio no backend.
 * Aqui ficam as chamadas de listar, criar, atualizar e buscar com filtros.
 */
public class AnuncioApi {

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false)
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

    /**
     * Busca todos os anúncios de forma assíncrona.
     * Isso é usado na Home pra não travar a interface.
     *
     * @return future com a lista de anúncios
     */
    public CompletableFuture<List<Anuncio>> buscarTodos() {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.URL_ANUNCIOS))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            return mapper.readValue(response.body(),
                                    mapper.getTypeFactory().constructCollectionType(List.class, Anuncio.class));
                        } catch (Exception e) {
                            throw new RuntimeException("Erro ao parsear anúncios", e);
                        }
                    }
                    throw new RuntimeException("Erro: " + response.statusCode());
                });
    }

    /**
     * Busca todos os anúncios de forma síncrona.
     * Serve para telas que precisam da resposta na hora (ex: busca).
     *
     * @return lista de anúncios (vazia se der erro)
     */
    public List<Anuncio> buscarTodosSync() {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_ANUNCIOS))
                    .header("Content-Type", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200) {
                return mapper.readValue(response.body(),
                        mapper.getTypeFactory().constructCollectionType(List.class, Anuncio.class));
            }
        } catch (IOException | InterruptedException e) {
            System.err.println("Erro na busca síncrona: " + e.getMessage());
        }

        return new ArrayList<>();
    }

    /**
     * Envia um anúncio novo para o backend.
     *
     * @param anuncio anúncio a ser criado
     * @return future com o anúncio retornado pelo backend
     */
    public CompletableFuture<Anuncio> criar(Anuncio anuncio) {
        try {
            String json = mapper.writeValueAsString(anuncio);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_ANUNCIOS))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200 || response.statusCode() == 201) {
                            try {
                                return mapper.readValue(response.body(), Anuncio.class);
                            } catch (Exception e) {
                                throw new RuntimeException("Erro ao parsear anúncio", e);
                            }
                        }
                        throw new RuntimeException("Erro: " + response.statusCode());
                    });

        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Atualiza um anúncio existente.
     * O usuarioId vai na query para o backend validar permissão.
     *
     * @param id id do anúncio
     * @param anuncio novos dados
     * @param usuarioId id do usuário logado
     * @return future com o anúncio atualizado
     */
    public CompletableFuture<Anuncio> atualizar(Long id, Anuncio anuncio, Long usuarioId) {
        try {
            String json = mapper.writeValueAsString(anuncio);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_ANUNCIOS + "/" + id + "?usuarioLogadoId=" + usuarioId))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            try {
                                return mapper.readValue(response.body(), Anuncio.class);
                            } catch (Exception e) {
                                throw new RuntimeException("Erro ao converter resposta do anuncio");
                            }
                        }
                        throw new RuntimeException("Erro na atualizacao: " + response.statusCode());
                    });
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Busca anúncios usando filtros de termo, categoria e faixa de preço.
     * A paginação é passada também, se existir.
     *
     * @param termo termo de busca
     * @param categoria categoria selecionada
     * @param min preço mínimo
     * @param max preço máximo
     * @param pagina página da busca
     * @return future com a lista filtrada
     */
    public CompletableFuture<List<Anuncio>> buscarComFiltros(String termo, String categoria, Double min, Double max, Integer pagina) {
        StringBuilder url = new StringBuilder(AppConfig.URL_ANUNCIOS + "/busca?");

        if (termo != null && !termo.isEmpty()) url.append("termo=").append(encoded(termo)).append("&");
        if (categoria != null) url.append("categoria=").append(encoded(categoria)).append("&");
        if (min != null) url.append("min=").append(min).append("&");
        if (max != null) url.append("max=").append(max).append("&");
        if (pagina != null) url.append("pagina=").append(pagina).append("&");

        if (url.charAt(url.length() - 1) == '&') url.setLength(url.length() - 1);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url.toString()))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            return mapper.readValue(response.body(),
                                    mapper.getTypeFactory().constructCollectionType(List.class, Anuncio.class));
                        } catch (Exception e) {
                            throw new RuntimeException("Erro ao parsear busca", e);
                        }
                    }
                    return new ArrayList<>();
                });
    }

    /**
     * Encode simples para não quebrar URL quando tem espaço ou caracteres especiais.
     */
    private String encoded(String valor) {
        try {
            return java.net.URLEncoder.encode(valor, java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            return valor;
        }
    }
}