package com.cyberhospital.logica;

import com.cyberhospital.estructuras.arboles.ArbolDiagnostico;
import com.cyberhospital.estructuras.grafos.GrafoCiudad;
import com.cyberhospital.estructuras.grafos.VerticeDistrito;
import com.cyberhospital.estructuras.lineales.Cola;
import com.cyberhospital.estructuras.lineales.ColaTriaje;
import com.cyberhospital.estructuras.listas.CarruselEmergencias;
import com.cyberhospital.estructuras.listas.EntradaHistorial;
import com.cyberhospital.estructuras.listas.RotacionTurnos;
import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.excepciones.PacienteCriticoException;
import com.cyberhospital.excepciones.ProtocoloIncompletoException;
import com.cyberhospital.excepciones.QuirofanoOcupadoException;
import com.cyberhospital.modelos.EntidadHospitalaria;
import com.cyberhospital.modelos.hospital.CeldaHospital;
import com.cyberhospital.modelos.hospital.Diagnostico;
import com.cyberhospital.modelos.hospital.SignoVital;
import com.cyberhospital.modelos.hospital.TipoCelda;
import com.cyberhospital.modelos.personas.Cirujano;
import com.cyberhospital.modelos.personas.Enfermero;
import com.cyberhospital.modelos.personas.Paciente;
import com.cyberhospital.modelos.personas.PersonalMedico;
import com.cyberhospital.modelos.salas.EstacionAmbulancias;
import com.cyberhospital.modelos.salas.Farmacia;
import com.cyberhospital.modelos.salas.Quirofano;
import com.cyberhospital.modelos.salas.Sala;
import com.cyberhospital.modelos.salas.SalaTriaje;
import com.cyberhospital.modelos.tratamientos.Tratamiento;
import com.cyberhospital.ui.HUDEmergencias;
import com.cyberhospital.ui.VistaJuego;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Mediador del juego: mantiene el estado global y coordina los subsistemas.
 * Las clases de modelo no se conocen entre sí; el motor les pasa los colaboradores.
 */
public class MotorJuego {
    public static final int FILAS = 15;
    public static final int COLUMNAS = 20;
    public static final int TIEMPO_ESPERA_BASE = 5;
    public static final int MIN_LLEGADOS_GAME_OVER = 3;
    public static final double UMBRAL_MINIMO = 0.60;
    private static final String ID_HOSPITAL_CENTRAL = "HC";

    private static class Viaje {
        final Paciente paciente;
        final VerticeDistrito distritoAccidente;
        final List<VerticeDistrito> ruta;
        final int turnosTotales;
        int turnosRestantes;

        Viaje(Paciente paciente, VerticeDistrito distritoAccidente, List<VerticeDistrito> ruta,
              int turnosRestantes) {
            this.paciente = paciente;
            this.distritoAccidente = distritoAccidente;
            this.ruta = List.copyOf(ruta);
            this.turnosTotales = turnosRestantes;
            this.turnosRestantes = turnosRestantes;
        }
    }

    private static class PendienteRecepcion {
        final Paciente paciente;
        final VerticeDistrito distritoAccidente;

        PendienteRecepcion(Paciente paciente, VerticeDistrito distritoAccidente) {
            this.paciente = paciente;
            this.distritoAccidente = distritoAccidente;
        }
    }

    private final VistaJuego ui;
    private final Random rng;

    private final CeldaHospital[][] planoPiso = new CeldaHospital[FILAS][COLUMNAS];
    private GrafoCiudad grafoCiudad;
    private Quirofano quirofano;
    private SalaTriaje salaTriaje;
    private Farmacia farmacia;
    private EstacionAmbulancias estacion;
    private ColaTriaje colaTriaje;
    private RotacionTurnos rotacionTurnos;
    private CarruselEmergencias carruselEmergencias;
    private GestorTurnos gestorTurnos;
    private GeneradorEmergencias generador;
    private Cirujano cirujano;
    private Enfermero enfermero;

    private final ArbolDiagnostico arbolDiagnostico = new ArbolDiagnostico();
    private final List<Paciente> pacientesActivos = new ArrayList<>();
    private final Cola<Paciente> esperandoQuirofano = new Cola<>();
    private final List<Paciente> pendientesFarmacia = new ArrayList<>();
    private final List<Viaje> viajes = new ArrayList<>();
    private final List<PendienteRecepcion> pendientesRecepcion = new ArrayList<>();
    private final List<DerivacionPaciente> pacientesDerivados = new ArrayList<>();
    private final Map<String, Integer> ritmos = new HashMap<>();
    private Accidente accidentePendiente;
    private List<VerticeDistrito> rutaAccidentePendiente = List.of();
    private Paciente pacienteEnTraslado;
    private Paciente pacienteEnDiagnostico;
    private boolean diagnosticoProcesado;
    private boolean esperandoCierreTurno;
    private boolean turnoCerrado;

    private int turnoActual;
    private boolean juegoTerminado;
    private int llegados;
    private int muertos;

    public MotorJuego(VistaJuego ui) {
        this(ui, new Random());
    }

    public MotorJuego(VistaJuego ui, Random rng) {
        if (ui == null || rng == null) {
            throw new IllegalArgumentException("La vista y el generador aleatorio son obligatorios.");
        }
        this.ui = ui;
        this.rng = rng;
        inicializar();
    }

