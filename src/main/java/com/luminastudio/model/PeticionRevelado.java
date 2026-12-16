package com.luminastudio.model;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;

import java.util.Objects;

/**
 * Encapsula la petición que atraviesa la cadena de responsabilidad de revelado.
 * Mantiene una referencia inmutable a la imagen original, la imagen de trabajo
 * transformada eslabón tras eslabón y el indicador para visualizar la original.
 */
public class PeticionRevelado {

    private final WritableImage imagenOriginal;
    private WritableImage imagenTrabajo;
    private boolean verOriginal;

    public PeticionRevelado(WritableImage imagenOriginal, boolean verOriginal) {
        this.imagenOriginal = Objects.requireNonNull(imagenOriginal, "La imagen original no puede ser nula");
        this.verOriginal = verOriginal;
        this.imagenTrabajo = copiarImagen(imagenOriginal);
    }

    /**
     * Crea una copia independiente de una imagen JavaFX píxel a píxel.
     */
    public static WritableImage copiarImagen(Image origen) {
        Objects.requireNonNull(origen, "La imagen origen no puede ser nula");
        int ancho = (int) Math.round(origen.getWidth());
        int alto = (int) Math.round(origen.getHeight());
        WritableImage copia = new WritableImage(ancho, alto);
        PixelReader reader = origen.getPixelReader();
        PixelWriter writer = copia.getPixelWriter();
        if (reader != null) {
            for (int y = 0; y < alto; y++) {
                for (int x = 0; x < ancho; x++) {
                    writer.setArgb(x, y, reader.getArgb(x, y));
                }
            }
        }
        return copia;
    }

    /**
     * Restaura la imagen de trabajo a partir de la imagen original inmutable.
     */
    public void restaurarOriginal() {
        this.imagenTrabajo = copiarImagen(imagenOriginal);
    }

    public WritableImage getImagenOriginal() {
        return imagenOriginal;
    }

    public WritableImage getImagenTrabajo() {
        return imagenTrabajo;
    }

    public void setImagenTrabajo(WritableImage imagenTrabajo) {
        this.imagenTrabajo = Objects.requireNonNull(imagenTrabajo, "La imagen de trabajo no puede ser nula");
    }

    public boolean isVerOriginal() {
        return verOriginal;
    }

    public void setVerOriginal(boolean verOriginal) {
        this.verOriginal = verOriginal;
    }
}
