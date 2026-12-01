package com.cyberhospital.ui.javafx;

import javafx.application.Application;
import javafx.stage.Stage;

public final class CyberHospitalFxApp extends Application {
    private JavaFxVista vista;

    @Override
    public void start(Stage stage) {
        vista = new JavaFxVista(stage);
        vista.mostrar();
        stage.setOnCloseRequest(event -> vista.cerrar());
        vista.iniciarPartida();
    }

    @Override
    public void stop() {
        if (vista != null) {
            vista.cerrar();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