    // ───────────────────────── Inicialización ─────────────────────────

    private void inicializar() {
        for (int f = 0; f < FILAS; f++) {
            for (int c = 0; c < COLUMNAS; c++) {
                boolean borde = f == 0 || c == 0 || f == FILAS - 1 || c == COLUMNAS - 1;
                planoPiso[f][c] = new CeldaHospital(borde ? TipoCelda.PARED : TipoCelda.PASILLO);
            }
        }
        // Muro interior con dos puertas: separa la zona de salas del resto del piso.
        for (int c = 1; c < COLUMNAS - 1; c++) {
            planoPiso[6][c].setTipo(TipoCelda.PARED);
        }
        planoPiso[6][9].setTipo(TipoCelda.PUERTA);
        planoPiso[6][10].setTipo(TipoCelda.PUERTA);

        quirofano = new Quirofano("Quirófano 1", 1, 5);
        salaTriaje = new SalaTriaje("Sala de Triaje", 1, 11);
        farmacia = new Farmacia("Farmacia", 3, 5);
        estacion = new EstacionAmbulancias("Estación de Ambulancias", 3, 11, 2);
        farmacia.agregarStock("Nanobots", 5);
        farmacia.agregarStock("Suero Criogénico", 5);
        for (Sala sala : new Sala[] {quirofano, salaTriaje, farmacia, estacion}) {
            int[] pos = sala.getUbicacionMatriz();
            planoPiso[pos[0]][pos[1]].setTipo(TipoCelda.SALA);
            planoPiso[pos[0]][pos[1]].setSala(sala);
        }
        colaTriaje = salaTriaje.getColaEspera();

        grafoCiudad = GrafoCiudad.construirGrafoPredeterminado();
        generador = new GeneradorEmergencias(grafoCiudad, rng);
        carruselEmergencias = new CarruselEmergencias();

        int[] triaje = salaTriaje.getUbicacionMatriz();
        int[] quirofanoPos = quirofano.getUbicacionMatriz();
        cirujano = new Cirujano("Dra. Vega", 41, quirofanoPos[0], quirofanoPos[1]);
        enfermero = new Enfermero("Enf. Rojas", 33, triaje[0], triaje[1]);
        rotacionTurnos = new RotacionTurnos();
        rotacionTurnos.agregarPersonal(cirujano);
        rotacionTurnos.agregarPersonal(enfermero);
        List<PersonalMedico> personal = new ArrayList<>();
        personal.add(cirujano);
        personal.add(enfermero);
        gestorTurnos = new GestorTurnos(rotacionTurnos, personal);
    }

    // ───────────────────────── Bucle principal ─────────────────────────

    public void iniciar() {
        while (!juegoTerminado) {
            ui.actualizarSnapshot(obtenerEstado());
            ui.esperarInicioTurno(turnoActual + 1);
            ejecutarTurno();
        }
        ui.mostrarGameOver(calcularTasaSupervivencia(), llegados, muertos, turnoActual);
    }

    /** Despacho → Recepción → Diagnóstico → Traslado → Cirugía → Control Global → Evaluación. */
    public synchronized void ejecutarTurno() {
        turnoActual++;
        ui.mostrarTablero(obtenerEstado());
        protegido(this::faseDespacho);
        ui.actualizarSnapshot(obtenerEstado());
        protegido(this::faseRecepcion);
        ui.actualizarSnapshot(obtenerEstado());
        protegido(this::faseDiagnostico);
        ui.actualizarSnapshot(obtenerEstado());
        protegido(this::faseTraslado);
        ui.actualizarSnapshot(obtenerEstado());
        protegido(this::faseCirugia);
        ui.actualizarSnapshot(obtenerEstado());
        protegido(this::faseControlGlobal);
        ui.actualizarSnapshot(obtenerEstado());
        faseEvaluacion();
        ui.actualizarSnapshot(obtenerEstado());
    }

    // ───────────────────────── 1. Despacho (Grafo + Dijkstra) ─────────────────────────

    private void faseDespacho() {
        ui.mostrarFase("1. DESPACHO");
        Accidente nuevo = generador.intentarGenerarAccidente(turnoActual, accidentePendiente != null);
        if (nuevo != null) {
            accidentePendiente = nuevo;
            ui.mostrarMensaje("¡Accidente en " + nuevo.getDistrito().getNombre() + "! Paciente: "
                    + nuevo.getPaciente().getNombre() + " (gravedad " + nuevo.getPaciente().getNivelGravedad() + ").");
        }
        ui.actualizarSnapshot(obtenerEstado());
        if (accidentePendiente == null) {
            ui.mostrarMensaje("No hay accidentes por despachar.");
            return;
        }
        if (!estacion.hayUnidades()) {
            ui.mostrarMensaje("Sin ambulancias disponibles. El accidente en "
                    + accidentePendiente.getDistrito().getNombre() + " sigue esperando.");
            return;
        }
        OpcionesDespacho opciones = obtenerOpcionesDespacho();
        ui.actualizarSnapshot(obtenerEstado());
        if (opciones == null) {
            ui.mostrarMensaje("No existe ruta hasta el accidente.");
            return;
        }
        ResultadoAccion resultado = aplicarAccion(ui.confirmarDespacho(opciones));
        if (!resultado.aceptada() && !resultado.mensaje().isEmpty()) {
            ui.mostrarMensaje(resultado.mensaje());
        }
    }

