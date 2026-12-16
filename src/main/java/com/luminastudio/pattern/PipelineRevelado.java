package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;
import javafx.scene.image.WritableImage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Gestor de la cadena de responsabilidad de revelado.
 * Mantiene el primer eslabón fijo ({@link VistaOriginalHandler}) y la lista ordenada
 * de capas editables, re-enlazándolas dinámicamente mediante {@code setSiguiente(...)}.
 */
public class PipelineRevelado {

    private final VistaOriginalHandler primerEslabon;
    private final List<CapaFiltroHandler> capasEditables;

    public PipelineRevelado() {
        this.primerEslabon = new VistaOriginalHandler();
        this.capasEditables = new ArrayList<>();
        this.capasEditables.add(new BrilloContrasteHandler());
        this.capasEditables.add(new TemperaturaColorHandler());
        this.capasEditables.add(new ModoBocetoExclusivoHandler());
        this.capasEditables.add(new PixelArtHandler());
        this.capasEditables.add(new DesenfoqueHandler());
        enlazarCadena();
    }

    /**
     * Enlaza dinámicamente el eslabón fijo inicial con todas las capas editables
     * según su orden actual.
     */
    public void enlazarCadena() {
        CapaFiltroHandler actual = primerEslabon;
        for (CapaFiltroHandler capa : capasEditables) {
            actual.setSiguiente(capa);
            actual = capa;
        }
        actual.setSiguiente(null);
    }

    /**
     * Desplaza una capa hacia arriba (posición anterior en la cadena) y re-enlaza.
     */
    public boolean moverCapaArriba(int indice) {
        if (indice <= 0 || indice >= capasEditables.size()) {
            return false;
        }
        Collections.swap(capasEditables, indice, indice - 1);
        enlazarCadena();
        return true;
    }

    /**
     * Desplaza una capa hacia abajo (posición posterior en la cadena) y re-enlaza.
     */
    public boolean moverCapaAbajo(int indice) {
        if (indice < 0 || indice >= capasEditables.size() - 1) {
            return false;
        }
        Collections.swap(capasEditables, indice, indice + 1);
        enlazarCadena();
        return true;
    }

    /**
     * Ejecuta la cadena completa sobre una copia de trabajo de {@code imagenOriginal}.
     */
    public WritableImage ejecutar(WritableImage imagenOriginal, boolean verOriginal) {
        enlazarCadena();
        PeticionRevelado peticion = new PeticionRevelado(imagenOriginal, verOriginal);
        primerEslabon.procesar(peticion);
        return peticion.getImagenTrabajo();
    }

    /**
     * Devuelve el índice de la primera capa activa que produce cortocircuito,
     * o {@code -1} si ninguna interrumpe la cadena.
     */
    public int getIndicePrimerCortocircuitoActivo() {
        for (int i = 0; i < capasEditables.size(); i++) {
            CapaFiltroHandler capa = capasEditables.get(i);
            if (capa.isActiva() && capa.esCortocircuito()) {
                return i;
            }
        }
        return -1;
    }

    public List<CapaFiltroHandler> getCapasEditables() {
        return Collections.unmodifiableList(capasEditables);
    }

    public VistaOriginalHandler getPrimerEslabon() {
        return primerEslabon;
    }
}
