package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Ajusta el brillo y el contraste píxel a píxel según su intensidad configurada
 * y delega la petición al siguiente eslabón.
 */
public class BrilloContrasteHandler extends CapaFiltroHandler {

    public BrilloContrasteHandler() {
        super(
                "Brillo y Contraste",
                "Ajusta la luminosidad global y el rango dinámico.",
                -1.0,
                1.0,
                0.08,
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

        double factorContraste = 1.0 + intensidad * 0.6;
        double offsetBrillo = intensidad * 0.45;

        WritableImage resultado = new WritableImage(ancho, alto);
        PixelWriter writer = resultado.getPixelWriter();

        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                Color color = reader.getColor(x, y);
                double r = clamp((color.getRed() - 0.5) * factorContraste + 0.5 + offsetBrillo);
                double g = clamp((color.getGreen() - 0.5) * factorContraste + 0.5 + offsetBrillo);
                double b = clamp((color.getBlue() - 0.5) * factorContraste + 0.5 + offsetBrillo);
                writer.setColor(x, y, Color.color(r, g, b, color.getOpacity()));
            }
        }

        peticion.setImagenTrabajo(resultado);
        return true;
    }

    @Override
    public String formatearIntensidad() {
        int porcentaje = (int) Math.round(intensidad * 100.0);
        return (porcentaje > 0 ? "+" : "") + porcentaje + "%";
    }
}
