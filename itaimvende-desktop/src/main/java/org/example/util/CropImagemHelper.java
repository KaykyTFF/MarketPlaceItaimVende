package org.example.util;

import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Classe utilitaria para realizar cortes circulares em imagens
 * Realiza calculos matematicos baseados na posicao visual do elemento para gerar um novo recorte
 */
public class CropImagemHelper {

    /**
     * Calcula a area de corte baseada no zoom e deslocamento da imagem original dentro do container
     * Gera uma nova imagem com fundo transparente contendo apenas a area selecionada pelo circulo
     *
     * @param iv Componente visual contendo a imagem original manipulada pelo usuario
     * @param raio Raio do circulo de corte desejado
     * @param wContainer Largura total da area de visualizacao
     * @param hContainer Altura total da area de visualizacao
     * @return Objeto Image contendo o resultado do corte circular
     */
    public static Image cropCircular(ImageView iv, double raio, double wContainer, double hContainer) {
        double diametro = raio * 2;
        Image imagemOriginal = iv.getImage();

        double escalaFit = iv.getFitWidth() / imagemOriginal.getWidth();
        double escalaTotal = escalaFit * iv.getScaleX();

        Bounds bounds = iv.getBoundsInParent();

        double centroCirculoX = wContainer / 2.0;
        double centroCirculoY = hContainer / 2.0;

        double circuloMinX = centroCirculoX - raio;
        double circuloMinY = centroCirculoY - raio;

        double offsetX = circuloMinX - bounds.getMinX();
        double offsetY = circuloMinY - bounds.getMinY();

        double cropX = offsetX / escalaTotal;
        double cropY = offsetY / escalaTotal;
        double cropSize = diametro / escalaTotal;

        cropX = Math.max(0, Math.min(cropX, imagemOriginal.getWidth() - cropSize));
        cropY = Math.max(0, Math.min(cropY, imagemOriginal.getHeight() - cropSize));
        cropSize = Math.min(cropSize, Math.min(imagemOriginal.getWidth() - cropX, imagemOriginal.getHeight() - cropY));

        ImageView recorte = new ImageView(imagemOriginal);
        recorte.setViewport(new Rectangle2D(cropX, cropY, cropSize, cropSize));
        recorte.setFitWidth(diametro);
        recorte.setFitHeight(diametro);
        recorte.setPreserveRatio(false);
        recorte.setSmooth(true);

        Group grupo = new Group(recorte);
        Circle clipCircle = new Circle(raio, raio, raio);
        grupo.setClip(clipCircle);

        SnapshotParameters params = new SnapshotParameters();
        params.setFill(Color.TRANSPARENT);
        params.setViewport(new Rectangle2D(0, 0, diametro, diametro));

        return grupo.snapshot(params, null);
    }
}