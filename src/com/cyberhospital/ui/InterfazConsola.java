package com.cyberhospital.ui;

import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.logica.AccionJugador;
import com.cyberhospital.logica.EstadoJuego;
import com.cyberhospital.logica.MotorJuego;
import com.cyberhospital.logica.OpcionesDespacho;
import com.cyberhospital.logica.ResultadoAccion;

import java.io.PrintStream;
import java.util.Scanner;
import java.util.function.Function;

public class InterfazConsola implements VistaJuego {
    protected final Scanner entrada;
    protected final PrintStream salida;
    protected final RenderizadorMatriz renderizador;
    protected final HUDEmergencias hud;

    public InterfazConsola() {
        this(new Scanner(System.in), System.out);
    }

    public InterfazConsola(Scanner entrada, PrintStream salida) {
        this.entrada = entrada;
        this.salida = salida;
        this.renderizador = new RenderizadorMatriz(salida);
        this.hud = new HUDEmergencias(salida);
    }

    public void iniciar() {
        salida.println(HUDEmergencias.CIAN + "=== CYBERHOSPITAL ===" + HUDEmergencias.RESET);
        salida.println("Teclas: Q/E ciclar emergencias · S/N responder diagnóstico · U deshacer · ENTER confirmar");
        new MotorJuego(this).iniciar();
    }

    // ───────────── Pantalla ─────────────

    public void mostrarTablero(EstadoJuego estado) {
        RenderizadorMatriz.limpiarPantalla(salida);
        salida.println(HUDEmergencias.CIAN + "══ TURNO " + estado.turnoActual()
                + " · Jornada " + estado.jornada()
                + " · Médico activo: " + estado.medicoActivo() + " ══" + HUDEmergencias.RESET);
        renderizador.render(estado.planoPiso());
        salida.println("Ambulancias: " + estado.ambulanciasDisponibles()
                + " · Triaje: " + estado.pacientesEnTriaje() + "/" + estado.capacidadTriaje()
                + " · Stock Nanobots: " + estado.stockNanobots()
                + " · Stock Suero: " + estado.stockSuero());
        hud.render(estado);
    }

    public void mostrarFase(String titulo) {
        salida.println(HUDEmergencias.CIAN + "── " + titulo + " ──" + HUDEmergencias.RESET);
    }

    public void mostrarMensaje(String texto) {
        salida.println("  " + texto);
    }

    public void mostrarAlerta(CyberHospitalException e, String colorANSI) {
        hud.mostrarAlerta(e, colorANSI);
    }

    public void mostrarEvaluacion(double tasa, int llegados, int muertos) {
        String color = tasa >= MotorJuego.UMBRAL_MINIMO ? HUDEmergencias.VERDE : HUDEmergencias.ROJO;
        salida.println("  Supervivencia: " + color + String.format("%.0f%%", tasa * 100) + HUDEmergencias.RESET
                + " (llegados " + llegados + ", fallecidos " + muertos + "; mínimo "
                + (int) (MotorJuego.UMBRAL_MINIMO * 100) + "%)");
    }

    public void mostrarGameOver(double tasa, int llegados, int muertos, int turnos) {
        salida.println(HUDEmergencias.ROJO + "╔════════ GAME OVER ════════╗" + HUDEmergencias.RESET);
        salida.println("  Turnos jugados: " + turnos);
        salida.println("  Pacientes llegados: " + llegados + " · fallecidos: " + muertos);
        salida.println("  Tasa final de supervivencia: " + String.format("%.0f%%", tasa * 100));
    }

    // ───────────── Entrada del jugador ─────────────

    protected String leer() {
        if (!entrada.hasNextLine()) {
            throw new EntradaFinalizadaException();
        }
        return entrada.nextLine().trim().toUpperCase();
    }

    public void esperarInicioTurno(int turno) {
        while (true) {
            salida.print("ENTER para iniciar el turno " + turno + "... ");
            salida.flush();
            if (leer().isEmpty()) {
                return;
            }
            salida.println("  Pulsa ENTER para iniciar el turno.");
        }
    }

    public void pausar(String mensaje) {
        salida.print(mensaje + " ");
        salida.flush();
        leer();
    }

