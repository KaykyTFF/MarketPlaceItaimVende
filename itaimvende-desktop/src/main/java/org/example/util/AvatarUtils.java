package org.example.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import java.io.ByteArrayInputStream;
import java.util.Base64;

/**
 * Utilitário para manipulação e exibição de avatares de usuário
 * Gerencia a conversão de strings Base64 para imagens JavaFX e aplica máscaras circulares
 * Fornece mecanismos de fallback caso a imagem principal falhe
 */
public class AvatarUtils {

    // Caminhos das imagens padrão
    private static final String AVATAR_PADRAO = "/images/avatar_padrao.png";
    private static final String AVATAR_FALLBACK_URL = "https://cdn-icons-png.flaticon.com/512/847/847969.png";

    /**
     * Cria um componente de imagem circular a partir de uma string codificada
     * Trata erros de decodificação e aplica imagens padrão se necessário
     *
     * @param fotoBase64 String contendo os dados da imagem em formato Base64
     * @param tamanho Diâmetro desejado para o avatar em pixels
     * @return Componente ImageView configurado e recortado em círculo
     */
    public static ImageView criarAvatar(String fotoBase64, double tamanho) {
        ImageView imgView = new ImageView();
        Image imagem = null;

        // Tenta converter o Base64 se ele existir
        if (fotoBase64 != null && !fotoBase64.isEmpty()) {
            try {
                // Limpeza de dados para garantir integridade da string
                String limpo = fotoBase64.replace("\n", "").replace("\r", "").trim();

                // Remove o cabeçalho de dados da string se presente
                if (limpo.contains(",")) {
                    limpo = limpo.split(",")[1];
                }

                // Decodifica os bytes e cria o objeto Image
                byte[] imageBytes = Base64.getDecoder().decode(limpo);
                imagem = new Image(new ByteArrayInputStream(imageBytes));
            } catch (Exception e) {
                System.err.println("Erro ao converter avatar Base64: " + e.getMessage());
                // Em caso de falha a variável imagem permanece nula acionando o fallback
            }
        }

        // Se a imagem for nula ou inválida aplica o recurso de backup
        if (imagem == null || imagem.isError()) {
            try {
                // Tenta carregar do diretório de recursos local
                imagem = new Image(AvatarUtils.class.getResourceAsStream(AVATAR_PADRAO));
            } catch (Exception e) {
                // Se falhar localmente busca uma imagem genérica na web
                imagem = new Image(AVATAR_FALLBACK_URL, true); // true ativa carregamento em background
            }
        }

        // Configura as propriedades visuais do componente
        imgView.setImage(imagem);
        imgView.setFitWidth(tamanho);
        imgView.setFitHeight(tamanho);
        imgView.setPreserveRatio(false); // Desativa proporção para preencher totalmente a área
        imgView.setSmooth(true);

        // Aplica o recorte circular para dar o formato de avatar
        double raio = tamanho / 2;
        imgView.setClip(new Circle(raio, raio, raio));

        return imgView;
    }
}