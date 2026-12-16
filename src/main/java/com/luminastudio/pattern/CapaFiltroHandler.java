package com.luminastudio.pattern;

import com.luminastudio.model.PeticionRevelado;

/**
 * Manejador abstracto del patrón Chain of Responsibility (GoF).
 * Define la referencia al siguiente eslabón, el estado de activación,
 * la intensidad del efecto y el método plantilla {@link #procesar(PeticionRevelado)}.
 */
public abstract class CapaFiltroHandler {

    protected CapaFiltroHandler siguiente;
    protected String nombre;
    protected boolean activa = true;
    protected double intensidad;

    protected String descripcion;
    protected double minIntensidad;
    protected double maxIntensidad;
    protected double intensidadDefecto;

    protected CapaFiltroHandler(String nombre,
                                String descripcion,
                                double minIntensidad,
                                double maxIntensidad,
                                double intensidadDefecto,
                                boolean activa) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.minIntensidad = minIntensidad;
        this.maxIntensidad = maxIntensidad;
        this.intensidadDefecto = intensidadDefecto;
        this.intensidad = intensidadDefecto;
        this.activa = activa;
    }

    public void setSiguiente(CapaFiltroHandler siguiente) {
        this.siguiente = siguiente;
    }

    public CapaFiltroHandler getSiguiente() {
        return siguiente;
    }

    /**
     * Método plantilla que orquesta el procesamiento de la capa actual
     * y la delegación al siguiente eslabón de la cadena si no hay cortocircuito.
     */
    public void procesar(PeticionRevelado peticion) {
        if (peticion == null) {
            return;
        }
        boolean continuar = true;
        if (activa) {
            continuar = aplicar(peticion);
        }
        if (continuar && siguiente != null) {
            siguiente.procesar(peticion);
        }
    }

    /**
     * Aplica la transformación concreta sobre {@code peticion.getImagenTrabajo()}.
     *
     * @return {@code true} para continuar la cadena; {@code false} para cortocircuitarla.
     */
    protected abstract boolean aplicar(PeticionRevelado peticion);

    /**
     * Indica si este manejador detiene la propagación de la cadena cuando está activo.
     */
    public boolean esCortocircuito() {
        return false;
    }

    public String formatearIntensidad() {
        return String.format("%.2f", intensidad);
    }

    protected static double clamp(double valor) {
        if (valor < 0.0) {
            return 0.0;
        }
        if (valor > 1.0) {
            return 1.0;
        }
        return valor;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public double getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(double intensidad) {
        if (intensidad < minIntensidad) {
            this.intensidad = minIntensidad;
        } else if (intensidad > maxIntensidad) {
            this.intensidad = maxIntensidad;
        } else {
            this.intensidad = intensidad;
        }
    }

    public double getMinIntensidad() {
        return minIntensidad;
    }

    public double getMaxIntensidad() {
        return maxIntensidad;
    }

    public double getIntensidadDefecto() {
        return intensidadDefecto;
    }
}