    public AccionJugador confirmarDespacho(OpcionesDespacho opciones) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < opciones.ruta().size(); i++) {
            sb.append(i == 0 ? "" : " → ").append(opciones.ruta().get(i));
        }
        salida.println("  Ruta más rápida (Dijkstra): " + sb);
        salida.println("  Paciente: " + opciones.paciente() + " · Accidente: " + opciones.distrito());
        salida.println("  Tiempo: " + opciones.minutos() + " min (" + opciones.turnos()
                + " turno(s)) · Ambulancias libres: " + opciones.ambulanciasDisponibles());
        String opcion = leerOpcion("  ¿Despachar ahora? [ENTER/S = sí, N = esperar]: ", "", "S", "N");
        return new AccionJugador.ConfirmarDespacho(opcion.isEmpty() || opcion.equals("S"));
    }

    public AccionJugador decidirAtencion(int enFila) {
        salida.print("  Hay " + enFila + " paciente(s) en triaje. ");
        String opcion = leerOpcion("¿Diagnosticar al siguiente? [ENTER/S = sí, N = no]: ", "", "S", "N");
        return new AccionJugador.DecidirAtencion(opcion.isEmpty() || opcion.equals("S"));
    }

    public void recorrerDiagnostico(EstadoJuego estado,
                                    Function<AccionJugador, ResultadoAccion> enviarAccion) {
        salida.println("  Diagnosticando a " + estado.pacienteEnDiagnostico().nombre() + ". Síntomas:");
        for (String sintoma : estado.pacienteEnDiagnostico().sintomas()) {
            salida.println("    - " + sintoma);
        }
        while (!estado.diagnosticoCompleto()) {
            salida.print("  " + estado.preguntaDiagnostico() + " [S/N, U = deshacer]: ");
            salida.flush();
            String respuesta = leer();
            AccionJugador accion;
            if (respuesta.equals("S")) {
                accion = new AccionJugador.ResponderDiagnostico(true);
            } else if (respuesta.equals("N")) {
                accion = new AccionJugador.ResponderDiagnostico(false);
            } else if (respuesta.equals("U")) {
                accion = new AccionJugador.DeshacerDiagnostico();
            } else {
                salida.println("  Responde S, N o U.");
                continue;
            }
            ResultadoAccion resultado = enviarAccion.apply(accion);
            estado = resultado.estado();
            if (!resultado.aceptada()) {
                salida.println("  " + resultado.mensaje());
            }
        }
    }

    public AccionJugador decidirIntentarFinalizar() {
        return new AccionJugador.IntentarFinalizarCirugia(
                leerOpcion("  [ENTER] seguir · [F] intentar finalizar la cirugía ahora: ", "", "F").equals("F"));
    }

    /** Mientras el jugador no cierre el turno puede ciclar el carrusel (Q/E) y revisar el historial (A/D). */
    @Override
    public void controlGlobal(EstadoJuego estado,
                              Function<AccionJugador, ResultadoAccion> enviarAccion) {
        while (true) {
            hud.render(estado);
            EstadoJuego.PacienteResumen foco = estado.emergenciaEnFoco();
            if (foco != null) {
                salida.println("  Historial: " + (foco.historialActual() == null
                        ? "(vacío)" : foco.historialActual() + " (turno " + foco.turnoHistorialActual() + ")"));
            }
            salida.print("  [Q/E] ciclar · [A/D] historial atrás/adelante · [ENTER] cerrar turno: ");
            salida.flush();
            String tecla = leer();
            AccionJugador accion;
            if (tecla.equals("Q")) {
                accion = new AccionJugador.CiclarEmergencias(-1);
            } else if (tecla.equals("E")) {
                accion = new AccionJugador.CiclarEmergencias(1);
            } else if ((tecla.equals("A") || tecla.equals("D")) && foco != null) {
                accion = new AccionJugador.NavegarHistorial(foco.id(), tecla.equals("A") ? -1 : 1);
            } else if (tecla.isEmpty()) {
                ResultadoAccion cierre = enviarAccion.apply(new AccionJugador.CerrarTurno());
                if (cierre.aceptada()) {
                    return;
                }
                salida.println("  " + cierre.mensaje());
                estado = cierre.estado();
                continue;
            } else {
                salida.println("  Tecla no válida.");
                continue;
            }
            ResultadoAccion resultado = enviarAccion.apply(accion);
            estado = resultado.estado();
            if (!resultado.aceptada()) {
                salida.println("  " + resultado.mensaje());
            }
        }
    }

    private String leerOpcion(String prompt, String... opciones) {
        while (true) {
            salida.print(prompt);
            salida.flush();
            String opcion = leer();
            for (String valida : opciones) {
                if (opcion.equals(valida)) {
                    return opcion;
                }
            }
            salida.println("  Opción no válida. Inténtalo de nuevo.");
        }
    }
}
