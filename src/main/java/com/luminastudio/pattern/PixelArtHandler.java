package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Agrupa bloques cuadrados de píxeles promediando su color según el tamaño de celda
 * configurado y delega al siguiente eslabón.
 */
public class PixelArtHandler extends CapaFiltroHandler {

    public PixelArtHandler() {
        super(
                "Pixel Art",
                "Agrupa bloques de píxeles según el tamaño de celda.",
                1.0,
                24.0,
                6.0,
                false
        );
    }

    @Override
    protected boolean aplicar(PeticionRevelado peticion) {
        int tam = Math.max(1, (int) Math.round(intensidad));
        if (tam <= 1) {
            return true;
        }

        WritableImage origen = peticion.getImagenTrabajo();
        int ancho = (int) Math.round(origen.getWidth());
        int alto = (int) Math.round(origen.getHeight());
        PixelReader reader = origen.getPixelReader();
        if (reader == null) {
            return true;
        }

        WritableImage resultado = new WritableImage(ancho, alto);
        PixelWriter writer = resultado.getPixelWriter();

        for (int by = 0; by < alto; by += tam) {
            int maxY = Math.min(by + tam, alto);
            for (int bx = 0; bx < ancho; bx += tam) {
                int maxX = Math.min(bx + tam, ancho);
                Color promedio = calcularPromedioBloque(reader, bx, by, maxX, maxY);
                pintarBloque(writer, bx, by, maxX, maxY, promedio);
            }
        }

        peticion.setImagenTrabajo(resultado);
        return true;
    }

    private static Color calcularPromedioBloque(PixelReader reader, int minX, int minY, int maxX, int maxY) {
        double sumR = 0.0;
        double sumG = 0.0;
        double sumB = 0.0;
        double sumA = 0.0;
        int cuenta = 0;

        for (int y = minY; y < maxY; y++) {
            for (int x = minX; x < maxX; x++) {
                Color c = reader.getColor(x, y);
                sumR += c.getRed();
                sumG += c.getGreen();
                sumB += c.getBlue();
                sumA += c.getOpacity();
                cuenta++;
            }
        }

        if (cuenta == 0) {
            return Color.TRANSPARENT;
        }
        return Color.color(
                clamp(sumR / cuenta),
                clamp(sumG / cuenta),
                clamp(sumB / cuenta),
                clamp(sumA / cuenta)
        );
    }

    private static void pintarBloque(PixelWriter writer, int minX, int minY, int maxX, int maxY, Color color) {
        for (int y = minY; y < maxY; y++) {
            for (int x = minX; x < maxX; x++) {
                writer.setColor(x, y, color);
            }
        }
    }

    @Override
    public String formatearIntensidad() {
        return Math.max(1, (int) Math.round(intensidad)) + " px";
    }
}
