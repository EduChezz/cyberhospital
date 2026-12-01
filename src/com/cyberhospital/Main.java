package com.cyberhospital;

import com.cyberhospital.logica.MotorJuego;
import com.cyberhospital.ui.EntradaFinalizadaException;
import com.cyberhospital.ui.InterfazConsola;
import com.cyberhospital.web.ServidorWeb;
import com.cyberhospital.web.VistaWeb;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.concurrent.CountDownLatch;

public class Main {
    public static void main(String[] args) throws IOException, InterruptedException {
        if (args.length == 0) {
            iniciarWeb();
            return;
        }
        if (args.length == 1 && "--consola".equals(args[0])) {
            iniciarConsola();
            return;
        }
        throw new IllegalArgumentException("Uso: CyberHospital [--consola]");
    }

    private static void iniciarConsola() {
        try {
            new InterfazConsola().iniciar();
        } catch (EntradaFinalizadaException e) {
            System.out.println("\nPartida interrumpida: se cerró la entrada. No cuenta como GAME OVER.");
        }
    }

    private static void iniciarWeb() throws IOException, InterruptedException {
        VistaWeb vista = new VistaWeb();
        ServidorWeb servidor = new ServidorWeb(vista);
        servidor.iniciar();
        Runtime.getRuntime().addShutdownHook(new Thread(servidor::close, "cyberhospital-web-shutdown"));

        MotorJuego motorJuego = new MotorJuego(vista);
        vista.mostrarTablero(motorJuego.obtenerEstado());
        Thread motor = new Thread(() -> {
            try {
                motorJuego.iniciar();
            } catch (RuntimeException causa) {
                causa.printStackTrace(System.err);
                vista.informarFallo(causa);
            }
        }, "cyberhospital-game-engine");
        motor.setDaemon(true);
        motor.start();

        String url = "http://127.0.0.1:" + ServidorWeb.PORT + "/";
        System.out.println("CyberHospital está disponible en " + url);
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (IOException | UnsupportedOperationException causa) {
            System.err.println("No se pudo abrir el navegador automáticamente: " + causa.getMessage());
        }
        new CountDownLatch(1).await();
    }
}
