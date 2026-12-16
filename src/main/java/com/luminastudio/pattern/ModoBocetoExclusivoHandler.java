package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Eslabón con cortocircuito artístico: transforma la imagen en un boceto monocromo
 * de alto contraste mediante detección de bordes Sobel + escala de grises e interrumpe
 * la cadena ({@code return false}) para preservar el acabado en blanco y negro.
 */
public class ModoBocetoExclusivoHandler extends CapaFiltroHandler {

    public ModoBocetoExclusivoHandler() {
        super(
                "Modo Boceto Exclusivo",
                "Boceto B/N de alto contraste; detiene las capas inferiores.",
                0.1,
                1.0,
                0.60,
                false
        );
    }

    @Override
    protected boolean aplicar(PeticionRevelado peticion) {
        WritableImage origen = peticion.getImagenTrabajo();
        int ancho = (int) Math.round(origen.getWidth());
        int alto = (int) Math.round(origen.getHeight());
        PixelReader reader = origen.getPixelReader();
        if (reader == null || ancho == 0 || alto == 0) {
            return false;
        }

        double[][] lum = new double[alto][ancho];
        double[][] alfa = new double[alto][ancho];
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Color c = reader.getColor(x, y);
                lum[y][x] = 0.299 * c.getRed() + 0.587 * c.getGreen() + 0.114 * c.getBlue();
                alfa[y][x] = c.getOpacity();
            }
        }

        WritableImage resultado = new WritableImage(ancho, alto);
        PixelWriter writer = resultado.getPixelWriter();

        double fuerzaTrazos = 0.45 + intensidad * 0.55;
        double gananciaBorde = 1.2 + intensidad * 2.2;

        for (int y = 0; y < alto; y++) {
            int ym = Math.max(0, y - 1);
            int yp = Math.min(alto - 1, y + 1);
            for (int x = 0; x < ancho; x++) {
                int xm = Math.max(0, x - 1);
                int xp = Math.min(ancho - 1, x + 1);

                double gx = -lum[ym][xm] + lum[ym][xp]
                        - 2.0 * lum[y][xm] + 2.0 * lum[y][xp]
                        - lum[yp][xm] + lum[yp][xp];
                double gy = -lum[ym][xm] - 2.0 * lum[ym][x] - lum[ym][xp]
                        + lum[yp][xm] + 2.0 * lum[yp][x] + lum[yp][xp];

                double magnitud = Math.min(1.0, Math.hypot(gx, gy) * gananciaBorde);
                double trazo = 1.0 - magnitud;
                double grisAltoContraste = clamp((lum[y][x] - 0.5) * 1.45 + 0.55);
                double valorFinal = clamp(trazo * fuerzaTrazos + grisAltoContraste * (1.0 - fuerzaTrazos));

                writer.setColor(x, y, Color.color(valorFinal, valorFinal, valorFinal, alfa[y][x]));
            }
        }

        peticion.setImagenTrabajo(resultado);
        return false;
    }

    @Override
    public boolean esCortocircuito() {
        return true;
    }

    @Override
    public String formatearIntensidad() {
        return (int) Math.round(intensidad * 100.0) + "%";
    }
}