    private OpcionesDespacho obtenerOpcionesDespacho() {
        if (accidentePendiente == null) {
            rutaAccidentePendiente = List.of();
            return null;
        }
        VerticeDistrito base = grafoCiudad.buscar(ID_HOSPITAL_CENTRAL);
        List<VerticeDistrito> ruta = grafoCiudad.rutaMasRapida(base, accidentePendiente.getVertice());
        if (ruta.isEmpty()) {
            rutaAccidentePendiente = List.of();
            return null;
        }
        rutaAccidentePendiente = List.copyOf(ruta);
        int minutos = grafoCiudad.getUltimaDistancia();
        return new OpcionesDespacho(
                accidentePendiente.getPaciente().getNombre(),
                accidentePendiente.getDistrito().getNombre(),
                ruta.stream().map(VerticeDistrito::getNombre).toList(),
                minutos,
                calcularTurnosViaje(minutos),
                estacion.getAmbulanciasDisponibles()
        );
    }

    static int calcularTurnosViaje(int minutos) {
        if (minutos < 0) {
            throw new IllegalArgumentException("Los minutos de viaje no pueden ser negativos.");
        }
        return minutos == 0 ? 1 : 1 + (minutos - 1) / 5;
    }

    // ───────────────────────── 2. Recepción (Cola + Vector) ─────────────────────────

    private void faseRecepcion() {
        ui.mostrarFase("2. RECEPCIÓN");
        procesarPendientesRecepcion();
        Iterator<Viaje> it = viajes.iterator();
        List<Viaje> llegan = new ArrayList<>();
        while (it.hasNext()) {
            Viaje v = it.next();
            if (v.turnosRestantes <= 0) {
                llegan.add(v);
                it.remove();
            }
        }
        for (Viaje viaje : llegan) {
            estacion.regresar();
            recibirPaciente(viaje.paciente, viaje.distritoAccidente);
        }
        if (llegan.isEmpty()) {
            ui.mostrarMensaje("No llegan ambulancias este turno.");
        }
        for (Paciente p : new ArrayList<>(pacientesActivos)) {
            protegido(() -> {
                p.registrarSignoVital(leerSensores(p));
                if (p.detectarParoCardiaco()) {
                    ritmos.put(p.getId(), 75); // al confirmar la emergencia, el ritmo se estabiliza
                    throw new PacienteCriticoException(p);
                }
            });
        }
    }

    void recibirPaciente(Paciente p, VerticeDistrito distritoAccidente) {
        if (salaTriaje.estaLlena()) {
            if (pacientesActivos.contains(p)) {
                if (pendientesRecepcion.stream().noneMatch(pendiente -> pendiente.paciente == p)) {
                    pendientesRecepcion.add(new PendienteRecepcion(p, distritoAccidente));
                }
                return;
            }
            VerticeDistrito hospitalActual = grafoCiudad.buscar(ID_HOSPITAL_CENTRAL);
            VerticeDistrito otro = grafoCiudad.hospitalMasCercano(distritoAccidente, hospitalActual);
            if (otro == null) {
                if (pendientesRecepcion.stream().noneMatch(pendiente -> pendiente.paciente == p)) {
                    pendientesRecepcion.add(new PendienteRecepcion(p, distritoAccidente));
                }
                registrarLlegada(p);
                int[] ubicacionEstacion = estacion.getUbicacionMatriz();
                p.setUbicacionMatriz(ubicacionEstacion[0], ubicacionEstacion[1]);
                ui.mostrarMensaje(p.getNombre() + " llegó, pero espera fuera de triaje hasta que haya una plaza.");
                ui.mostrarMensaje("Triaje lleno y no hay otro hospital alcanzable: " + p.getNombre()
                        + " permanece bajo observación y sí cuenta en las estadísticas de este hospital.");
                return;
            }
            pacientesDerivados.add(new DerivacionPaciente(p.getId(), p.getNombre(), otro.getNombre(), turnoActual));
            ui.mostrarMensaje("Triaje lleno: " + p.getNombre() + " fue derivado a "
                    + otro.getNombre() + ". No se incluye en la cola ni en las estadísticas de este hospital.");
            return;
        }
        admitirPaciente(p);
    }

    private void procesarPendientesRecepcion() {
        if (pendientesRecepcion.isEmpty()) {
            return;
        }
        List<PendienteRecepcion> pendientes = new ArrayList<>(pendientesRecepcion);
        pendientesRecepcion.clear();
        for (PendienteRecepcion pendiente : pendientes) {
            recibirPaciente(pendiente.paciente, pendiente.distritoAccidente);
        }
    }

    private void admitirPaciente(Paciente p) {
        int[] triaje = salaTriaje.getUbicacionMatriz();
        p.setUbicacionMatriz(triaje[0], triaje[1]);
        salaTriaje.recibirPaciente(p, TIEMPO_ESPERA_BASE);
        registrarLlegada(p);
        p.getHistorialClinico().agregarIntervencion("Ingreso a triaje", turnoActual);
        ui.mostrarMensaje(p.getNombre() + " ingresó a triaje (espera " + TIEMPO_ESPERA_BASE + " turnos).");
    }

