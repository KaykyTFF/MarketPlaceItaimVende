package org.example.session;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import org.example.app.AppConfig;
import org.example.model.Endereco;
import org.example.model.UsuarioDTO;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * Gerencia os endereços do usuário logado e sincroniza com o backend.
 */
public class EnderecoManager {

    private static EnderecoManager instance;
    private final List<Endereco> enderecos = new ArrayList<>();

    // Cliente HTTP e mapper para JSON
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private final String API_ENDERECOS = AppConfig.URL_API + "/enderecos";

    private EnderecoManager() {
        // Singleton
    }

    public static EnderecoManager getInstance() {
        if (instance == null) {
            instance = new EnderecoManager();
        }
        return instance;
    }

    public List<Endereco> getEnderecos() {
        return enderecos;
    }

    /**
     * Carrega os endereços do usuário e atualiza a lista local.
     */
    public void carregarEnderecos(Runnable onLoaded) {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null) return;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_ENDERECOS + "/usuario/" + user.getId()))
                .GET()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    if (res.statusCode() == 200) {
                        try {
                            List<Endereco> lista = mapper.readValue(res.body(), new TypeReference<List<Endereco>>() {});

                            // Atualização da lista junto com a UI
                            Platform.runLater(() -> {
                                enderecos.clear();
                                enderecos.addAll(lista);
                                if (onLoaded != null) onLoaded.run();
                            });
                        } catch (Exception e) {
                            System.err.println("Erro ao processar JSON de enderecos: " + e.getMessage());
                        }
                    } else {
                        System.err.println("Erro ao carregar enderecos. Status: " + res.statusCode());
                    }
                })
                .exceptionally(ex -> {
                    System.err.println("Erro de conexao ao carregar enderecos: " + ex.getMessage());
                    return null;
                });
    }

    /**
     * Envia um endereço novo e recarrega a lista ao finalizar.
     */
    public void adicionar(Endereco endereco, Runnable onComplete) {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null) return;

        // Vincula o endereço ao usuário da sessão
        endereco.setUsuarioId(user.getId());

        try {
            String json = mapper.writeValueAsString(endereco);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_ENDERECOS))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(res -> {
                        if (res.statusCode() == 200 || res.statusCode() == 201) {
                            // Recarrega para manter a lista sincronizada
                            carregarEnderecos(onComplete);
                        } else {
                            System.err.println("Falha ao salvar endereco. Status: " + res.statusCode());
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Atualiza um endereço existente.
     */
    public void atualizar(Endereco antigo, Endereco novo, Runnable onComplete) {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null || antigo.getId() == null) return;

        // Mantém o id e o dono do endereço
        novo.setId(antigo.getId());
        novo.setUsuarioId(user.getId());

        try {
            String json = mapper.writeValueAsString(novo);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_ENDERECOS))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(res -> {
                        if (res.statusCode() == 200) {
                            carregarEnderecos(onComplete);
                        } else {
                            System.err.println("Falha ao atualizar endereco. Status: " + res.statusCode());
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Define o endereço padrão do usuário.
     */
    public void definirComoPrincipal(Long enderecoId, Runnable onComplete) {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null || enderecoId == null) return;

        String url = String.format("%s/usuarios/%d/endereco-padrao?enderecoId=%d",
                AppConfig.URL_API, user.getId(), enderecoId);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .method("PATCH", HttpRequest.BodyPublishers.noBody())
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    if (res.statusCode() == 200) {
                        // Atualiza a sessão para refletir na tela
                        user.setEnderecoPadraoId(enderecoId);
                        Platform.runLater(onComplete);
                    } else {
                        System.err.println("Erro ao definir principal: " + res.statusCode());
                    }
                });
    }

    /**
     * Retorna o endereço marcado como principal na sessão.
     */
    public Endereco getEnderecoPrincipal() {
        UsuarioDTO user = Sessao.getUsuario();
        if (user == null || user.getEnderecoPadraoId() == null) return null;

        return enderecos.stream()
                .filter(e -> e.getId().equals(user.getEnderecoPadraoId()))
                .findFirst()
                .orElse(null);
    }

    /**
     * Remove um endereço e recarrega a lista.
     */
    public void remover(Endereco endereco, Runnable onComplete) {
        if (endereco.getId() == null) return;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_ENDERECOS + "/" + endereco.getId()))
                .DELETE()
                .build();

        client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    if (res.statusCode() == 200) {
                        // Recarrega para não ficar com lista desatualizada
                        carregarEnderecos(onComplete);
                    } else {
                        System.err.println("Erro ao remover endereco: " + res.statusCode());
                    }
                });
    }
}
