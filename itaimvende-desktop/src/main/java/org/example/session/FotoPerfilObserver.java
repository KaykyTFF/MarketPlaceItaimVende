package org.example.session;

import javafx.application.Platform;
import javafx.scene.image.Image;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Observer simples para avisar quando a foto de perfil mudar.
 */
public class FotoPerfilObserver {

    private static final List<Consumer<Image>> listeners = new ArrayList<>();

    private FotoPerfilObserver() {}

    /**
     * Registra um listener para receber a imagem atualizada.
     *
     * @param listener listener que recebe a nova imagem
     */
    public static void registrar(Consumer<Image> listener) {
        listeners.add(listener);
    }

    /**
     * Remove um listener registrado.
     *
     * @param listener listener a remover
     */
    public static void remover(Consumer<Image> listener) {
        listeners.remove(listener);
    }

    /**
     * Notifica todos os listeners com a nova imagem.
     *
     * @param novaImagem imagem atualizada
     */
    public static void notificarMudanca(Image novaImagem) {
        // Atualiza no thread do JavaFX
        Platform.runLater(() -> {
            for (Consumer<Image> listener : listeners) {
                listener.accept(novaImagem);
            }
        });
    }

    /**
     * Limpa todos os listeners.
     */
    public static void limpar() {
        listeners.clear();
    }
}
