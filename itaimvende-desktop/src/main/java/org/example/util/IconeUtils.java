package org.example.util;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.InputStream;

/**
 * Gerenciador de carregamento de recursos graficos da aplicacao
 * Facilita a instanciacao de icones com dimensoes padronizadas a partir do classpath
 */
public class IconeUtils {

    /**
     * Carrega uma imagem dos recursos e cria um componente visual configurado
     * Aplica suavizacao e mantem a proporcao da imagem original
     *
     * @param caminho Localizacao do arquivo dentro da pasta resources
     * @param tamanho Dimensao de largura e altura a ser aplicada
     * @return Componente ImageView pronto para uso ou nulo se houver erro
     */
    public static ImageView carregar(String caminho, double tamanho) {
        try {
            // Tenta carregar O caminho deve começar com barra se estiver na raiz do resources
            InputStream is = IconeUtils.class.getResourceAsStream(caminho);

            if (is == null) {
                System.err.println("❌ ERRO: Imagem não encontrada no caminho: " + caminho);
                System.err.println("   -> Verifique se a pasta 'images' está dentro de 'src/main/resources'");
                return null;
            }

            Image img = new Image(is);
            ImageView view = new ImageView(img);
            view.setFitWidth(tamanho);
            view.setFitHeight(tamanho);
            view.setPreserveRatio(true);
            view.setSmooth(true); // Deixa o ícone mais bonito

            return view;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}