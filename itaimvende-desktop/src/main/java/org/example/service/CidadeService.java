package org.example.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import org.example.app.AppConfig;
import org.example.model.Cidade;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Serviço para carregar cidades e ajudar com dados de estado e cep.
 */
public class CidadeService {

    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String API_URL = AppConfig.URL_API + "/cidades";

    // CEPs usados como sugestão no cadastro
    private static final Map<String, String> CEP_MAP = new HashMap<>();
    static {
        // Piauí
        CEP_MAP.put("Paulistana", "64750-000");
        CEP_MAP.put("Acauã", "64755-000");
        CEP_MAP.put("Betânia do Piauí", "64753-000");
        CEP_MAP.put("Curral Novo do Piauí", "64758-000");
        CEP_MAP.put("Jacobina do Piauí", "64755-000");
        CEP_MAP.put("Queimada Nova", "64758-000");
        CEP_MAP.put("Patos do Piauí", "64555-000");
        CEP_MAP.put("Simões", "64585-000");
        CEP_MAP.put("Caridade do Piauí", "64590-000");
        CEP_MAP.put("Caldeirão Grande do Piauí", "64695-000");
        CEP_MAP.put("Marcolândia", "64685-000");
        CEP_MAP.put("Jaicós", "64675-000");
        CEP_MAP.put("Massapê do Piauí", "64678-000");
        CEP_MAP.put("Picos", "64600-000");

        // Pernambuco
        CEP_MAP.put("Afrânio", "56360-000");
        CEP_MAP.put("Petrolina", "56300-000");
    }

    // Conversão simples de sigla para nome do estado
    private static final Map<String, String> ESTADO_MAP = Map.of(
            "PI", "Piauí",
            "PE", "Pernambuco",
            "SP", "São Paulo",
            "BA", "Bahia",
            "CE", "Ceará",
            "MA", "Maranhão"
    );

    /**
     * Carrega a lista de cidades e retorna pelo callback.
     */
    public void carregarCidades(Consumer<List<Cidade>> callback) {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .GET()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    if (res.statusCode() == 200) {
                        try {
                            List<Cidade> lista = mapper.readValue(res.body(), new TypeReference<List<Cidade>>() {});
                            // Atualiza a UI no thread do JavaFX
                            Platform.runLater(() -> callback.accept(lista));
                        } catch (Exception e) {
                            e.printStackTrace();
                            Platform.runLater(() -> callback.accept(new ArrayList<>()));
                        }
                    }
                });
    }

    /**
     * Retorna um cep sugerido para a cidade, se existir no mapa.
     */
    public String obterCepSugerido(String nomeCidade) {
        return CEP_MAP.getOrDefault(nomeCidade, "");
    }

    /**
     * Converte a sigla para o nome do estado quando tiver no mapa.
     */
    public String obterNomeEstadoCompleto(String sigla) {
        if (sigla == null) return "";
        return ESTADO_MAP.getOrDefault(sigla.toUpperCase(), sigla);
    }
}
