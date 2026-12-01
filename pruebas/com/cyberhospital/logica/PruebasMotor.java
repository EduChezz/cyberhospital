package com.cyberhospital.logica;

import com.cyberhospital.estructuras.grafos.VerticeDistrito;
import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.modelos.personas.Paciente;
import com.cyberhospital.ui.VistaJuego;

import java.util.List;
import java.util.Random;
import java.util.function.Function;

public final class PruebasMotor {
    private PruebasMotor() {
    }

    public static void ejecutar() {
        VistaJuego vista = new VistaSinInteraccion();
        MotorJuego motor = new MotorJuego(vista, new Random(7));
        VerticeDistrito zonaIndustrial = motor.getGrafoCiudad().buscar("ZI");
        ResultadoAccion sinDiagnostico = motor.aplicarAccion(new AccionJugador.ResponderDiagnostico(true));
        comprobar(!sinDiagnostico.aceptada() && sinDiagnostico.estado().turnoActual() == 0,
                "el motor rechaza comandos de diagnóstico fuera de contexto");
        ResultadoAccion sinEmergencias = motor.aplicarAccion(new AccionJugador.CiclarEmergencias(1));
        comprobar(!sinEmergencias.aceptada() && sinEmergencias.estado().emergenciasActivas() == 0,
                "el motor rechaza navegar un carrusel vacío");
        comprobar(!motor.aplicarAccion(new AccionJugador.CerrarTurno()).aceptada(),
                "el motor no permite cerrar un turno fuera de la fase de control");

        for (int i = 0; i < 3; i++) {
            motor.recibirPaciente(paciente("Admitido " + i), zonaIndustrial);
        }
        EstadoJuego snapshotPacientes = motor.obtenerEstado();
        boolean coleccionProtegida = false;
        try {
            snapshotPacientes.pacientesActivos().get(0).sintomas().clear();
        } catch (UnsupportedOperationException e) {
            coleccionProtegida = true;
        }
        comprobar(coleccionProtegida, "los resúmenes no exponen listas de síntomas modificables");
        String focoAnterior = motor.obtenerEstado().emergenciaEnFoco().id();
        ResultadoAccion cambioFoco = motor.aplicarAccion(new AccionJugador.CiclarEmergencias(-1));
        comprobar(cambioFoco.aceptada()
                        && !cambioFoco.estado().emergenciaEnFoco().id().equals(focoAnterior),
                "la acción de carrusel cambia el foco desde el motor");
        comprobar(!motor.aplicarAccion(new AccionJugador.NavegarHistorial("desconocido", -1)).aceptada(),
                "el motor rechaza navegar el historial de un paciente inexistente");
        EstadoJuego.PacienteResumen foco = cambioFoco.estado().emergenciaEnFoco();
        ResultadoAccion navegarHistorial = motor.aplicarAccion(
                new AccionJugador.NavegarHistorial(foco.id(), -1));
        comprobar(navegarHistorial.aceptada()
                        && navegarHistorial.estado().pacientesActivos().stream()
                                .filter(resumen -> resumen.id().equals(foco.id()))
                                .anyMatch(resumen -> "Llegada por ambulancia".equals(resumen.historialActual())),
                "el motor procesa navegación de historial por ID");
        Paciente derivado = paciente("Derivado");
        motor.recibirPaciente(derivado, zonaIndustrial);

        EstadoJuego estadoConDerivacion = motor.obtenerEstado();
        comprobar(estadoConDerivacion.pacientesEnTriaje() == 3, "la derivación no ocupa triaje");
        comprobar(estadoConDerivacion.pacientesLlegados() == 3, "la derivación no altera pacientes llegados");
        comprobar(estadoConDerivacion.pacientesActivos().size() == 3,
                "la derivación no queda activa en este hospital");
        comprobar(estadoConDerivacion.pacientesDerivados().size() == 1, "la derivación queda registrada");
        comprobar("Clínica Aliada".equals(estadoConDerivacion.pacientesDerivados().get(0).hospitalDestino()),
                "se elige un hospital distinto del que está lleno");

        motor.getGrafoCiudad().quitarVertice("CA");
        Paciente pendiente = paciente("Pendiente");
        motor.recibirPaciente(pendiente, zonaIndustrial);
        comprobar(motor.obtenerEstado().pacientesPendientesRecepcion() == 1,
                "si no hay alternativa, el paciente permanece pendiente");
        comprobar(motor.obtenerEstado().pacientesLlegados() == 4
                        && motor.obtenerEstado().pacientesActivos().stream()
                                .anyMatch(resumen -> resumen.id().equals(pendiente.getId())),
                "el paciente sin derivación permanece bajo atención y cuenta en las estadísticas");

        motor.getColaTriaje().dequeue();
        motor.ejecutarTurno();
        comprobar(motor.obtenerEstado().pacientesPendientesRecepcion() == 0,
                "el pendiente se procesa cuando se libera una plaza");
        comprobar(motor.obtenerEstado().pacientesLlegados() == 4
                        && motor.obtenerEstado().pacientesEnTriaje() == 3,
                "el paciente se admite al liberar capacidad");

        MotorJuego motorSinRuta = new MotorJuego(vista, new Random(11));
        VerticeDistrito zonaSinRuta = motorSinRuta.getGrafoCiudad().buscar("ZI");
        for (int i = 0; i < 3; i++) {
            motorSinRuta.recibirPaciente(paciente("En fila " + i), zonaSinRuta);
        }
        motorSinRuta.getGrafoCiudad().quitarVertice("CA");
        Paciente pacienteEnEspera = new Paciente("En espera", 30, 5, 1, new String[0], 0, 0);
        motorSinRuta.recibirPaciente(pacienteEnEspera, zonaSinRuta);
        motorSinRuta.ejecutarTurno();
        comprobar(motorSinRuta.obtenerEstado().pacientesFallecidos() == 1
                        && motorSinRuta.obtenerEstado().pacientesActivos().stream()
                                .noneMatch(resumen -> resumen.id().equals(pacienteEnEspera.getId()))
                        && motorSinRuta.obtenerEstado().pacientesPendientesRecepcion() == 0,
                "una muerte en espera limpia el estado del paciente");

        verificarSnapshotsYTurnosDespacho();
    }

