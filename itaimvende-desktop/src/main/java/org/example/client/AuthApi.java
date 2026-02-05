package org.example.client;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.app.AppConfig;
import org.example.model.UsuarioDTO;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Cliente HTTP para autenticação.
 * Faz login, cadastro e confirmação de conta.
 */
public class AuthApi {

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final ObjectMapper mapper = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    /**
     * Faz login no backend usando email e senha.
     *
     * @param email email do usuário
     * @param senha senha do usuário
     * @return future com o UsuarioDTO retornado pelo backend
     */
    public CompletableFuture<UsuarioDTO> login(String email, String senha) {
        Map<String, String> loginPayload = new HashMap<>();
        loginPayload.put("email", email);
        loginPayload.put("senha", senha);

        try {
            String json = mapper.writeValueAsString(loginPayload);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_AUTH + "/login"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            try {
                                return mapper.readValue(response.body(), UsuarioDTO.class);
                            } catch (Exception e) {
                                throw new RuntimeException("Erro ao parsear resposta do login", e);
                            }
                        } else if (response.statusCode() == 401) {
                            throw new RuntimeException("E-mail ou senha incorretos.");
                        } else if (response.statusCode() == 403) {
                            String msgErro = response.body();

                            // Se vier o marcador do backend, a tela usa isso pra abrir o popup de reativação
                            if (msgErro != null && msgErro.contains("CONTA_INATIVA")) {
                                throw new RuntimeException("CONTA_INATIVA");
                            } else {
                                throw new RuntimeException("Conta não ativada. Verifique seu e-mail.");
                            }
                        } else {
                            throw new RuntimeException("Erro no servidor: " + response.statusCode());
                        }
                    });

        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Envia os dados de cadastro para o backend.
     *
     * @param usuario dados do usuário
     * @return future com "OK" quando dá certo ou a mensagem do backend quando dá erro
     */
    public CompletableFuture<String> cadastrar(UsuarioDTO usuario) {
        try {
            String json = mapper.writeValueAsString(usuario);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_AUTH + "/cadastro"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            return "OK";
                        }
                        return response.body();
                    });

        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Confirma o cadastro usando email e código recebido.
     *
     * @param email email do usuário
     * @param codigo código enviado por email
     * @return true quando o backend confirma
     */
    public CompletableFuture<Boolean> confirmarCadastro(String email, String codigo) {
        try {
            Map<String, String> dados = Map.of("email", email, "codigo", codigo);
            String json = mapper.writeValueAsString(dados);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_AUTH + "/confirmar-cadastro"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> response.statusCode() == 200);

        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Pede para reenviar o código de confirmação.
     *
     * @param email email do usuário
     * @return true se o backend aceitar o pedido
     */
    public CompletableFuture<Boolean> reenviarCodigo(String email) {
        try {
            Map<String, String> dados = Map.of("email", email);
            String json = mapper.writeValueAsString(dados);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_AUTH + "/reenviar-codigo"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> response.statusCode() == 200);

        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }

    /**
     * Reativa uma conta que foi desativada.
     * Esse endpoint fica no UsuarioController, por isso usa URL_API.
     *
     * @param email email do usuário
     * @param senha senha do usuário
     * @return "OK" quando dá certo, senão dispara erro com a mensagem do backend
     */
    public CompletableFuture<String> reativarConta(String email, String senha) {
        try {
            Map<String, String> dados = new HashMap<>();
            dados.put("email", email);
            dados.put("senha", senha);

            String json = mapper.writeValueAsString(dados);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(AppConfig.URL_API + "/usuarios/reativar"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenApply(response -> {
                        if (response.statusCode() == 200) {
                            return "OK";
                        } else {
                            throw new RuntimeException(response.body());
                        }
                    });
        } catch (Exception e) {
            return CompletableFuture.failedFuture(e);
        }
    }
}