    private void registrarLlegada(Paciente p) {
        if (pacientesActivos.contains(p)) {
            return;
        }
        pacientesActivos.add(p);
        carruselEmergencias.agregarEmergencia(p);
        ritmos.put(p.getId(), p.getNivelGravedad() >= 8 ? 100 : 75);
        p.getHistorialClinico().agregarIntervencion("Llegada por ambulancia", turnoActual);
        llegados++;
    }

    /** Lectura simulada de sensores: si la gravedad es ≥ 8 el ritmo cae; si no, se mantiene estable. */
    private SignoVital leerSensores(Paciente p) {
        int ritmo = ritmos.getOrDefault(p.getId(), 75);
        if (p.getTurnosCongelado() > 0 || p.getNivelGravedad() < 8) {
            ritmo = 75;
        } else {
            ritmo = Math.max(30, ritmo - (1 + rng.nextInt(4)));
        }
        ritmos.put(p.getId(), ritmo);
        return new SignoVital(ritmo, 120 - p.getNivelGravedad() * 3, 99 - p.getNivelGravedad(), turnoActual);
    }

    // ───────────────────────── 3. Diagnóstico (Árbol + Pila) ─────────────────────────

    private void faseDiagnostico() {
        ui.mostrarFase("3. DIAGNÓSTICO");
        if (colaTriaje.estaVacia()) {
            ui.mostrarMensaje("No hay pacientes en triaje.");
            return;
        }
        ui.actualizarSnapshot(obtenerEstado());
        ResultadoAccion decision = aplicarAccion(ui.decidirAtencion(colaTriaje.getTamanio()));
        if (!decision.aceptada() && !decision.mensaje().isEmpty()) {
            ui.mostrarMensaje(decision.mensaje());
            return;
        }
        if (pacienteEnDiagnostico == null) {
            return;
        }
        EstadoJuego estadoDiagnostico = obtenerEstado();
        ui.actualizarSnapshot(estadoDiagnostico);
        ui.recorrerDiagnostico(estadoDiagnostico, this::aplicarAccion);
        if (!diagnosticoProcesado) {
            pacienteEnDiagnostico = null;
            ui.mostrarMensaje("El diagnóstico no se completó; se conserva el historial sin asignar tratamiento.");
            return;
        }
        pacienteEnDiagnostico = null;
        diagnosticoProcesado = false;
    }

    private void asignarDiagnosticoActual() {
        if (pacienteEnDiagnostico == null || diagnosticoProcesado || !arbolDiagnostico.diagnosticoCompleto()) {
            return;
        }
        Paciente p = pacienteEnDiagnostico;
        Diagnostico d = arbolDiagnostico.obtenerDiagnostico();
        p.setDiagnostico(d);
        p.getHistorialClinico().agregarIntervencion("Diagnóstico: " + d.getNombre(), turnoActual);
        ui.mostrarMensaje("Diagnóstico de " + p.getNombre() + ": " + d.getNombre()
                + " → tratamiento: " + d.getTratamiento().getNombre() + ".");
        if (d.getTratamiento().requiereQuirofano()) {
            esperandoQuirofano.enqueue(p);
        } else {
            aplicarEnFarmacia(p, false);
        }
        diagnosticoProcesado = true;
    }

    // ───────────────────────── 4. Traslado (Matriz + Enrutable) ─────────────────────────

    private void faseTraslado() {
        ui.mostrarFase("4. TRASLADO");
        for (Paciente p : new ArrayList<>(pendientesFarmacia)) {
            aplicarEnFarmacia(p, true);
        }
        if (pacienteEnTraslado == null && !esperandoQuirofano.estaVacia() && !quirofano.isOcupado()) {
            pacienteEnTraslado = esperandoQuirofano.dequeue();
            int[] triaje = salaTriaje.getUbicacionMatriz();
            enfermero.setUbicacionMatriz(triaje[0], triaje[1]);
            pacienteEnTraslado.setUbicacionMatriz(triaje[0], triaje[1]);
            enfermero.asignar(pacienteEnTraslado, quirofano.getUbicacionMatriz());
            ui.mostrarMensaje(enfermero.getNombre() + " empieza a trasladar a " + pacienteEnTraslado.getNombre() + ".");
        }
        if (pacienteEnTraslado == null) {
            ui.mostrarMensaje(esperandoQuirofano.estaVacia()
                    ? "No hay traslados pendientes."
                    : "Quirófano en uso: el siguiente paciente espera.");
            return;
        }
        enfermero.setTurnoActual(turnoActual);
        enfermero.ejecutarAccionTurno(planoPiso);
        ritmos.put(pacienteEnTraslado.getId(), 80);
        int[] pos = enfermero.getPosicionActual();
        ui.mostrarMensaje("Traslado en curso: posición (" + pos[0] + "," + pos[1] + ").");
        if (enfermero.llegoADestino()) {
            Paciente p = pacienteEnTraslado;
            quirofano.iniciarCirugia(p);
            cirujano.asignarCirugia(quirofano.getProtocoloActivo(), quirofano.getBandeja());
            p.getHistorialClinico().agregarIntervencion("Ingreso a quirófano", turnoActual);
            enfermero.liberar();
            pacienteEnTraslado = null;
            ui.mostrarMensaje(p.getNombre() + " ingresó al quirófano.");
        }
    }

