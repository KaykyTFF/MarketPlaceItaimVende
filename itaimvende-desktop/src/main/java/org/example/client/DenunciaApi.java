package org.example.client;

import org.example.app.AppConfig;
import org.example.model.Denuncia;
import org.example.util.JsonUtils;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Cliente da API para criar denúncias.
 */
public class DenunciaApi {

    private final HttpClient client;
    private final String baseUrl;

    /**
     * Inicializa o cliente e define a rota base de denúncias.
     */
    public DenunciaApi() {
        this.client = HttpClient.newHttpClient();
        this.baseUrl = AppConfig.URL_API + "/denuncias";
    }

    /**
     * Monta uma denúncia e envia para a API.
     *
     * @param denuncianteId id do usuário que denuncia
     * @param denunciadoId id do usuário denunciado
     * @param anuncioId id do anúncio relacionado
     * @param motivo motivo informado
     * @return true se a API aceitar a denúncia
     */
    public boolean denunciarUsuario(Long denuncianteId, Long denunciadoId, Long anuncioId, String motivo) {
        try {
            Denuncia d = new Denuncia();
            d.setDenuncianteId(denuncianteId);
            d.setDenunciadoId(denunciadoId);
            d.setAnuncioId(anuncioId);
            d.setMotivo(motivo);
            d.setDescricao("Denúncia via Chat");

            return criar(d);
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Envia uma denúncia para a API.
     *
     * @param denuncia objeto com os dados da denúncia
     * @return true se a API retornar sucesso
     */
    public boolean criar(Denuncia denuncia) {
        try {
            String json = JsonUtils.toJson(denuncia);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.statusCode() == 200;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
