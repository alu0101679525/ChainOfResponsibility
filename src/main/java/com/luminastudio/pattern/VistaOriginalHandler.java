package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;

/**
 * Primer eslabón fijo de la cadena. Si {@code peticion.isVerOriginal()} es {@code true},
 * restaura la imagen original en la petición y corta la cadena (cortocircuito)
 * sin invocar al resto de filtros.
 */
public class VistaOriginalHandler extends CapaFiltroHandler {

    public VistaOriginalHandler() {
        super(
                "Vista Original",
                "Restaura la fotografía original y detiene el procesamiento.",
                0.0,
                1.0,
                1.0,
                true
        );
    }

    @Override
    protected boolean aplicar(PeticionRevelado peticion) {
        if (peticion.isVerOriginal()) {
            peticion.restaurarOriginal();
            return false;
        }
        return true;
    }

    @Override
    public boolean esCortocircuito() {
        return true;
    }
}
