package com.cyberhospital.ui;

import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.logica.AccionJugador;
import com.cyberhospital.logica.EstadoJuego;
import com.cyberhospital.logica.OpcionesDespacho;
import com.cyberhospital.logica.ResultadoAccion;

import java.util.function.Function;

public interface VistaJuego {
    void esperarInicioTurno(int turno);

    void mostrarTablero(EstadoJuego estado);

    default void actualizarSnapshot(EstadoJuego estado) {
    }

    void mostrarFase(String titulo);

    void mostrarMensaje(String texto);

    void mostrarAlerta(CyberHospitalException e, String colorANSI);

    void mostrarEvaluacion(double tasa, int llegados, int muertos);

    void mostrarGameOver(double tasa, int llegados, int muertos, int turnos);

    void pausar(String mensaje);

    AccionJugador confirmarDespacho(OpcionesDespacho opciones);

    AccionJugador decidirAtencion(int enFila);

    void recorrerDiagnostico(EstadoJuego estado,
                             Function<AccionJugador, ResultadoAccion> enviarAccion);

    AccionJugador decidirIntentarFinalizar();

    void controlGlobal(EstadoJuego estado,
                       Function<AccionJugador, ResultadoAccion> enviarAccion);
}