    private void aplicarEnFarmacia(Paciente p, boolean reintento) {
        Tratamiento t = p.getDiagnostico().getTratamiento();
        if (!farmacia.tieneStock(t.getNombre())) {
            if (!pendientesFarmacia.contains(p)) {
                pendientesFarmacia.add(p);
            }
            if (!reintento) {
                ui.mostrarMensaje("Sin stock de " + t.getNombre() + ": " + p.getNombre() + " queda en espera.");
            }
            return;
        }
        farmacia.consumir(t.getNombre());
        pendientesFarmacia.remove(p);
        t.aplicarEfecto(p, null);
        ritmos.put(p.getId(), 75);
        p.getHistorialClinico().agregarIntervencion(t.getNombre() + " aplicado", turnoActual);
        ui.mostrarMensaje(t.getNombre() + " aplicado a " + p.getNombre()
                + " (stock restante: " + farmacia.getStock(t.getNombre()) + ").");
        if (p.getTurnosCongelado() == 0) {
            darDeAlta(p);
        }
    }

    // ───────────────────────── 5. Cirugía (ListaProtocolo + Pila) ─────────────────────────

    private void faseCirugia() {
        ui.mostrarFase("5. CIRUGÍA");
        if (!quirofano.isOcupado()) {
            ui.mostrarMensaje("El quirófano está libre.");
            return;
        }
        cirujano.setUbicacionMatriz(quirofano.getUbicacionMatriz()[0], quirofano.getUbicacionMatriz()[1]);
        cirujano.ejecutarAccionTurno(planoPiso);
        String paso = quirofano.getProtocoloActivo().esCirugiaCompleta()
                ? "completo" : quirofano.getProtocoloActivo().getPasoActual().descripcion;
        ui.mostrarMensaje(cirujano.getNombre() + " ejecutó " + cirujano.getPasosEsteTurno() + " paso(s)"
                + (cirujano.getUltimoInstrumento().isEmpty() ? "" : ", último instrumento: " + cirujano.getUltimoInstrumento())
                + ". Siguiente paso: " + paso + ". Energía: " + cirujano.getEnergiaActual() + ".");
        if (quirofano.getProtocoloActivo().esCirugiaCompleta()) {
            Paciente p = quirofano.getPacienteActual();
            quirofano.finalizarCirugia();
            cirujano.asignarCirugia(null, null);
            Tratamiento t = p.getDiagnostico().getTratamiento();
            t.aplicarEfecto(p, quirofano);
            p.getHistorialClinico().agregarIntervencion(t.getNombre() + " aplicada", turnoActual);
            ui.mostrarMensaje("Cirugía completada en " + p.getNombre() + ". Gravedad ahora: " + p.getNivelGravedad() + ".");
            darDeAlta(p);
        } else {
            ui.actualizarSnapshot(obtenerEstado());
            ResultadoAccion resultado = aplicarAccion(ui.decidirIntentarFinalizar());
            if (!resultado.aceptada() && !resultado.mensaje().isEmpty()) {
                ui.mostrarMensaje(resultado.mensaje());
            }
        }
    }

    // ───────────────────────── 6. Control Global (Listas circulares + Lista doble) ─────────────────────────

    private void faseControlGlobal() {
        ui.mostrarFase("6. CONTROL GLOBAL");
        esperandoCierreTurno = true;
        turnoCerrado = false;
        ui.controlGlobal(obtenerEstado(), this::aplicarAccion);
        esperandoCierreTurno = false;
        if (!turnoCerrado) {
            throw new IllegalStateException("La vista terminó el control global sin enviar CerrarTurno.");
        }
        cerrarTurno();
        ui.actualizarSnapshot(obtenerEstado());
    }

    private void cerrarTurno() {
        for (Viaje v : viajes) {
            v.turnosRestantes--;
        }
        try {
            colaTriaje.decrementarTodos();
        } catch (PacienteCriticoException e) {
            manejarExcepcion(e);
        }
        for (Paciente muerto : colaTriaje.retirarFallecidosRecientes()) {
            matar(muerto, "murió esperando en triaje");
        }
        for (Paciente p : new ArrayList<>(pacientesActivos)) {
            if (p.getTurnosCongelado() > 0) {
                p.ajustarGravedad(-1);
                p.consumirCongelado();
                if (p.getTurnosCongelado() == 0) {
                    ui.mostrarMensaje(p.getNombre() + " terminó el congelamiento.");
                    darDeAlta(p);
                }
            } else {
                p.restarVida(p.getNivelGravedad() == 10 ? 2 : 1);
                if (p.getTiempoVidaRestante() <= 0) {
                    matar(p, "se le acabó el tiempo de vida");
                }
            }
        }
        if (gestorTurnos.avanzarTurno()) {
            generador.aumentarDificultad(gestorTurnos.getJornada());
            ui.mostrarMensaje("Jornada " + gestorTurnos.getJornada() + ": el personal recupera energía.");
        }
    }

