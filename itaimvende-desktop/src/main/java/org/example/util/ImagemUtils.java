package org.example.util;

import javafx.scene.image.Image;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.ImageView;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;

/**
 * Classe utilitária responsável pelo processamento e conversão de imagens
 * Gerencia a transformação entre objetos visuais do JavaFX e strings codificadas em Base64 para persistência
 */
public class ImagemUtils {

    /**
     * Converte um objeto de imagem do JavaFX para uma string codificada em Base64 no formato PNG
     * Utiliza o SwingFXUtils para a ponte gráfica e adiciona o cabeçalho de dados padrão
     * * @param img O objeto de imagem a ser convertido
     * @return String contendo os dados da imagem ou nulo em caso de falha na conversão
     */
    public static String toBase64Png(Image img) {
        if (img == null) {
            return null;
        }

        try {
            BufferedImage bImage = SwingFXUtils.fromFXImage(img, null);
            if (bImage == null) {
                return null;
            }

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            boolean sucesso = ImageIO.write(bImage, "png", baos);

            if (!sucesso) {
                return null;
            }

            return "data:image/png;base64," + Base64.getEncoder().encodeToString(baos.toByteArray());

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Decodifica uma string Base64 transformando os dados binários em um objeto de imagem utilizável
     * Trata automaticamente a presença ou ausência do cabeçalho de metadados da string
     *
     * @param base64 A string codificada contendo a imagem
     * @return O objeto Image recriado ou nulo se a string for inválida
     */
    public static Image fromBase64(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return null;
        }
        try {
            String dados = base64.contains(",") ? base64.split(",")[1] : base64;
            byte[] imgBytes = Base64.getDecoder().decode(dados);
            return new Image(new ByteArrayInputStream(imgBytes));
        } catch (Exception e) {
            System.err.println("⚠️ Erro ao decodificar imagem Base64");
            return null;
        }
    }

    /**
     * Método auxiliar que decodifica a string e aplica a imagem resultante diretamente em um componente visual
     * Evita falhas silenciosas caso a conversão não produza um resultado válido
     *
     * @param view O componente de interface onde a imagem será exibida
     * @param base64 Os dados da imagem a serem carregados
     */
    public static void carregarEmImageView(ImageView view, String base64) {
        Image img = fromBase64(base64);
        if (img != null) {
            view.setImage(img);
        }
    }

    /**
     * Lê o conteúdo binário de um arquivo físico e o converte para uma sequência de caracteres Base64
     * Útil para preparar arquivos locais para envio ao servidor
     *
     * @param arquivo O arquivo no disco a ser lido
     * @return String codificada ou nulo se o arquivo não existir
     */
    public static String fileToBase64(File arquivo) {
        if (arquivo == null || !arquivo.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(arquivo)) {
            byte[] bytes = fis.readAllBytes();
            return Base64.getEncoder().encodeToString(bytes);
        } catch (Exception e) {
            System.err.println("⚠️ Erro ao converter arquivo para Base64: " + e.getMessage());
            return null;
        }
    }

    /**
     * Carrega uma imagem diretamente do sistema de arquivos para a memória
     * Instancia o objeto gráfico a partir do fluxo de leitura do arquivo
     *
     * @param arquivo O arquivo físico da imagem
     * @return Objeto Image carregado ou nulo em caso de erro de leitura
     */
    public static Image fileToImage(File arquivo) {
        if (arquivo == null || !arquivo.exists()) {
            return null;
        }
        try {
            return new Image(new FileInputStream(arquivo));
        } catch (Exception e) {
            System.err.println("⚠️ Erro ao carregar imagem: " + e.getMessage());
            return null;
        }
    }

    /**
     * Atalho para o método de decodificação principal
     * Mantido para compatibilidade semântica ou legibilidade do código
     *
     * @param base64 String codificada da imagem
     * @return Objeto Image resultante
     */
    public static Image base64ToImage(String base64) {
        return fromBase64(base64);
    }

    /**
     * Tenta carregar uma imagem dos recursos internos da aplicação e recorre a uma URL externa caso falhe
     * Garante que a interface sempre tenha um elemento visual válido para exibir
     *
     * @param caminhoRecurso Caminho relativo dentro do classpath do projeto
     * @param urlFallback Endereço web alternativo caso o recurso local falhe
     * @return A imagem carregada de uma das fontes ou nulo se ambas falharem
     */
    public static Image carregarImagemOuPadrao(String caminhoRecurso, String urlFallback) {
        try {
            Image img = new Image(ImagemUtils.class.getResourceAsStream(caminhoRecurso));
            if (!img.isError()) return img;
        } catch (Exception ignored) {}

        try {
            return new Image(urlFallback);
        } catch (Exception e) {
            System.err.println("⚠️ Erro ao carregar imagem fallback: " + e.getMessage());
            return null;
        }
    }
}