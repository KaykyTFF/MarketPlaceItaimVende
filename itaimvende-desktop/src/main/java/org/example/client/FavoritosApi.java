package org.example.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.model.Anuncio;
import org.example.session.Sessao;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Cliente da API responsável pelos favoritos do usuário.
 */
public class FavoritosApi {

    private static final String BASE_URL = "http://localhost:8096/api/favoritos";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper;

    /**
     * Configura o mapper para lidar com datas.
     */
    public FavoritosApi() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
    }

    /**
     * Busca os anúncios favoritados do usuário logado.
     *
     * @return lista de anúncios favoritos
     */
    public CompletableFuture<List<Anuncio>> buscarFavoritos() {
        // Se não tiver usuário na sessão, retorna lista vazia
        if (Sessao.getUsuario() == null) {
            return CompletableFuture.completedFuture(new ArrayList<>());
        }

        Long usuarioId = Sessao.getUsuario().getId();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/usuario/" + usuarioId))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            // Converte o retorno da API em lista de anúncios
                            return mapper.readValue(response.body(),
                                    new TypeReference<List<Anuncio>>() {});
                        } catch (Exception e) {
                            System.err.println("Erro ao parsear favoritos: " + e.getMessage());
                        }
                    }
                    return new ArrayList<>();
                });
    }

    /**
     * Adiciona um anúncio aos favoritos.
     *
     * @param anuncioId id do anúncio
     * @return true se a operação der certo
     */
    public CompletableFuture<Boolean> adicionar(Long anuncioId) {
        if (Sessao.getUsuario() == null) {
            return CompletableFuture.completedFuture(false);
        }

        Long usuarioId = Sessao.getUsuario().getId();

        String json = String.format("{\"usuarioId\":%d,\"anuncioId\":%d}", usuarioId, anuncioId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> response.statusCode() == 201 || response.statusCode() == 200);
    }

    /**
     * Remove um anúncio dos favoritos.
     *
     * @param anuncioId id do anúncio
     * @return true se remover com sucesso
     */
    public CompletableFuture<Boolean> remover(Long anuncioId) {
        if (Sessao.getUsuario() == null) {
            return CompletableFuture.completedFuture(false);
        }

        Long usuarioId = Sessao.getUsuario().getId();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/usuario/" + usuarioId + "/anuncio/" + anuncioId))
                .header("Content-Type", "application/json")
                .DELETE()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> response.statusCode() == 200 || response.statusCode() == 204);
    }

    /**
     * Verifica se um anúncio já está nos favoritos.
     *
     * @param anuncioId id do anúncio
     * @return true se for favorito
     */
    public CompletableFuture<Boolean> isFavorito(Long anuncioId) {
        if (Sessao.getUsuario() == null) {
            return CompletableFuture.completedFuture(false);
        }

        Long usuarioId = Sessao.getUsuario().getId();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/usuario/" + usuarioId + "/anuncio/" + anuncioId + "/exists"))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response ->
                        response.statusCode() == 200 &&
                                Boolean.parseBoolean(response.body()));
    }

    /**
     * Alterna o estado de favorito de um anúncio.
     *
     * @param anuncioId id do anúncio
     * @return true se a operação for concluída
     */
    public CompletableFuture<Boolean> alternarFavorito(Long anuncioId) {
        // Verifica se o anúncio já está favoritado
        return isFavorito(anuncioId).thenCompose(existe -> {
            if (existe) {
                System.out.println("Removendo favorito: " + anuncioId);
                return remover(anuncioId);
            } else {
                System.out.println("Adicionando favorito: " + anuncioId);
                return adicionar(anuncioId);
            }
        });
    }
}