    // ───────────────────────── 7. Evaluación ─────────────────────────

    private void faseEvaluacion() {
        ui.mostrarFase("7. EVALUACIÓN");
        double tasa = calcularTasaSupervivencia();
        ui.mostrarEvaluacion(tasa, llegados, muertos);
        if (llegados >= MIN_LLEGADOS_GAME_OVER && tasa < UMBRAL_MINIMO) {
            juegoTerminado = true;
        }
    }

    /** vivos / (vivos + muertos) de este hospital. Sin pacientes llegados vale 1.0. */
    public double calcularTasaSupervivencia() {
        if (llegados == 0) {
            return 1.0;
        }
        int vivos = llegados - muertos;
        return vivos / (double) (vivos + muertos);
    }

    // ───────────────────────── Utilidades ─────────────────────────

    private void darDeAlta(Paciente p) {
        pacientesActivos.remove(p);
        carruselEmergencias.eliminarPaciente(p);
        ritmos.remove(p.getId());
        p.getHistorialClinico().agregarIntervencion("Alta", turnoActual);
        ui.mostrarMensaje(p.getNombre() + " fue dado de alta.");
    }

    private void matar(Paciente p, String motivo) {
        if (!p.isVivo()) {
            return;
        }
        p.morir();
        muertos++;
        pacientesActivos.remove(p);
        carruselEmergencias.eliminarPaciente(p);
        colaTriaje.quitar(p);
        pendientesRecepcion.removeIf(pendiente -> pendiente.paciente == p);
        pendientesFarmacia.remove(p);
        ritmos.remove(p.getId());
        List<Paciente> restantes = new ArrayList<>();
        while (!esperandoQuirofano.estaVacia()) {
            Paciente otro = esperandoQuirofano.dequeue();
            if (otro != p) {
                restantes.add(otro);
            }
        }
        esperandoQuirofano.reemplazar(restantes);
        if (p == pacienteEnTraslado) {
            enfermero.liberar();
            pacienteEnTraslado = null;
        }
        if (quirofano.getPacienteActual() == p) {
            quirofano.abortarCirugia();
            cirujano.asignarCirugia(null, null);
        }
        ui.mostrarMensaje("✝ " + p.getNombre() + " " + motivo + ".");
    }

    private void protegido(Runnable paso) {
        try {
            paso.run();
        } catch (CyberHospitalException e) {
            manejarExcepcion(e);
        }
    }

    private void manejarExcepcion(CyberHospitalException e) {
        if (e instanceof PacienteCriticoException) {
            ui.mostrarAlerta(e, HUDEmergencias.ROJO);
            ui.pausar("Pausa táctica: presiona ENTER para confirmar que atiendes la emergencia.");
        } else if (e instanceof QuirofanoOcupadoException) {
            ui.mostrarAlerta(e, HUDEmergencias.AMARILLO);
        } else if (e instanceof ProtocoloIncompletoException) {
            ui.mostrarAlerta(e, HUDEmergencias.NARANJA);
        } else {
            ui.mostrarAlerta(e, HUDEmergencias.ROJO);
        }
    }

