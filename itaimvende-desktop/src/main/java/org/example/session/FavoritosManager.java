package org.example.session;

import javafx.application.Platform;
import org.example.client.FavoritosApi;
import org.example.model.Anuncio;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Mantém os favoritos do usuário em memória e sincroniza com o backend.
 */
public class FavoritosManager {

    // Guarda só os ids para checagem rápida
    private static final Set<Long> favoritosIds = new HashSet<>();

    // Lista usada pela UI
    private static final List<Anuncio> favoritos = new ArrayList<>();

    // Listeners para atualizar telas quando muda
    private static final List<Consumer<Anuncio>> listenersAdd = new ArrayList<>();
    private static final List<Consumer<Anuncio>> listenersRemove = new ArrayList<>();

    private static final FavoritosApi api = new FavoritosApi();
    private static boolean carregado = false;

    private FavoritosManager() {}

    /**
     * Carrega os favoritos do backend para a lista local.
     */
    public static void carregarDoServidor() {
        if (Sessao.getUsuario() == null) return;

        api.buscarFavoritos().thenAccept(lista -> {
            Platform.runLater(() -> {
                favoritosIds.clear();
                favoritos.clear();

                for (Anuncio a : lista) {
                    favoritosIds.add(a.getId());
                    favoritos.add(a);
                }

                carregado = true;
            });
        }).exceptionally(ex -> {
            System.err.println("Erro ao carregar favoritos: " + ex.getMessage());
            return null;
        });
    }

    /**
     * Adiciona favorito localmente e tenta sincronizar com o backend.
     */
    public static void adicionar(Anuncio anuncio) {
        if (anuncio == null || favoritosIds.contains(anuncio.getId())) return;

        // Atualiza primeiro para a UI responder rápido
        favoritosIds.add(anuncio.getId());
        favoritos.add(anuncio);
        notificar(listenersAdd, anuncio);

        // Se falhar no backend, desfaz
        api.adicionar(anuncio.getId()).exceptionally(ex -> {
            Platform.runLater(() -> {
                favoritosIds.remove(anuncio.getId());
                favoritos.removeIf(a -> a.getId().equals(anuncio.getId()));
                notificar(listenersRemove, anuncio);
            });
            return false;
        });
    }

    /**
     * Remove favorito localmente e tenta sincronizar com o backend.
     */
    public static void remover(Anuncio anuncio) {
        if (anuncio == null || !favoritosIds.contains(anuncio.getId())) return;

        favoritosIds.remove(anuncio.getId());
        favoritos.removeIf(a -> a.getId().equals(anuncio.getId()));
        notificar(listenersRemove, anuncio);

        // Se falhar no backend, volta para o estado anterior
        api.remover(anuncio.getId()).exceptionally(ex -> {
            Platform.runLater(() -> {
                favoritosIds.add(anuncio.getId());
                favoritos.add(anuncio);
                notificar(listenersAdd, anuncio);
            });
            return false;
        });
    }

    /**
     * Alterna entre adicionar e remover.
     */
    public static void alternar(Anuncio anuncio) {
        if (isFavorito(anuncio)) remover(anuncio);
        else adicionar(anuncio);
    }

    /**
     * Verifica se o anúncio está nos favoritos.
     */
    public static boolean isFavorito(Anuncio anuncio) {
        return anuncio != null && favoritosIds.contains(anuncio.getId());
    }

    /**
     * Retorna uma cópia da lista de favoritos.
     */
    public static List<Anuncio> getFavoritos() {
        return new ArrayList<>(favoritos);
    }

    /**
     * Registra listener chamado quando adiciona favorito.
     */
    public static void registrarOnAdd(Consumer<Anuncio> listener) {
        listenersAdd.add(listener);
    }

    /**
     * Registra listener chamado quando remove favorito.
     */
    public static void registrarOnRemove(Consumer<Anuncio> listener) {
        listenersRemove.add(listener);
    }

    private static void notificar(List<Consumer<Anuncio>> listeners, Anuncio anuncio) {
        // Garante atualização no thread do JavaFX
        Platform.runLater(() -> listeners.forEach(l -> l.accept(anuncio)));
    }

    /**
     * Limpa favoritos locais, usado ao deslogar.
     */
    public static void limpar() {
        favoritosIds.clear();
        favoritos.clear();
        carregado = false;
    }
}
