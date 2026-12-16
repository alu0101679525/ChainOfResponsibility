package com.luminastudio.ui;

import com.luminastudio.model.PeticionRevelado;
import com.luminastudio.pattern.CapaFiltroHandler;
import com.luminastudio.pattern.PipelineRevelado;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interfaz principal de Lumina Studio: estudio de revelado fotográfico por capas
 * impulsado por el patrón Chain of Responsibility.
 */
public class LuminaStudioApp extends Application {

    private final PipelineRevelado pipeline = new PipelineRevelado();
    private final List<TarjetaCapa> tarjetas = new ArrayList<>();

    private WritableImage imagenOriginal;
    private WritableImage imagenResultado;
    private boolean verOriginal = false;

    private ImageView visorImagen;
    private Label etiquetaDimensiones;
    private Label pillOriginal;
    private VBox contenedorCapas;
    private PauseTransition debounceRender;

    @Override
    public void start(Stage stage) {
        imagenOriginal = GeneradorImagenMuestra.crearImagenMuestra();

        debounceRender = new PauseTransition(Duration.millis(25));
        debounceRender.setOnFinished(e -> renderizarInmediato());

        BorderPane raiz = new BorderPane();
        raiz.getStyleClass().add("app-root");

        raiz.setTop(crearBarraSuperior(stage));
        raiz.setCenter(crearAreaLienzo());
        raiz.setRight(crearPanelCapas());

        reconstruirTarjetasCapas();
        renderizarInmediato();

        Scene escena = new Scene(raiz, 1280, 800);
        String cssUrl = getClass().getResource("/styles.css") != null
                ? getClass().getResource("/styles.css").toExternalForm()
                : null;
        if (cssUrl != null) {
            escena.getStylesheets().add(cssUrl);
        }

        stage.setTitle("Lumina Studio — Revelado Fotográfico por Capas");
        stage.setMinWidth(1200);
        stage.setMinHeight(760);
        stage.setScene(escena);
        stage.show();
    }

    private HBox crearBarraSuperior(Stage stage) {
        Label marcaAcento = new Label("●");
        marcaAcento.getStyleClass().add("brand-dot");

        Label tituloApp = new Label("Lumina Studio");
        tituloApp.getStyleClass().add("brand-title");

        Label subtituloApp = new Label("Estudio de Revelado por Capas");
        subtituloApp.getStyleClass().add("brand-subtitle");

        HBox bloqueMarca = new HBox(10, marcaAcento, tituloApp, subtituloApp);
        bloqueMarca.setAlignment(Pos.CENTER_LEFT);

        Region espaciador = new Region();
        HBox.setHgrow(espaciador, Priority.ALWAYS);

        Button botonAbrir = new Button("Abrir Imagen");
        botonAbrir.getStyleClass().add("btn-secondary");
        botonAbrir.setOnAction(e -> abrirImagen(stage));

        Button botonOriginal = new Button("Mantener para ver Original");
        botonOriginal.getStyleClass().add("btn-toggle-original");
        botonOriginal.setOnMousePressed(e -> activarVistaOriginal(botonOriginal, true));
        botonOriginal.setOnMouseReleased(e -> activarVistaOriginal(botonOriginal, false));
        botonOriginal.setOnMouseExited(e -> {
            if (verOriginal && !e.isPrimaryButtonDown()) {
                activarVistaOriginal(botonOriginal, false);
            }
        });

        Button botonExportar = new Button("Exportar Resultado");
        botonExportar.getStyleClass().add("btn-primary");
        botonExportar.setOnAction(e -> exportarImagen(stage));

        HBox barraAcciones = new HBox(10, botonAbrir, botonOriginal, botonExportar);
        barraAcciones.setAlignment(Pos.CENTER_RIGHT);

        HBox barraSuperior = new HBox(16, bloqueMarca, espaciador, barraAcciones);
        barraSuperior.getStyleClass().add("top-bar");
        barraSuperior.setAlignment(Pos.CENTER_LEFT);
        return barraSuperior;
    }