    public synchronized ResultadoAccion aplicarAccion(AccionJugador accion) {
        if (accion == null) {
            return resultado(false, "La acción no puede ser nula.");
        }
        if (juegoTerminado) {
            return resultado(false, "La partida ya terminó; no se aceptan más acciones.");
        }
        try {
            if (accion instanceof AccionJugador.ConfirmarDespacho despacho) {
                if (!despacho.confirmar()) {
                    return resultado(true, "Despacho cancelado.");
                }
                if (accidentePendiente == null) {
                    return resultado(false, "No hay un accidente pendiente de despacho.");
                }
                if (!estacion.hayUnidades()) {
                    return resultado(false, "No hay ambulancias disponibles.");
                }
                OpcionesDespacho opciones = obtenerOpcionesDespacho();
                if (opciones == null) {
                    return resultado(false, "No existe una ruta válida al accidente.");
                }
                estacion.despachar();
                viajes.add(new Viaje(accidentePendiente.getPaciente(), accidentePendiente.getDistrito(),
                        rutaAccidentePendiente, opciones.turnos()));
                ui.mostrarMensaje("Ambulancia en camino. Llega en " + opciones.turnos() + " turno(s).");
                accidentePendiente = null;
                rutaAccidentePendiente = List.of();
                return resultado(true, "");
            }
            if (accion instanceof AccionJugador.DecidirAtencion atencion) {
                if (!atencion.atender()) {
                    return resultado(true, "");
                }
                if (pacienteEnDiagnostico != null) {
                    return resultado(false, "Ya hay un diagnóstico en curso.");
                }
                if (colaTriaje.estaVacia()) {
                    return resultado(false, "No hay pacientes en triaje.");
                }
                pacienteEnDiagnostico = salaTriaje.atenderSiguiente();
                diagnosticoProcesado = false;
                arbolDiagnostico.reiniciar();
                return resultado(true, "");
            }
            if (accion instanceof AccionJugador.ResponderDiagnostico respuesta) {
                if (pacienteEnDiagnostico == null || arbolDiagnostico.diagnosticoCompleto()) {
                    return resultado(false, "No hay una pregunta de diagnóstico pendiente.");
                }
                if (respuesta.respuestaSi()) {
                    arbolDiagnostico.responderSi();
                } else {
                    arbolDiagnostico.responderNo();
                }
                asignarDiagnosticoActual();
                return resultado(true, "");
            }
            if (accion instanceof AccionJugador.DeshacerDiagnostico) {
                if (pacienteEnDiagnostico == null) {
                    return resultado(false, "No hay un diagnóstico que deshacer.");
                }
                if (diagnosticoProcesado) {
                    return resultado(false, "El diagnóstico ya fue asignado.");
                }
                if (!arbolDiagnostico.deshacerPaso()) {
                    return resultado(false, "No hay decisiones previas que deshacer.");
                }
                return resultado(true, "");
            }
            if (accion instanceof AccionJugador.CiclarEmergencias ciclar) {
                if (carruselEmergencias.estaVacia()) {
                    return resultado(false, "No hay emergencias activas.");
                }
                if (ciclar.desplazamiento() < 0) {
                    carruselEmergencias.ciclarIzquierda();
                } else {
                    carruselEmergencias.ciclarDerecha();
                }
                return resultado(true, "");
            }
            if (accion instanceof AccionJugador.NavegarHistorial navegar) {
                Paciente paciente = buscarPacienteActivo(navegar.pacienteId());
                if (paciente == null) {
                    return resultado(false, "El paciente ya no está activo.");
                }
                boolean movio = navegar.desplazamiento() < 0
                        ? paciente.getHistorialClinico().navegarAtras()
                        : paciente.getHistorialClinico().navegarAdelante();
                return resultado(movio, movio ? "" : "No hay más entradas en esa dirección.");
            }
            if (accion instanceof AccionJugador.IntentarFinalizarCirugia finalizar) {
                if (!finalizar.intentar()) {
                    return resultado(true, "");
                }
                if (!quirofano.isOcupado()) {
                    return resultado(false, "No hay una cirugía en curso.");
                }
                try {
                    quirofano.finalizarCirugia();
                } catch (ProtocoloIncompletoException e) {
                    cirujano.reducirEnergia(5);
                    manejarExcepcion(e);
                    return resultado(false, e.getMessage());
                }
                return resultado(true, "Cirugía finalizada.");
            }
            if (accion instanceof AccionJugador.CerrarTurno) {
                if (!esperandoCierreTurno || turnoCerrado) {
                    return resultado(false, "No se puede cerrar el turno en este momento.");
                }
                turnoCerrado = true;
                return resultado(true, "");
            }
        } catch (CyberHospitalException e) {
            manejarExcepcion(e);
            return resultado(false, e.getMessage());
        }
        return resultado(false, "Acción no reconocida.");
    }

    private ResultadoAccion resultado(boolean aceptada, String mensaje) {
        return new ResultadoAccion(aceptada, mensaje, obtenerEstado());
    }

    private Paciente buscarPacienteActivo(String id) {
        if (id == null) {
            return null;
        }
        for (Paciente paciente : pacientesActivos) {
            if (paciente.getId().equals(id)) {
                return paciente;
            }
        }
        return null;
    }

    // ───────────────────────── Acceso para la interfaz y las pruebas ─────────────────────────

    GrafoCiudad getGrafoCiudad() {
        return grafoCiudad;
    }

    ColaTriaje getColaTriaje() {
        return colaTriaje;
    }

    public int getTurnoActual() {
        return turnoActual;
    }

    public boolean isJuegoTerminado() {
        return juegoTerminado;
    }

    public int getLlegados() {
        return llegados;
    }

    public int getMuertos() {
        return muertos;
    }