    private static void verificarSnapshotsYTurnosDespacho() {
        comprobar(MotorJuego.calcularTurnosViaje(0) == 1
                        && MotorJuego.calcularTurnosViaje(5) == 1
                        && MotorJuego.calcularTurnosViaje(6) == 2
                        && MotorJuego.calcularTurnosViaje(7) == 2
                        && MotorJuego.calcularTurnosViaje(10) == 2
                        && MotorJuego.calcularTurnosViaje(11) == 3,
                "el tiempo de despacho redondea hacia arriba en los límites de turno");
        for (int seed = 0; seed < 60; seed++) {
            VistaCaptura vista = new VistaCaptura(false);
            new MotorJuego(vista, new Random(seed)).ejecutarTurno();
            OpcionesDespacho opciones = vista.ultimaOpciones;
            if (opciones != null) {
                comprobar(opciones.turnos() == MotorJuego.calcularTurnosViaje(opciones.minutos()),
                        "el tiempo de despacho redondea hacia arriba");
            }
        }

        VistaCaptura vista = new VistaCaptura(true);
        MotorJuego motor = new MotorJuego(vista, new Random(7));
        motor.recibirPaciente(paciente("Snapshot"), motor.getGrafoCiudad().buscar("ZI"));
        motor.ejecutarTurno();
        comprobar(vista.vioDiagnostico, "el snapshot incluye al paciente al abrir el diagnóstico");
    }

    private static Paciente paciente(String nombre) {
        return new Paciente(nombre, 30, 5, 20, new String[0], 0, 0);
    }

    private static void comprobar(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
    }

    private static final class VistaCaptura extends VistaSinInteraccion {
        private final boolean atender;
        private EstadoJuego ultimoEstado;
        private OpcionesDespacho ultimaOpciones;
        private boolean vioDiagnostico;

        private VistaCaptura(boolean atender) {
            this.atender = atender;
        }

        @Override
        public void mostrarTablero(EstadoJuego estado) {
            ultimoEstado = estado;
        }

        @Override
        public void actualizarSnapshot(EstadoJuego estado) {
            ultimoEstado = estado;
        }

        @Override
        public AccionJugador confirmarDespacho(OpcionesDespacho opciones) {
            comprobar(ultimoEstado != null && ultimoEstado.accidentePendiente() != null
                            && !ultimoEstado.rutaDespacho().isEmpty(),
                    "el snapshot de despacho contiene accidente y ruta");
            ultimaOpciones = opciones;
            return new AccionJugador.ConfirmarDespacho(false);
        }

        @Override
        public AccionJugador decidirAtencion(int enFila) {
            comprobar(ultimoEstado != null && ultimoEstado.pacientesEnTriaje() == enFila,
                    "el snapshot de triaje está actualizado al pedir la decisión");
            return new AccionJugador.DecidirAtencion(atender);
        }

        @Override
        public void recorrerDiagnostico(EstadoJuego estado,
                                        Function<AccionJugador, ResultadoAccion> enviarAccion) {
            vioDiagnostico = estado.pacienteEnDiagnostico() != null
                    && ultimoEstado != null
                    && ultimoEstado.pacienteEnDiagnostico() != null
                    && estado.pacienteEnDiagnostico().id().equals(ultimoEstado.pacienteEnDiagnostico().id());
        }
    }

    private static class VistaSinInteraccion implements VistaJuego {
        @Override
        public void esperarInicioTurno(int turno) {
        }

        @Override
        public void mostrarTablero(EstadoJuego estado) {
        }

        @Override
        public void mostrarFase(String titulo) {
        }

        @Override
        public void mostrarMensaje(String texto) {
        }

        @Override
        public void mostrarAlerta(CyberHospitalException e, String colorANSI) {
        }

        @Override
        public void mostrarEvaluacion(double tasa, int llegados, int muertos) {
        }

        @Override
        public void mostrarGameOver(double tasa, int llegados, int muertos, int turnos) {
        }

        @Override
        public void pausar(String mensaje) {
        }

        @Override
        public AccionJugador confirmarDespacho(OpcionesDespacho opciones) {
            return new AccionJugador.ConfirmarDespacho(false);
        }

        @Override
        public AccionJugador decidirAtencion(int enFila) {
            return new AccionJugador.DecidirAtencion(false);
        }

        @Override
        public void recorrerDiagnostico(EstadoJuego estado,
                                        Function<AccionJugador, ResultadoAccion> enviarAccion) {
        }

        @Override
        public AccionJugador decidirIntentarFinalizar() {
            return new AccionJugador.IntentarFinalizarCirugia(false);
        }

        @Override
        public void controlGlobal(EstadoJuego estado,
                                  Function<AccionJugador, ResultadoAccion> enviarAccion) {
            enviarAccion.apply(new AccionJugador.CerrarTurno());
        }
    }
}
