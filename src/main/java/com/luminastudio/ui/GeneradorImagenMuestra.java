package com.luminastudio.ui;

import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Genera por código una fotografía artística de muestra rica en degradados cromáticos,
 * luces cálidas y frías, y bordes geométricos definidos para probar de inmediato cada
 * filtro y el impacto de reordenar las capas.
 */
public final class GeneradorImagenMuestra {

    private static final int ANCHO = 840;
    private static final int ALTO = 540;

    private GeneradorImagenMuestra() {
    }

    public static WritableImage crearImagenMuestra() {
        WritableImage imagen = new WritableImage(ANCHO, ALTO);
        PixelWriter writer = imagen.getPixelWriter();

        double horizonteY = ALTO * 0.60;
        double solX = ANCHO * 0.72;
        double solY = ALTO * 0.28;
        double solRadio = 54.0;

        for (int y = 0; y < ALTO; y++) {
            double ny = (double) y / ALTO;
            for (int x = 0; x < ANCHO; x++) {
                double nx = (double) x / ANCHO;
                Color pixel;

                if (y < horizonteY) {
                    // Cielo con degradado atardecer azul cobalto -> ámbar cálido
                    double tCielo = y / horizonteY;
                    Color cenit = Color.color(0.11, 0.24, 0.56);
                    Color medio = Color.color(0.36, 0.45, 0.76);
                    Color horizonte = Color.color(0.98, 0.58, 0.36);

                    pixel = tCielo < 0.55
                            ? cenit.interpolate(medio, tCielo / 0.55)
                            : medio.interpolate(horizonte, (tCielo - 0.55) / 0.45);

                    // Sol y halo luminoso
                    double distSol = Math.hypot(x - solX, y - solY);
                    if (distSol <= solRadio) {
                        double tCentro = distSol / solRadio;
                        pixel = Color.color(1.0, 0.98, 0.88).interpolate(Color.color(1.0, 0.76, 0.25), tCentro);
                    } else if (distSol < solRadio * 3.1) {
                        double glow = Math.pow(1.0 - (distSol - solRadio) / (solRadio * 2.1), 2.0) * 0.55;
                        pixel = pixel.interpolate(Color.color(1.0, 0.85, 0.52), glow);
                    }

                    // Montañas lejanas
                    double perfilLejano = horizonteY - 72.0
                            - 38.0 * Math.sin(nx * 5.2 + 0.4)
                            - 18.0 * Math.cos(nx * 13.0);
                    if (y >= perfilLejano) {
                        double factorProf = Math.min(1.0, (y - perfilLejano) / 110.0);
                        pixel = Color.color(0.24, 0.27, 0.47).interpolate(Color.color(0.15, 0.19, 0.35), factorProf);
                    }

                    // Cordillera cercana con más contraste
                    double perfilCercano = horizonteY - 30.0
                            - 46.0 * Math.abs(Math.sin(nx * 3.4 - 0.3))
                            - 12.0 * Math.sin(nx * 17.0);
                    if (y >= perfilCercano) {
                        double sombreado = 0.5 + 0.5 * Math.sin(nx * 19.0);
                        pixel = Color.color(0.09, 0.14, 0.25).interpolate(Color.color(0.16, 0.26, 0.39), sombreado * 0.5);
                    }
                } else {
                    // Agua con reflejo cálido del sol y ondas suaves
                    double tAgua = (y - horizonteY) / (ALTO - horizonteY);
                    Color aguaCerca = Color.color(0.07, 0.20, 0.34);
                    Color aguaHorizonte = Color.color(0.24, 0.35, 0.55);
                    pixel = aguaHorizonte.interpolate(aguaCerca, tAgua);

                    double onda = Math.sin(y * 0.38 + nx * 16.0) * 14.0;
                    double distReflejo = Math.abs((x + onda) - solX);
                    double anchoReflejo = 22.0 + tAgua * 90.0;
                    if (distReflejo < anchoReflejo) {
                        double fuerzaReflejo = (1.0 - distReflejo / anchoReflejo) * (0.75 - tAgua * 0.35);
                        double brilloOnda = 0.65 + 0.35 * Math.sin(y * 0.55);
                        pixel = pixel.interpolate(Color.color(1.0, 0.78, 0.42), fuerzaReflejo * brilloOnda);
                    }
                }

                // Elementos geométricos nítidos en primer plano para evidenciar bordes, pixel art y desenfoque
                pixel = aplicarGeometriaPrimerPlano(x, y, pixel, ny);

                writer.setColor(x, y, pixel);
            }
        }

        return imagen;
    }

    private static Color aplicarGeometriaPrimerPlano(int x, int y, Color base, double ny) {
        // Círculo esmeralda con aro blanco nítido a la izquierda
        double cx1 = ANCHO * 0.23;
        double cy1 = ALTO * 0.72;
        double dist1 = Math.hypot(x - cx1, y - cy1);
        if (dist1 <= 74.0) {
            if (dist1 >= 67.0) {
                return Color.color(0.98, 0.99, 1.0);
            }
            double grad = dist1 / 67.0;
            return Color.color(0.16, 0.84, 0.68).interpolate(Color.color(0.05, 0.50, 0.48), grad);
        }

        // Prisma / rombo coral-dorado en el centro-izquierda
        double cx2 = ANCHO * 0.44;
        double cy2 = ALTO * 0.76;
        double manhattan = Math.abs(x - cx2) * 0.85 + Math.abs(y - cy2);
        if (manhattan <= 68.0) {
            if (manhattan >= 62.0) {
                return Color.color(1.0, 0.96, 0.90);
            }
            double t = (x - (cx2 - 68.0)) / 136.0;
            return Color.color(0.96, 0.28, 0.42).interpolate(Color.color(1.0, 0.74, 0.20), clamp01(t));
        }

        // Franja / vela geométrica cobalto-violeta a la derecha
        double tx = x - ANCHO * 0.77;
        double ty = y - ALTO * 0.64;
        if (tx >= -48 && tx <= 58 && ty >= -45 && ty <= 115) {
            double bordeIzq = -0.35 * ty + 20.0;
            if (tx >= bordeIzq - 38 && tx <= bordeIzq + 38) {
                if (Math.abs(tx - (bordeIzq - 38)) < 3.5 || Math.abs(tx - (bordeIzq + 38)) < 3.5) {
                    return Color.color(0.95, 0.97, 1.0);
                }
                return Color.color(0.22, 0.45, 0.98).interpolate(Color.color(0.58, 0.24, 0.88), clamp01(ny));
            }
        }

        return base;
    }

    private static double clamp01(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
