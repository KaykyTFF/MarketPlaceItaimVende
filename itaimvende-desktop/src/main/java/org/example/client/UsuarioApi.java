package org.example.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.app.AppConfig;
import org.example.model.UsuarioDTO;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Cliente da API para operações de usuário.
 */
public class UsuarioApi {

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * Atualiza a foto de perfil do usuário.
     *
     * @param usuarioId id do usuário
     * @param base64 foto em base64
     * @return true se atualizar com sucesso
     */
    public CompletableFuture<Boolean> atualizarFoto(Long usuarioId, String base64) {
        try {
            // O backend espera o campo fotoPerfil
            Map<String, String> payload = Map.of("fotoPerfil", base64);
            String json = mapper.writeValueAsString(payload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_API + "/usuarios/" + usuarioId + "/foto"))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            return true;
                        }
                        System.err.println("❌ Falha ao enviar foto. Status: " + response.statusCode());
                        return false;
                    });

        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Busca um usuário pelo id.
     *
     * @param id id do usuário
     * @return usuário ou null
     */
    public CompletableFuture<UsuarioDTO> buscarPorId(Long id) {
        // Evita chamada sem id
        if (id == null) return CompletableFuture.completedFuture(null);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(AppConfig.URL_API + "/usuarios/" + id))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            return mapper.readValue(response.body(), UsuarioDTO.class);
                        } catch (Exception e) {
                            System.err.println("Erro JSON Usuario: " + e.getMessage());
                        }
                    }
                    return null;
                });
    }

    /**
     * Atualiza os dados do usuário.
     *
     * @param usuario dados atualizados
     * @return usuário atualizado ou null
     */
    public CompletableFuture<UsuarioDTO> atualizarUsuario(UsuarioDTO usuario) {
        try {
            // Converte o objeto para json
            String json = mapper.writeValueAsString(usuario);

            String url = AppConfig.URL_API + "/usuarios/" + usuario.getId();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            try {
                                return mapper.readValue(response.body(), UsuarioDTO.class);
                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        } else {
                            System.err.println("Erro ao atualizar usuário: " + response.statusCode());
                        }
                        return null;
                    });
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }
}
