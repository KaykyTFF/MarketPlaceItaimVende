package org.example.service;

import org.example.app.AppConfig;
import org.example.client.AnuncioApi;
import org.example.model.Anuncio;
import org.example.model.UsuarioDTO;
import org.example.session.Sessao;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Regras e chamadas relacionadas a anúncios.
 */
public class AnuncioService {

    private final AnuncioApi anuncioApi = new AnuncioApi();
    private final HttpClient client = HttpClient.newHttpClient();

    /**
     * Monta o anúncio e envia para a API.
     */
    public CompletableFuture<Anuncio> criarAnuncio(String titulo, String descricao, Double preco, String categoria, String condicao, String cidade, String bairro, List<String> imagensBase64, Map<String, String> detalhes) {

        UsuarioDTO usuario = Sessao.getUsuario();
        if (usuario == null) {
            return CompletableFuture.failedFuture(new RuntimeException("Sessão expirada"));
        }

        Anuncio anuncio = new Anuncio();
        anuncio.setUsuarioId(usuario.getId());
        anuncio.setTitulo(titulo);
        anuncio.setDescricao(descricao);
        anuncio.setPreco(preco);
        anuncio.setCategoria(categoria);
        anuncio.setTipo(condicao);
        anuncio.setCidade(cidade);
        anuncio.setBairro(bairro);

        // Junta os detalhes no formato que o backend espera
        if (detalhes != null && !detalhes.isEmpty()) {
            String detalhesFormatados = detalhes.entrySet().stream()
                    .filter(e -> e.getValue() != null && !e.getValue().trim().isEmpty())
                    .map(entry -> entry.getKey() + ":" + entry.getValue())
                    .collect(Collectors.joining("|"));

            anuncio.setDetalhes(detalhesFormatados);
        }

        // A primeira imagem fica como capa
        for (int i = 0; i < imagensBase64.size(); i++) {
            anuncio.adicionarImagem(imagensBase64.get(i), i == 0);
        }

        return anuncioApi.criar(anuncio);
    }

    /**
     * Busca anúncios e filtra pelo usuário.
     */
    public CompletableFuture<List<Anuncio>> buscarPorUsuario(Long usuarioId) {
        return anuncioApi.buscarTodos()
                .thenApply(lista -> lista.stream()
                        .filter(a -> a.getUsuarioId().equals(usuarioId))
                        .collect(Collectors.toList()));
    }

    /**
     * Atualiza dados de um anúncio.
     */
    public CompletableFuture<Anuncio> atualizarAnuncio(Long id, String titulo, String descricao,
                                                       Double preco, String categoria, String condicao,
                                                       String cidade, String bairro, List<String> imagensBase64,
                                                       Map<String, String> detalhes) {

        UsuarioDTO usuario = Sessao.getUsuario();
        if (usuario == null) return CompletableFuture.failedFuture(new RuntimeException("Sessão expirada"));

        Anuncio anuncio = new Anuncio();
        anuncio.setId(id);
        anuncio.setUsuarioId(usuario.getId());
        anuncio.setTitulo(titulo);
        anuncio.setDescricao(descricao);
        anuncio.setPreco(preco);
        anuncio.setCategoria(categoria);
        anuncio.setTipo(condicao);
        anuncio.setCidade(cidade);
        anuncio.setBairro(bairro);

        if (detalhes != null && !detalhes.isEmpty()) {
            String formatados = detalhes.entrySet().stream()
                    .filter(e -> e.getValue() != null && !e.getValue().trim().isEmpty())
                    .map(entry -> entry.getKey() + ":" + entry.getValue())
                    .collect(Collectors.joining("|"));
            anuncio.setDetalhes(formatados);
        }

        for (int i = 0; i < imagensBase64.size(); i++) {
            anuncio.adicionarImagem(imagensBase64.get(i), i == 0);
        }

        return anuncioApi.atualizar(id, anuncio, usuario.getId());
    }

    /**
     * Conta quantas vendas concluídas o usuário tem.
     */
    public CompletableFuture<Integer> contarVendasConcluidas(Long usuarioId) {
        String url = AppConfig.URL_ANUNCIOS + "/vendas/count/" + usuarioId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> {
                    if (response.statusCode() == 200) {
                        try {
                            return Integer.parseInt(response.body().trim());
                        } catch (NumberFormatException e) {
                            return 0;
                        }
                    }
                    return 0;
                })
                .exceptionally(e -> 0);
    }
}