    public synchronized EstadoJuego obtenerEstado() {
        List<EstadoJuego.PacienteResumen> resumenes = new ArrayList<>();
        for (Paciente paciente : pacientesActivos) {
            resumenes.add(resumirPaciente(paciente));
        }
        Paciente foco = carruselEmergencias.getFoco();
        PersonalMedico medicoActivo = gestorTurnos.getMedicoActivo();
        return new EstadoJuego(
                turnoActual,
                gestorTurnos.getJornada(),
                juegoTerminado,
                medicoActivo == null ? "" : medicoActivo.getNombre(),
                medicoActivo == null ? 0 : medicoActivo.getEnergiaActual(),
                llegados,
                muertos,
                calcularTasaSupervivencia(),
                renderizarPlano(),
                colaTriaje.getTamanio(),
                salaTriaje.getCapacidad(),
                estacion.getAmbulanciasDisponibles(),
                farmacia.getStock("Nanobots"),
                farmacia.getStock("Suero Criogénico"),
                pendientesRecepcion.size(),
                carruselEmergencias.getTamanio(),
                carruselEmergencias.getPosicionFoco(),
                foco == null ? null : resumirPaciente(foco),
                pacienteEnDiagnostico == null ? null : resumirPaciente(pacienteEnDiagnostico),
                pacienteEnDiagnostico == null ? null : arbolDiagnostico.getPreguntaActual(),
                pacienteEnDiagnostico != null && arbolDiagnostico.diagnosticoCompleto(),
                resumenes,
                pacientesDerivados,
                resumirPersonal(cirujano, false, null),
                resumirPersonal(enfermero, enfermero.estaOcupado(),
                        enfermero.getPacienteAsignado() == null ? null : enfermero.getPacienteAsignado().getId()),
                obtenerPasoCirugiaActual(),
                quirofano.getProtocoloActivo() == null
                        ? List.of() : quirofano.getProtocoloActivo().obtenerResumenPasos(),
                quirofano.getBandeja() == null
                        ? List.of() : quirofano.getBandeja().comoListaDesdeElTope(),
                cirujano.getUltimoInstrumento(),
                grafoCiudad.obtenerVertices().stream()
                        .map(v -> new EstadoJuego.DistritoResumen(v.getId(), v.getNombre(), v.isEsCentroMedico()))
                        .toList(),
                grafoCiudad.obtenerAristas().stream()
                        .map(a -> new EstadoJuego.ConexionResumen(
                                a.getOrigen().getId(), a.getDestino().getId(), a.getPesoMinutos()))
                        .toList(),
                viajes.stream().map(this::resumirViaje).toList(),
                accidentePendiente == null ? null : new EstadoJuego.AccidenteResumen(
                        accidentePendiente.getPaciente().getId(),
                        accidentePendiente.getPaciente().getNombre(),
                        accidentePendiente.getDistrito().getId(),
                        accidentePendiente.getDistrito().getNombre(),
                        accidentePendiente.getPaciente().getNivelGravedad()),
                rutaAccidentePendiente.stream().map(VerticeDistrito::getId).toList(),
                arbolDiagnostico.obtenerResumen()
        );
    }

    private EstadoJuego.PersonalResumen resumirPersonal(PersonalMedico persona, boolean trasladando,
                                                         String pacienteAsignadoId) {
        int[] posicion = persona.getUbicacionMatriz();
        return new EstadoJuego.PersonalResumen(persona.getId(), persona.getNombre(),
                new EstadoJuego.PosicionResumen(posicion[0], posicion[1]), persona.getEnergiaActual(),
                trasladando, pacienteAsignadoId);
    }

    private String obtenerPasoCirugiaActual() {
        if (!quirofano.isOcupado() || quirofano.getProtocoloActivo() == null) {
            return null;
        }
        if (quirofano.getProtocoloActivo().esCirugiaCompleta()) {
            return "Completa";
        }
        return quirofano.getProtocoloActivo().getPasoActual().descripcion;
    }

    private EstadoJuego.AmbulanciaResumen resumirViaje(Viaje viaje) {
        return new EstadoJuego.AmbulanciaResumen(
                viaje.paciente.getId(),
                viaje.paciente.getNombre(),
                viaje.distritoAccidente.getId(),
                viaje.distritoAccidente.getNombre(),
                viaje.turnosRestantes,
                viaje.turnosTotales,
                viaje.ruta.stream().map(VerticeDistrito::getId).toList());
    }

    private EstadoJuego.PacienteResumen resumirPaciente(Paciente paciente) {
        Diagnostico diagnostico = paciente.getDiagnostico();
        EntradaHistorial historial = paciente.getHistorialClinico().getCursor();
        int[] posicion = paciente.getUbicacionMatriz();
        return new EstadoJuego.PacienteResumen(
                paciente.getId(),
                paciente.getNombre(),
                paciente.getNivelGravedad(),
                paciente.getTiempoVidaRestante(),
                paciente.getTurnosCongelado(),
                colaTriaje.tiempoDe(paciente),
                diagnostico == null ? null : diagnostico.getNombre(),
                historial == null ? null : historial.descripcion,
                historial == null ? 0 : historial.turno,
                List.of(paciente.getSintomas()),
                new EstadoJuego.PosicionResumen(posicion[0], posicion[1]),
                ritmos.getOrDefault(paciente.getId(), 0)
        );
    }

    private List<String> renderizarPlano() {
        char[][] dibujo = new char[FILAS][COLUMNAS];
        for (int fila = 0; fila < FILAS; fila++) {
            for (int columna = 0; columna < COLUMNAS; columna++) {
                CeldaHospital celda = planoPiso[fila][columna];
                dibujo[fila][columna] = switch (celda.getTipo()) {
                    case PARED -> '#';
                    case PASILLO -> '.';
                    case PUERTA -> '+';
                    case SALA -> celda.getSala() == null ? 'S' : celda.getSala().getSimbolo();
                };
            }
        }
        for (Paciente paciente : pacientesActivos) {
            colocarEnPlano(dibujo, paciente, 'P');
        }
        colocarEnPlano(dibujo, cirujano, 'C');
        colocarEnPlano(dibujo, enfermero, 'N');

        List<String> filas = new ArrayList<>(FILAS);
        for (char[] fila : dibujo) {
            filas.add(new String(fila));
        }
        return filas;
    }

    private void colocarEnPlano(char[][] dibujo, EntidadHospitalaria entidad, char simbolo) {
        int[] posicion = entidad.getUbicacionMatriz();
        if (posicion[0] >= 0 && posicion[0] < dibujo.length
                && posicion[1] >= 0 && posicion[1] < dibujo[0].length) {
            dibujo[posicion[0]][posicion[1]] = simbolo;
        }
    }
}
