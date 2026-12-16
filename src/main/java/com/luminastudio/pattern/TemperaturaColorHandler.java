package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Modifica la temperatura cromática desplazando el balance entre tonos cálidos (rojo)
 * y fríos (azul), y delega al siguiente eslabón.
 */
public class TemperaturaColorHandler extends CapaFiltroHandler {

    public TemperaturaColorHandler() {
        super(
                "Temperatura de Color",
                "Equilibra el tono entre matices fríos y cálidos.",
                -1.0,
                1.0,
                0.12,
                true
        );
    }

    @Override
    protected boolean aplicar(PeticionRevelado peticion) {
        WritableImage origen = peticion.getImagenTrabajo();
        int ancho = (int) Math.round(origen.getWidth());
        int alto = (int) Math.round(origen.getHeight());
        PixelReader reader = origen.getPixelReader();
        if (reader == null) {
            return true;
        }

        double deltaRojo = intensidad * 0.25;
        double deltaVerde = intensidad * 0.04;
        double deltaAzul = -intensidad * 0.25;

        WritableImage resultado = new WritableImage(ancho, alto);
        PixelWriter writer = resultado.getPixelWriter();

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Color color = reader.getColor(x, y);
                double r = clamp(color.getRed() + deltaRojo);
                double g = clamp(color.getGreen() + deltaVerde);
                double b = clamp(color.getBlue() + deltaAzul);
                writer.setColor(x, y, Color.color(r, g, b, color.getOpacity()));
            }
        }

        peticion.setImagenTrabajo(resultado);
        return true;
    }

    @Override
    public String formatearIntensidad() {
        int valor = (int) Math.round(intensidad * 100.0);
        if (valor > 0) {
            return "+" + valor + " Cálido";
        }
        if (valor < 0) {
            return valor + " Frío";
        }
        return "Neutro";
    }
}