    private StackPane crearAreaLienzo() {
        visorImagen = new ImageView();
        visorImagen.setPreserveRatio(true);
        visorImagen.setSmooth(true);

        StackPane marcoImagen = new StackPane(visorImagen);
        marcoImagen.getStyleClass().add("canvas-frame");
        marcoImagen.setMinSize(320, 240);

        visorImagen.fitWidthProperty().bind(marcoImagen.widthProperty().subtract(36));
        visorImagen.fitHeightProperty().bind(marcoImagen.heightProperty().subtract(36));

        pillOriginal = new Label("Vista Original");
        pillOriginal.getStyleClass().add("original-pill");
        pillOriginal.setVisible(false);
        pillOriginal.setManaged(false);
        StackPane.setAlignment(pillOriginal, Pos.TOP_LEFT);
        StackPane.setMargin(pillOriginal, new Insets(18));

        etiquetaDimensiones = new Label();
        etiquetaDimensiones.getStyleClass().add("canvas-meta");
        StackPane.setAlignment(etiquetaDimensiones, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(etiquetaDimensiones, new Insets(16));

        marcoImagen.getChildren().addAll(pillOriginal, etiquetaDimensiones);

        StackPane areaCentral = new StackPane(marcoImagen);
        areaCentral.getStyleClass().add("canvas-area");
        areaCentral.setPadding(new Insets(20, 16, 20, 20));
        return areaCentral;
    }

    private VBox crearPanelCapas() {
        Label tituloPanel = new Label("Capas de Revelado");
        tituloPanel.getStyleClass().add("panel-title");

        Label subtituloPanel = new Label("El orden superior se procesa primero en la cadena");
        subtituloPanel.getStyleClass().add("panel-subtitle");
        subtituloPanel.setWrapText(true);

        VBox cabeceraPanel = new VBox(4, tituloPanel, subtituloPanel);
        cabeceraPanel.setPadding(new Insets(18, 18, 12, 18));

        contenedorCapas = new VBox(12);
        contenedorCapas.setPadding(new Insets(4, 16, 18, 16));

        ScrollPane scroll = new ScrollPane(contenedorCapas);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("layers-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox panelDerecho = new VBox(cabeceraPanel, scroll);
        panelDerecho.getStyleClass().add("side-panel");
        panelDerecho.setPrefWidth(375);
        panelDerecho.setMinWidth(350);
        panelDerecho.setMaxWidth(400);

        VBox contenedorExterno = new VBox(panelDerecho);
        contenedorExterno.setPadding(new Insets(20, 20, 20, 4));
        VBox.setVgrow(panelDerecho, Priority.ALWAYS);
        return contenedorExterno;
    }

    private void activarVistaOriginal(Button boton, boolean activa) {
        if (this.verOriginal == activa) {
            return;
        }
        this.verOriginal = activa;
        if (activa) {
            if (!boton.getStyleClass().contains("btn-toggle-original-active")) {
                boton.getStyleClass().add("btn-toggle-original-active");
            }
        } else {
            boton.getStyleClass().remove("btn-toggle-original-active");
        }
        pillOriginal.setVisible(activa);
        pillOriginal.setManaged(activa);
        renderizarInmediato();
    }

    private void reconstruirTarjetasCapas() {
        tarjetas.clear();
        contenedorCapas.getChildren().clear();

        List<CapaFiltroHandler> capas = pipeline.getCapasEditables();
        int total = capas.size();

        for (int i = 0; i < total; i++) {
            final int indice = i;
            CapaFiltroHandler capa = capas.get(i);
            TarjetaCapa tarjeta = new TarjetaCapa(
                    capa,
                    indice,
                    total,
                    () -> {
                        actualizarEstadoCapasAnuladas();
                        programarRender();
                    },
                    () -> {
                        if (pipeline.moverCapaArriba(indice)) {
                            reconstruirTarjetasCapas();
                            renderizarInmediato();
                        }
                    },
                    () -> {
                        if (pipeline.moverCapaAbajo(indice)) {
                            reconstruirTarjetasCapas();
                            renderizarInmediato();
                        }
                    }
            );
            tarjetas.add(tarjeta);
            contenedorCapas.getChildren().add(tarjeta);
        }

        actualizarEstadoCapasAnuladas();
    }

    private void actualizarEstadoCapasAnuladas() {
        int indiceCorte = pipeline.getIndicePrimerCortocircuitoActivo();
        for (int i = 0; i < tarjetas.size(); i++) {
            boolean anulada = indiceCorte >= 0 && i > indiceCorte;
            tarjetas.get(i).setAnulada(anulada);
        }
    }

    private void programarRender() {
        debounceRender.playFromStart();
    }

    private void renderizarInmediato() {
        if (imagenOriginal == null) {
            return;
        }
        imagenResultado = pipeline.ejecutar(imagenOriginal, verOriginal);
        visorImagen.setImage(imagenResultado);
        int ancho = (int) Math.round(imagenResultado.getWidth());
        int alto = (int) Math.round(imagenResultado.getHeight());
        etiquetaDimensiones.setText(ancho + " × " + alto + " px");
    }

    private void abrirImagen(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Abrir imagen para revelar");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imágenes (PNG, JPG)", "*.png", "*.jpg", "*.jpeg")
        );

        File archivo = chooser.showOpenDialog(stage);
        if (archivo == null) {
            return;
        }

        Path ruta = archivo.toPath();
        try {
            BufferedImage buffered = ImageIO.read(Files.newInputStream(ruta));
            if (buffered == null) {
                mostrarError("Formato no compatible", "No se pudo leer la imagen seleccionada.");
                return;
            }
            WritableImage fxImage = SwingFXUtils.toFXImage(buffered, null);
            this.imagenOriginal = PeticionRevelado.copiarImagen(fxImage);
            renderizarInmediato();
        } catch (IOException ex) {
            mostrarError("Error al abrir la imagen", "No se pudo cargar el archivo: " + ex.getMessage());
        }
    }

