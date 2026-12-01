package com.cyberhospital.ui;

import com.cyberhospital.estructuras.lineales.ColaTriaje;
import com.cyberhospital.estructuras.listas.CarruselEmergencias;
import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.logica.EstadoJuego;
import com.cyberhospital.modelos.personas.Paciente;

import java.io.PrintStream;

public class HUDEmergencias {
    public static final String RESET = "\u001B[0m";
    public static final String ROJO = "\u001B[31m";
    public static final String VERDE = "\u001B[32m";
    public static final String AMARILLO = "\u001B[33m";
    public static final String NARANJA = "\u001B[35m";
    public static final String CIAN = "\u001B[36m";

    private static final int ANCHO = 32;

    private final PrintStream out;

    public HUDEmergencias(PrintStream out) {
        this.out = out;
    }

    public void render(CarruselEmergencias carrusel) {
        render(carrusel, null);
    }

    public void render(CarruselEmergencias carrusel, ColaTriaje colaTriaje) {
        Paciente p = carrusel.getFoco();
        if (p == null) {
            renderDatos(null, 0, 0, 0, -1, 0, 0);
            return;
        }
        renderDatos(
                p.getNombre(),
                p.getNivelGravedad(),
                carrusel.getPosicionFoco(),
                carrusel.getTamanio(),
                colaTriaje == null ? -1 : colaTriaje.tiempoDe(p),
                p.getTiempoVidaRestante(),
                p.getTurnosCongelado()
        );
    }

    public void render(EstadoJuego estado) {
        EstadoJuego.PacienteResumen p = estado.emergenciaEnFoco();
        if (p == null) {
            renderDatos(null, 0, 0, 0, -1, 0, 0);
            return;
        }
        renderDatos(
                p.nombre(),
                p.gravedad(),
                estado.posicionEmergenciaEnFoco(),
                estado.emergenciasActivas(),
                p.turnosEspera(),
                p.vidaRestante(),
                p.turnosCongelado()
        );
    }

    private void renderDatos(String nombre, int gravedad, int posicion, int total,
                             int espera, int vidaRestante, int congelado) {
        out.println(CIAN + "╔" + "═".repeat(ANCHO) + "╗" + RESET);
        if (nombre == null) {
            fila("  Sin emergencias activas", "  Sin emergencias activas");
        } else {
            String cab = "  [◄ Q]  EMERGENCIA " + posicion + "/" + total + "  [E ►]";
            fila(cab, cab);
            String paciente = "  Paciente: " + nombre;
            fila(paciente, paciente);
            String barra = "█".repeat(gravedad) + "░".repeat(10 - gravedad);
            String color = gravedad >= 7 ? ROJO : (gravedad >= 4 ? AMARILLO : VERDE);
            String visible = "  Gravedad: " + barra + " " + gravedad + "/10";
            fila(visible, "  Gravedad: " + color + barra + RESET + " " + gravedad + "/10");
            String linea = "  Espera:   " + (espera < 0 ? "no está en triaje" : espera + " turnos");
            fila(linea, linea);
            String vida = "  Vida:     " + vidaRestante + " turnos"
                    + (congelado > 0 ? " (congelado " + congelado + ")" : "");
            fila(vida, vida);
        }
        out.println(CIAN + "╚" + "═".repeat(ANCHO) + "╝" + RESET);
    }

    public void mostrarAlerta(CyberHospitalException e, String colorANSI) {
        out.println(colorANSI + e.getMessage() + RESET);
    }

    private void fila(String visible, String coloreado) {
        int relleno = Math.max(0, ANCHO - visible.length());
        out.println(CIAN + "║" + RESET + coloreado + " ".repeat(relleno) + CIAN + "║" + RESET);
    }
}
