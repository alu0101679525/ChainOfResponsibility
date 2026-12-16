package com.luminastudio.ui;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

/**
 * Punto de entrada principal de Lumina Studio.
 */
public class LuminaStudioApp extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Lumina Studio");
        stage.setScene(new Scene(new StackPane(), 1280, 800));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