    private void exportarImagen(Stage stage) {
        WritableImage imagenAExportar = verOriginal ? imagenOriginal : imagenResultado;
        if (imagenAExportar == null) {
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Exportar fotografía revelada");
        chooser.setInitialFileName("revelado-lumina.png");
        FileChooser.ExtensionFilter filtroPng = new FileChooser.ExtensionFilter("Imagen PNG (*.png)", "*.png");
        FileChooser.ExtensionFilter filtroJpg = new FileChooser.ExtensionFilter("Imagen JPEG (*.jpg)", "*.jpg", "*.jpeg");
        chooser.getExtensionFilters().addAll(filtroPng, filtroJpg);

        File destino = chooser.showSaveDialog(stage);
        if (destino == null) {
            return;
        }

        String nombreArchivo = destino.getName().toLowerCase(Locale.ROOT);
        boolean esJpg = nombreArchivo.endsWith(".jpg") || nombreArchivo.endsWith(".jpeg")
                || chooser.getSelectedExtensionFilter() == filtroJpg;

        String formato = esJpg ? "jpg" : "png";
        Path ruta = asegurarExtension(destino.toPath(), esJpg);

        try {
            BufferedImage buffered = SwingFXUtils.fromFXImage(imagenAExportar, null);
            if (esJpg) {
                // Convertir a RGB sin canal alfa para evitar tintes erróneos al codificar JPEG
                BufferedImage rgb = new BufferedImage(
                        buffered.getWidth(),
                        buffered.getHeight(),
                        BufferedImage.TYPE_INT_RGB
                );
                Graphics2D g2d = rgb.createGraphics();
                g2d.setColor(java.awt.Color.WHITE);
                g2d.fillRect(0, 0, rgb.getWidth(), rgb.getHeight());
                g2d.drawImage(buffered, 0, 0, null);
                g2d.dispose();
                buffered = rgb;
            }
            ImageIO.write(buffered, formato, ruta.toFile());
        } catch (IOException ex) {
            mostrarError("Error al exportar", "No se pudo guardar el archivo: " + ex.getMessage());
        }
    }

    private static Path asegurarExtension(Path ruta, boolean esJpg) {
        String nombre = ruta.getFileName().toString().toLowerCase(Locale.ROOT);
        if (esJpg && !nombre.endsWith(".jpg") && !nombre.endsWith(".jpeg")) {
            return ruta.resolveSibling(ruta.getFileName().toString() + ".jpg");
        }
        if (!esJpg && !nombre.endsWith(".png")) {
            return ruta.resolveSibling(ruta.getFileName().toString() + ".png");
        }
        return ruta;
    }

    private void mostrarError(String cabecera, String detalle) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Lumina Studio");
        alerta.setHeaderText(cabecera);
        alerta.setContentText(detalle);
        alerta.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
