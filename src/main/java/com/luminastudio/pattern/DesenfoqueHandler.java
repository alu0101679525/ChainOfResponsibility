package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Aplica un suavizado (box blur separable en dos pasadas) según el radio configurado
 * y delega al siguiente eslabón de la cadena.
 */
public class DesenfoqueHandler extends CapaFiltroHandler {

    public DesenfoqueHandler() {
        super(
                "Desenfoque Suave",
                "Suaviza detalles y bordes mediante box blur separable.",
                0.0,
                8.0,
                2.0,
                false
        );
    }

    @Override
    protected boolean aplicar(PeticionRevelado peticion) {
        int radio = Math.max(0, (int) Math.round(intensidad));
        if (radio == 0) {
            return true;
        }

        WritableImage origen = peticion.getImagenTrabajo();
        int ancho = (int) Math.round(origen.getWidth());
        int alto = (int) Math.round(origen.getHeight());
        PixelReader reader = origen.getPixelReader();
        if (reader == null || ancho == 0 || alto == 0) {
            return true;
        }

        double[][] rSrc = new double[alto][ancho];
        double[][] gSrc = new double[alto][ancho];
        double[][] bSrc = new double[alto][ancho];
        double[][] aSrc = new double[alto][ancho];

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Color c = reader.getColor(x, y);
                rSrc[y][x] = c.getRed();
                gSrc[y][x] = c.getGreen();
                bSrc[y][x] = c.getBlue();
                aSrc[y][x] = c.getOpacity();
            }
        }

        double[][] rHoriz = new double[alto][ancho];
        double[][] gHoriz = new double[alto][ancho];
        double[][] bHoriz = new double[alto][ancho];
        double[][] aHoriz = new double[alto][ancho];

        // Pasada horizontal
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                int inicio = Math.max(0, x - radio);
                int fin = Math.min(ancho - 1, x + radio);
                double cuenta = fin - inicio + 1;
                double sr = 0.0;
                double sg = 0.0;
                double sb = 0.0;
                double sa = 0.0;
                for (int kx = inicio; kx <= fin; kx++) {
                    sr += rSrc[y][kx];
                    sg += gSrc[y][kx];
                    sb += bSrc[y][kx];
                    sa += aSrc[y][kx];
                }
                rHoriz[y][x] = sr / cuenta;
                gHoriz[y][x] = sg / cuenta;
                bHoriz[y][x] = sb / cuenta;
                aHoriz[y][x] = sa / cuenta;
            }
        }

        WritableImage resultado = new WritableImage(ancho, alto);
        PixelWriter writer = resultado.getPixelWriter();

        // Pasada vertical
        for (int y = 0; y < alto; y++) {
            int inicioY = Math.max(0, y - radio);
            int finY = Math.min(alto - 1, y + radio);
            double cuenta = finY - inicioY + 1;
            for (int x = 0; x < ancho; x++) {
                double sr = 0.0;
                double sg = 0.0;
                double sb = 0.0;
                double sa = 0.0;
                for (int ky = inicioY; ky <= finY; ky++) {
                    sr += rHoriz[ky][x];
                    sg += gHoriz[ky][x];
                    sb += bHoriz[ky][x];
                    sa += aHoriz[ky][x];
                }
                writer.setColor(x, y, Color.color(
                        clamp(sr / cuenta),
                        clamp(sg / cuenta),
                        clamp(sb / cuenta),
                        clamp(sa / cuenta)
                ));
            }
        }

        peticion.setImagenTrabajo(resultado);
        return true;
    }

    @Override
    public String formatearIntensidad() {
        return Math.max(0, (int) Math.round(intensidad)) + " px";
    }
}
