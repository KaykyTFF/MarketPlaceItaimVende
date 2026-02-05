package org.example.service;

import org.example.app.AppConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

/**
 * Serviço para chamadas simples da api de usuário.
 */
public class UsuarioService {

    private static final String API_URL = AppConfig.URL_API + "/usuarios";

    /**
     * Atualiza a foto de perfil do usuário no backend.
     */
    public boolean atualizarFotoPerfil(Long idUsuario, String base64Foto) {
        try {
            String jsonBody = String.format("{\"fotoPerfil\": \"%s\"}", base64Foto);

            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL + "/" + idUsuario + "/foto"))
                    .header("Content-Type", "application/json")
                    .method("PATCH", HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() == 200 || response.statusCode() == 204) {
                System.out.println("✅ Foto salva no banco com sucesso!");
                return true;
            } else {
                System.err.println("❌ Erro ao salvar no banco. Status: " + response.statusCode());
                System.err.println("Resposta: " + response.body());
                return false;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
