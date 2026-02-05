package org.example.service;

import javafx.application.Platform;
import javafx.scene.image.Image;
import org.example.model.UsuarioDTO;
import org.example.session.Sessao;
import org.example.util.ImagemUtils;

import java.util.concurrent.CompletableFuture;

/**
 * Serviço que salva e sincroniza a foto de perfil.
 */
public class FotoPerfilService {

    private final UsuarioService usuarioService = new UsuarioService();

    /**
     * Converte a imagem, salva na sessão e tenta enviar para o backend.
     */
    public CompletableFuture<Boolean> salvarFotoPerfil(Image imagemCortada) {
        return CompletableFuture.supplyAsync(() -> {
            String base64 = ImagemUtils.toBase64Png(imagemCortada);

            if (base64 == null) {
                System.err.println("❌ Erro ao converter imagem para Base64");
                return false;
            }

            UsuarioDTO user = Sessao.getUsuario();
            if (user == null) {
                System.err.println("❌ Usuário na sessão é nulo");
                return false;
            }

            // Atualiza a foto na sessão
            user.setFotoPerfil(base64);
            System.out.println("✅ Foto salva localmente. Tamanho: " + base64.length() + " chars");

            // Envia para o backend
            boolean sucesso = usuarioService.atualizarFotoPerfil(user.getId(), base64);

            if (sucesso) {
                System.out.println("☁️ Foto sincronizada com o backend!");
            } else {
                System.err.println("⚠️ Erro ao sincronizar com backend");
            }

            return sucesso;
        });
    }
}
