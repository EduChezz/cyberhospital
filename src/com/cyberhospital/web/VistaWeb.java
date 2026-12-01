package com.cyberhospital.web;

import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.logica.AccionJugador;
import com.cyberhospital.logica.EstadoJuego;
import com.cyberhospital.logica.OpcionesDespacho;
import com.cyberhospital.logica.ResultadoAccion;
import com.cyberhospital.ui.VistaJuego;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.function.Function;

public final class VistaWeb implements VistaJuego {
    private record Entrada(AccionJugador accion, boolean continuar) {
    }

    private final BlockingQueue<Entrada> entradas = new ArrayBlockingQueue<>(1);
    private final List<String> eventos = new ArrayList<>();

    private EstadoJuego estado;
    private String fase = "LISTO";
    private String prompt = "START_TURN";
    private String mensaje = "Partida lista.";
    private String alerta = "";
    private OpcionesDespacho despacho;
    private int pacientesEnTriaje;
    private String error;

    public synchronized EstadoWeb obtenerEstado() {
        return new EstadoWeb(estado, fase, prompt, mensaje, alerta, despacho, pacientesEnTriaje, eventos, error);
    }

    public synchronized String promptActual() {
        return prompt;
    }

    public synchronized void informarFallo(Throwable causa) {
        error = causa.getMessage() == null ? causa.getClass().getSimpleName() : causa.getMessage();
        mensaje = "No se pudo continuar la partida: " + error;
        prompt = "ERROR";
        registrarEvento(mensaje);
    }

    public boolean enviarAccion(AccionJugador accion) {
        if (accion == null) {
            throw new IllegalArgumentException("La acción es obligatoria.");
        }
        synchronized (this) {
            validarAccion(accion);
        }
        return entradas.offer(new Entrada(accion, false));
    }

    public synchronized boolean continuarPartida() {
        if (!"START_TURN".equals(prompt) && !"PAUSE".equals(prompt)) {
            throw new IllegalArgumentException("La partida no está esperando continuar.");
        }
        return entradas.offer(new Entrada(null, true));
    }

    private void validarAccion(AccionJugador accion) {
        boolean permitida = switch (prompt) {
            case "DISPATCH" -> accion instanceof AccionJugador.ConfirmarDespacho;
            case "TRIAGE" -> accion instanceof AccionJugador.DecidirAtencion;
            case "DIAGNOSIS" -> accion instanceof AccionJugador.ResponderDiagnostico
                    || accion instanceof AccionJugador.DeshacerDiagnostico;
            case "SURGERY" -> accion instanceof AccionJugador.IntentarFinalizarCirugia;
            case "CONTROL" -> accion instanceof AccionJugador.CiclarEmergencias
                    || accion instanceof AccionJugador.NavegarHistorial
                    || accion instanceof AccionJugador.CerrarTurno;
            default -> false;
        };
        if (!permitida) {
            throw new IllegalArgumentException("Esa acción no corresponde a la fase actual.");
        }
    }

