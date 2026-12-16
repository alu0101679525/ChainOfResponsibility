package com.luminastudio.ui;

import com.luminastudio.pattern.CapaFiltroHandler;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Tarjeta visual para una capa individual de la cadena de revelado.
 * Permite activarla/desactivarla, ajustar su intensidad y reordenarla en la cadena.
 */
public class TarjetaCapa extends VBox {

    private final CapaFiltroHandler capa;
    private final Label etiquetaValor;
    private final Label badgeAnulada;
    private final Button botonSubir;
    private final Button botonBajar;

    public TarjetaCapa(CapaFiltroHandler capa,
                       int indice,
                       int totalCapas,
                       Runnable alCambiar,
                       Runnable alSubir,
                       Runnable alBajar) {
        this.capa = capa;
        getStyleClass().add("layer-card");
        setSpacing(8);

        CheckBox checkActiva = new CheckBox();
        checkActiva.setSelected(capa.isActiva());
        checkActiva.getStyleClass().add("layer-checkbox");
        checkActiva.setOnAction(e -> {
            capa.setActiva(checkActiva.isSelected());
            alCambiar.run();
        });

        Label titulo = new Label(capa.getNombre());
        titulo.getStyleClass().add("layer-title");

        etiquetaValor = new Label(capa.formatearIntensidad());
        etiquetaValor.getStyleClass().add("layer-value");

        Region separador = new Region();
        HBox.setHgrow(separador, Priority.ALWAYS);

        botonSubir = new Button("↑");
        botonSubir.getStyleClass().add("order-button");
        botonSubir.setTooltip(new Tooltip("Subir capa en la cadena"));
        botonSubir.setDisable(indice == 0);
        botonSubir.setOnAction(e -> alSubir.run());

        botonBajar = new Button("↓");
        botonBajar.getStyleClass().add("order-button");
        botonBajar.setTooltip(new Tooltip("Bajar capa en la cadena"));
        botonBajar.setDisable(indice >= totalCapas - 1);
        botonBajar.setOnAction(e -> alBajar.run());

        HBox cabecera = new HBox(8, checkActiva, titulo, separador, etiquetaValor, botonSubir, botonBajar);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Label descripcion = new Label(capa.getDescripcion());
        descripcion.getStyleClass().add("layer-description");
        descripcion.setWrapText(true);

        HBox filaBadges = new HBox(6);
        filaBadges.setAlignment(Pos.CENTER_LEFT);

        if (capa.esCortocircuito()) {
            Label badgeExclusivo = new Label("Exclusivo B/N");
            badgeExclusivo.getStyleClass().add("badge-exclusivo");
            filaBadges.getChildren().add(badgeExclusivo);
        }

        badgeAnulada = new Label("Anulada por Boceto");
        badgeAnulada.getStyleClass().add("badge-anulada");
        badgeAnulada.setVisible(false);
        badgeAnulada.setManaged(false);
        filaBadges.getChildren().add(badgeAnulada);

        Slider slider = new Slider(capa.getMinIntensidad(), capa.getMaxIntensidad(), capa.getIntensidad());
        slider.getStyleClass().add("layer-slider");
        slider.valueProperty().addListener((obs, anterior, nuevo) -> {
            capa.setIntensidad(nuevo.doubleValue());
            etiquetaValor.setText(capa.formatearIntensidad());
            if (capa.isActiva()) {
                alCambiar.run();
            }
        });

        getChildren().add(cabecera);
        getChildren().add(descripcion);
        if (!filaBadges.getChildren().isEmpty()) {
            getChildren().add(filaBadges);
        }
        getChildren().add(slider);
    }

    /**
     * Marca visualmente la tarjeta como atenuada cuando una capa superior
     * con cortocircuito (como {@code ModoBocetoExclusivoHandler}) está activa.
     */
    public void setAnulada(boolean anulada) {
        if (anulada) {
            if (!getStyleClass().contains("capa-anulada")) {
                getStyleClass().add("capa-anulada");
            }
            badgeAnulada.setVisible(true);
            badgeAnulada.setManaged(true);
        } else {
            getStyleClass().remove("capa-anulada");
            badgeAnulada.setVisible(false);
            badgeAnulada.setManaged(false);
        }
    }

    public CapaFiltroHandler getCapa() {
        return capa;
    }
}