    private AccionJugador esperarAccion(String nuevoPrompt, String nuevoMensaje, OpcionesDespacho opciones) {
        synchronized (this) {
            prompt = nuevoPrompt;
            mensaje = nuevoMensaje;
            despacho = opciones;
        }
        try {
            Entrada entrada = entradas.take();
            if (entrada.continuar() || entrada.accion() == null) {
                throw new IllegalStateException("Se esperaba una acción del jugador.");
            }
            synchronized (this) {
                prompt = "PROCESSING";
                despacho = null;
                alerta = "";
            }
            return entrada.accion();
        } catch (InterruptedException causa) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la espera de una acción del jugador.", causa);
        }
    }

    private void esperarContinuacion(String nuevoPrompt, String nuevoMensaje) {
        synchronized (this) {
            prompt = nuevoPrompt;
            mensaje = nuevoMensaje;
            despacho = null;
        }
        try {
            Entrada entrada = entradas.take();
            if (!entrada.continuar()) {
                throw new IllegalStateException("Se esperaba la confirmación para continuar.");
            }
            synchronized (this) {
                prompt = "PROCESSING";
                alerta = "";
            }
        } catch (InterruptedException causa) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la espera del jugador.", causa);
        }
    }

    @Override
    public synchronized void actualizarSnapshot(EstadoJuego nuevoEstado) {
        estado = nuevoEstado;
        pacientesEnTriaje = nuevoEstado.pacientesEnTriaje();
    }

    private synchronized void registrarEvento(String texto) {
        eventos.add(0, texto);
        if (eventos.size() > 12) {
            eventos.remove(eventos.size() - 1);
        }
    }

    @Override
    public void esperarInicioTurno(int turno) {
        esperarContinuacion("START_TURN", "Revisa el estado del hospital y comienza el turno " + turno + ".");
    }

    @Override
    public void mostrarTablero(EstadoJuego estado) {
        actualizarSnapshot(estado);
    }

    @Override
    public synchronized void mostrarFase(String titulo) {
        fase = titulo;
        alerta = "";
    }

    @Override
    public synchronized void mostrarMensaje(String texto) {
        mensaje = texto;
        registrarEvento(texto);
    }

    @Override
    public synchronized void mostrarAlerta(CyberHospitalException excepcion, String colorANSI) {
        alerta = excepcion.getMessage();
        mensaje = excepcion.getMessage();
        registrarEvento("ALERTA: " + excepcion.getMessage());
    }

    @Override
    public synchronized void mostrarEvaluacion(double tasa, int llegados, int muertos) {
        mensaje = String.format("Evaluación del turno: supervivencia %.0f%% · llegados %d · fallecidos %d.",
                tasa * 100, llegados, muertos);
        registrarEvento(mensaje);
    }

    @Override
    public synchronized void mostrarGameOver(double tasa, int llegados, int muertos, int turnos) {
        mensaje = String.format("GAME OVER · %d turnos · %d pacientes llegados · %d fallecidos · supervivencia final %.0f%%.",
                turnos, llegados, muertos, tasa * 100);
        prompt = "GAME_OVER";
        registrarEvento(mensaje);
    }

    @Override
    public void pausar(String texto) {
        esperarContinuacion("PAUSE", texto);
    }

    @Override
    public AccionJugador confirmarDespacho(OpcionesDespacho opciones) {
        return esperarAccion("DISPATCH",
                String.format("Paciente: %s · accidente: %s · ruta: %s · %d min / %d turno(s) · ambulancias: %d",
                        opciones.paciente(), opciones.distrito(), String.join(" → ", opciones.ruta()),
                        opciones.minutos(), opciones.turnos(), opciones.ambulanciasDisponibles()),
                opciones);
    }

    @Override
    public AccionJugador decidirAtencion(int enFila) {
        return esperarAccion("TRIAGE", "Hay " + enFila + " paciente(s) en triaje. ¿Atender al siguiente?",
                null);
    }

    @Override
    public void recorrerDiagnostico(EstadoJuego estado,
                                    Function<AccionJugador, ResultadoAccion> enviarAccion) {
        while (!estado.diagnosticoCompleto()) {
            EstadoJuego.PacienteResumen paciente = estado.pacienteEnDiagnostico();
            if (paciente == null || estado.preguntaDiagnostico() == null) {
                throw new IllegalStateException("El motor no proporcionó una pregunta de diagnóstico válida.");
            }
            AccionJugador accion = esperarAccion("DIAGNOSIS",
                    paciente.nombre() + " · " + String.join(" · ", paciente.sintomas())
                            + " · " + estado.preguntaDiagnostico(),
                    null);
            ResultadoAccion resultado = enviarAccion.apply(accion);
            estado = resultado.estado();
            actualizarSnapshot(estado);
            if (!resultado.aceptada()) {
                mostrarMensaje(resultado.mensaje());
            }
        }
    }

    @Override
    public AccionJugador decidirIntentarFinalizar() {
        return esperarAccion("SURGERY", "La cirugía sigue en curso. ¿Intentar finalizarla ahora?",
                null);
    }

    @Override
    public void controlGlobal(EstadoJuego estado,
                             Function<AccionJugador, ResultadoAccion> enviarAccion) {
        while (true) {
            actualizarSnapshot(estado);
            AccionJugador accion = esperarAccion("CONTROL",
                    estado.emergenciaEnFoco() == null
                            ? "Sin emergencias en foco · revisa el hospital o cierra el turno."
                            : "En foco: " + estado.emergenciaEnFoco().nombre()
                                    + " · revisa el hospital o cierra el turno.",
                    null);
            ResultadoAccion resultado = enviarAccion.apply(accion);
            estado = resultado.estado();
            actualizarSnapshot(estado);
            if (!resultado.aceptada()) {
                mostrarMensaje(resultado.mensaje());
                continue;
            }
            if (accion instanceof AccionJugador.CerrarTurno) {
                return;
            }
        }
    }
}
