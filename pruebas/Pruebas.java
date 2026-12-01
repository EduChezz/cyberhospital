import com.cyberhospital.estructuras.arboles.ArbolDiagnostico;
import com.cyberhospital.estructuras.grafos.*;
import com.cyberhospital.estructuras.lineales.*;
import com.cyberhospital.estructuras.listas.*;
import com.cyberhospital.excepciones.*;
import com.cyberhospital.logica.*;
import com.cyberhospital.modelos.hospital.*;
import com.cyberhospital.modelos.personas.*;
import com.cyberhospital.modelos.salas.*;
import com.cyberhospital.modelos.tratamientos.*;
import com.cyberhospital.ui.*;
import java.io.*;
import java.util.*;
import java.util.function.Function;

public class Pruebas {
    static int ok = 0, fallos = 0;
    static void check(boolean c, String m) { if (c) ok++; else { fallos++; System.out.println("FALLO: " + m); } }

    static class Auto extends InterfazConsola {
        boolean correcto; Random r; int alertas, pausas; int minDespacho;
        Auto(boolean correcto, long seed) { super(new Scanner(""), new PrintStream(OutputStream.nullOutputStream())); this.correcto = correcto; r = new Random(seed); }
        @Override public void esperarInicioTurno(int t) {}
        @Override public void pausar(String m) { pausas++; }
        @Override public void mostrarAlerta(CyberHospitalException e, String c) { alertas++; }
        @Override public AccionJugador confirmarDespacho(OpcionesDespacho opciones) {
            return new AccionJugador.ConfirmarDespacho(true);
        }
        @Override public AccionJugador decidirAtencion(int n) {
            return new AccionJugador.DecidirAtencion(true);
        }
        @Override public AccionJugador decidirIntentarFinalizar() {
            return new AccionJugador.IntentarFinalizarCirugia(r.nextInt(3) == 0);
        }
        @Override public void controlGlobal(EstadoJuego estado,
                                             Function<AccionJugador, ResultadoAccion> enviarAccion) {
            enviarAccion.apply(new AccionJugador.CiclarEmergencias(1));
            enviarAccion.apply(new AccionJugador.CiclarEmergencias(-1));
            enviarAccion.apply(new AccionJugador.CerrarTurno());
        }
        @Override public void recorrerDiagnostico(EstadoJuego estado,
                                                  Function<AccionJugador, ResultadoAccion> enviarAccion) {
            String[] s = estado.pacienteEnDiagnostico().sintomas().toArray(String[]::new);
            double temp = Double.parseDouble(s[0].replaceAll("[^0-9.]", "").replaceAll("\\.$", "").replace("C", ""));
            int fc = Integer.parseInt(s[1].replaceAll("[^0-9]", ""));
            boolean dolor = s[2].endsWith("sí");
            while (!estado.diagnosticoCompleto()) {
                String q = estado.preguntaDiagnostico();
                boolean si;
                if (!correcto) si = r.nextBoolean();
                else if (q.startsWith("¿Temp")) si = temp > 39;
                else if (q.startsWith("¿Frec")) si = fc > 120;
                else si = dolor;
                ResultadoAccion resultado = enviarAccion.apply(new AccionJugador.ResponderDiagnostico(si));
                if (!resultado.aceptada()) throw new AssertionError(resultado.mensaje());
                estado = resultado.estado();
            }
        }
    }

    public static void main(String[] x) {
        boolean lanzo;
        InterfazConsola entradaCerrada = new InterfazConsola(
                new Scanner(""),
                new PrintStream(OutputStream.nullOutputStream()));
        lanzo = false;
        try {
            entradaCerrada.esperarInicioTurno(1);
        } catch (EntradaFinalizadaException e) {
            lanzo = true;
        }
        check(lanzo, "EOF se reporta como interrupción explícita");
        // Estructuras
        GrafoCiudad g = GrafoCiudad.construirGrafoPredeterminado();
        VerticeDistrito zi = g.buscar("ZI"), hc = g.buscar("HC");
        List<VerticeDistrito> ruta = g.rutaMasRapida(zi, hc);
        InterfazConsola entradaInvalida = new InterfazConsola(
                new Scanner("incorrecto\nN\n"),
                new PrintStream(OutputStream.nullOutputStream()));
        AccionJugador decisionDespacho = entradaInvalida.confirmarDespacho(
                new OpcionesDespacho("Entrada", "Zona Industrial",
                        ruta.stream().map(VerticeDistrito::getNombre).toList(), 8, 2, 1));
        check(decisionDespacho.equals(new AccionJugador.ConfirmarDespacho(false)),
                "entrada inválida no confirma el despacho");
        check(g.getUltimaDistancia() == 8 && ruta.size() == 3, "Dijkstra ZI->HC 8 min via Norte");
        check(g.hospitalMasCercano(zi) == hc, "BFS ZI -> HC (arista directa)");
        check(g.hospitalMasCercano(hc).getId().equals("CA"), "BFS ignora el origen");
        check(g.hospitalMasCercano(zi, hc).getId().equals("CA"), "BFS permite excluir el hospital lleno");
        lanzo = false;
        try { g.agregarArista(zi, hc, -1); } catch (IllegalArgumentException e) { lanzo = true; }
        check(lanzo, "grafo rechaza pesos negativos");
        VerticeDistrito acc = g.colocarAccidente(zi);
        check(g.rutaMasRapida(hc, acc).size() == 4 && g.getUltimaDistancia() == 10, "ruta HC->ACC 10 min");
        g.colocarAccidente(g.buscar("DS"));
        check(g.buscar("ACC") != null && g.distritosNoMedicos().size() == 4, "un solo accidente dinamico");

        CarruselEmergencias car = new CarruselEmergencias();
        check(car.getFoco() == null && car.ciclarDerecha() == null, "carrusel vacio");
        Paciente[] ps = new Paciente[4];
        for (int i = 0; i < 4; i++) { ps[i] = new Paciente("P" + i, 30, 5, 10, new String[0], 0, 0); car.agregarEmergencia(ps[i]); }
        check(car.getFoco() == ps[3] && car.getPosicionFoco() == 4, "agregar mueve el foco");
        car.ciclarDerecha(); check(car.getFoco() == ps[0] && car.getPosicionFoco() == 1, "cicla circular");
        car.ciclarIzquierda(); car.ciclarIzquierda(); check(car.getFoco() == ps[2] && car.getPosicionFoco() == 3, "izquierda");
        car.eliminarPaciente(ps[0]); check(car.getFoco() == ps[2] && car.getTamanio() == 3, "eliminar paciente conserva foco");
        int pos = car.getPosicionFoco();
        int vueltas = 0; Paciente ini = car.getFoco(); do { car.ciclarDerecha(); vueltas++; } while (car.getFoco() != ini);
        check(vueltas == 3 && car.getPosicionFoco() == pos, "indice coherente tras eliminar");
        while (!car.estaVacia()) car.eliminarEmergencia();
        check(car.getFoco() == null, "foco null al vaciar");

        RotacionTurnos rot = new RotacionTurnos();
        Cirujano c1 = new Cirujano("A", 30, 1, 1); Enfermero e1 = new Enfermero("B", 30, 1, 1); Enfermero e2 = new Enfermero("C", 30, 1, 1);
        check(!rot.completoVuelta(), "completoVuelta false al construir");
        rot.agregarPersonal(c1); rot.agregarPersonal(e1); rot.agregarPersonal(e2);
        rot.avanzarTurno(); check(!rot.completoVuelta(), "no vuelta 1");
        rot.avanzarTurno(); check(!rot.completoVuelta(), "no vuelta 2");
        rot.avanzarTurno(); check(rot.completoVuelta() && rot.getActual() == c1, "vuelta al inicio");
        rot.removerPersonal(e1); check(rot.getTamanio() == 2, "remover");

        // Paciente / vector circular
        Paciente p = new Paciente("X", 30, 5, 10, new String[0], 0, 0);
        p.registrarSignoVital(new SignoVital(100, 1, 1, 1)); p.registrarSignoVital(new SignoVital(90, 1, 1, 2));
        check(!p.detectarParoCardiaco(), "menos de 3 lecturas");
        p.registrarSignoVital(new SignoVital(80, 1, 1, 3)); check(p.detectarParoCardiaco(), "3 decrecientes");
        for (int i = 0; i < 10; i++) p.registrarSignoVital(new SignoVital(50, 1, 1, i));
        check(!p.detectarParoCardiaco(), "buffer envuelto, estable");

        // Tratamientos
        Quirofano q = new Quirofano("Q", 1, 5);
        Paciente t = new Paciente("T", 30, 7, 10, new String[0], 0, 0);
        new CirugiaLaser().aplicarEfecto(t, q); check(t.getNivelGravedad() == 3, "laser -4");
        new CirugiaLaser().aplicarEfecto(t, q); check(t.getNivelGravedad() == 1, "laser minimo 1");
        lanzo = false; try { new CirugiaLaser().aplicarEfecto(t, null); } catch (QuirofanoOcupadoException e) { lanzo = true; }
        check(lanzo, "laser con quirofano null lanza");
        q.iniciarCirugia(t); lanzo = false; try { new CirugiaLaser().aplicarEfecto(t, q); } catch (QuirofanoOcupadoException e) { lanzo = true; }
        check(lanzo, "laser con quirofano ocupado lanza");
        lanzo = false; try { q.iniciarCirugia(t); } catch (QuirofanoOcupadoException e) { lanzo = true; }
        check(lanzo, "iniciarCirugia ocupado lanza");
        lanzo = false; try { q.finalizarCirugia(); } catch (ProtocoloIncompletoException e) { lanzo = true; check(e.getMessage().contains("Anestesia"), "mensaje paso"); }
        check(lanzo, "finalizar incompleto lanza");
        Cirujano ci = new Cirujano("Ci", 40, 1, 5); ci.asignarCirugia(q.getProtocoloActivo(), q.getBandeja());
        ci.ejecutarAccionTurno(null); check(ci.getPasosEsteTurno() == 3 && ci.getEnergiaActual() == 70, "cirujano 3 pasos");
        ci.ejecutarAccionTurno(null); check(q.getProtocoloActivo().esCirugiaCompleta() && q.getBandeja().estaVacia(), "cirugia completa y bandeja vacia");
        q.finalizarCirugia(); check(!q.isOcupado(), "finalizar libera");
        Paciente n = new Paciente("N", 30, 5, 10, new String[0], 0, 0);
        new SueroCriogenico().aplicarEfecto(n, null); check(n.getTurnosCongelado() == 5 && n.getNivelGravedad() == 4, "suero");
        new Nanobots().aplicarEfecto(n, null); check(!n.detectarParoCardiaco(), "nanobots estables");
        Farmacia farmaciaPrueba = new Farmacia("F", 1, 1);
        lanzo = false;
        try { farmaciaPrueba.agregarStock("Nanobots", -1); } catch (IllegalArgumentException e) { lanzo = true; }
        check(lanzo, "farmacia rechaza stock negativo");
        lanzo = false;
        try { farmaciaPrueba.getInventarioMedicamentos().put("Nanobots", 100); } catch (UnsupportedOperationException e) { lanzo = true; }
        check(lanzo, "farmacia no expone inventario mutable");

        // Plano conectado y enfermero
        MotorJuego m = new MotorJuego(new Auto(true, 1), new Random(1));
        EstadoJuego estadoInicial = m.obtenerEstado();
        check(estadoInicial.pacientesLlegados() == 0
                && estadoInicial.tasaSupervivencia() == 1.0, "snapshot inicial del juego");
        check(estadoInicial.planoPiso().size() == 15
                && estadoInicial.planoPiso().get(0).length() == 20
                && estadoInicial.medicoActivo() != null, "snapshot incluye plano y turno activo");
        check(estadoInicial.cirujano().posicion().fila() == 1
                && estadoInicial.cirujano().posicion().columna() == 5
                && estadoInicial.enfermero().posicion().fila() == 1
                && estadoInicial.enfermero().posicion().columna() == 11
                && estadoInicial.cirujano().energia() == 100, "snapshot incluye posiciones y energía del equipo");
        check(estadoInicial.distritosCiudad().size() >= 6
                && !estadoInicial.conexionesCiudad().isEmpty()
                && estadoInicial.arbolDiagnostico() != null
                && estadoInicial.ambulanciasEnCamino().isEmpty()
                && estadoInicial.rutaDespacho().isEmpty()
                && estadoInicial.accidentePendiente() == null, "snapshot incluye ciudad, árbol y viajes");
        lanzo = false;
        try { estadoInicial.planoPiso().clear(); } catch (UnsupportedOperationException e) { lanzo = true; }
        check(lanzo, "snapshot no permite modificar el plano");
        lanzo = false;
        try { estadoInicial.distritosCiudad().clear(); } catch (UnsupportedOperationException e) { lanzo = true; }
        check(lanzo, "snapshot no permite modificar los distritos");
        CeldaHospital[][] pl = new CeldaHospital[15][20];
        for (int f = 0; f < pl.length; f++) {
            String fila = estadoInicial.planoPiso().get(f);
            for (int c = 0; c < pl[f].length; c++) {
                pl[f][c] = new CeldaHospital(fila.charAt(c) == '#'
                        ? TipoCelda.PARED
                        : (fila.charAt(c) == '+' ? TipoCelda.PUERTA : TipoCelda.PASILLO));
            }
        }
        Enfermero en = new Enfermero("E", 30, 1, 11);
        int alcanzables = 0, libres = 0;
        for (int f = 0; f < 15; f++) for (int c = 0; c < 20; c++) if (pl[f][c].getTipo() != TipoCelda.PARED) {
            libres++;
            if (en.calcularRuta(new int[]{1, 11}, new int[]{f, c}, pl).size() > 0 || (f == 1 && c == 11)) alcanzables++;
        }
        check(libres == alcanzables, "plano conectado " + alcanzables + "/" + libres);
        List<int[]> r = en.calcularRuta(new int[]{1, 11}, new int[]{1, 5}, pl);
        check(r.size() == 6, "ruta triaje->quirofano 6 pasos");
        en.moverHacia(new int[]{0, 0}, pl); check(en.getPosicionActual()[0] == 1 && en.getPosicionActual()[1] == 11, "movimiento a PARED cancelado");
        Paciente pe = new Paciente("PE", 30, 5, 10, new String[0], 1, 11);
        en.asignar(pe, new int[]{1, 5}); en.ejecutarAccionTurno(pl);
        check(Arrays.equals(en.getPosicionActual(), new int[]{1, 9}) && Arrays.equals(pe.getUbicacionMatriz(), new int[]{1, 9}), "enfermero 2 celdas y mueve paciente");

        // Generador
        GrafoCiudad g2 = GrafoCiudad.construirGrafoPredeterminado();
        GeneradorEmergencias ge = new GeneradorEmergencias(g2, new Random(3));
        check(ge.intentarGenerarAccidente(1, false) != null, "accidente turno 1");
        check(ge.intentarGenerarAccidente(2, false) == null, "no en turno 2");
        check(ge.intentarGenerarAccidente(3, true) == null, "no si hay pendiente");
        Accidente a3 = ge.intentarGenerarAccidente(3, false);
        check(a3 != null && !a3.getDistrito().isEsCentroMedico(), "accidente en distrito no medico");
        boolean gravOk = true; for (int i = 0; i < 200; i++) { GeneradorEmergencias gg = new GeneradorEmergencias(GrafoCiudad.construirGrafoPredeterminado(), new Random(i)); int gr = gg.intentarGenerarAccidente(1, false).getPaciente().getNivelGravedad(); if (gr < 5 || gr > 9) gravOk = false; }
        check(gravOk, "gravedad 5-9");
        ge.setIntervaloTurnos(4); ge.aumentarDificultad(5); check(ge.getIntervaloTurnos() == 3, "dificultad intervalo");
        ge.aumentarDificultad(3); check(ge.getGravedadBase() == 6, "dificultad gravedad");
        ge.setIntervaloTurnos(2); ge.aumentarDificultad(5); check(ge.getIntervaloTurnos() == 2, "intervalo minimo 2");
        for (int i = 0; i < 10; i++) ge.aumentarDificultad(3); check(ge.getGravedadBase() == 9, "gravedad base maxima 9");

        // GestorTurnos
        RotacionTurnos rr = new RotacionTurnos(); Cirujano cc = new Cirujano("c", 1, 1, 1); Enfermero ee = new Enfermero("e", 1, 1, 1);
        rr.agregarPersonal(cc); rr.agregarPersonal(ee); cc.reducirEnergia(50);
        GestorTurnos gt = new GestorTurnos(rr, List.of(cc, ee));
        check(!gt.avanzarTurno() && cc.getEnergiaActual() == 50, "sin vuelta no restaura");
        check(gt.avanzarTurno() && cc.getEnergiaActual() == 100 && gt.getJornada() == 2, "vuelta: jornada y energia");

        // Partidas completas
        int partidasGO = 0, sinError = 0; int totalAlertas = 0;
        for (int seed = 0; seed < 60; seed++) {
            Auto ui = new Auto(seed % 2 == 0, seed);
            MotorJuego mj = new MotorJuego(ui, new Random(seed));
            try {
                int limite = 0;
                while (!mj.obtenerEstado().juegoTerminado() && limite++ < 80) mj.ejecutarTurno();
                sinError++;
                EstadoJuego estado = mj.obtenerEstado();
                if (estado.juegoTerminado()) {
                    partidasGO++;
                    check(estado.pacientesLlegados() >= 3 && estado.tasaSupervivencia() < 0.6,
                            "game over valido seed " + seed);
                    check(!mj.aplicarAccion(new AccionJugador.CiclarEmergencias(1)).aceptada(),
                            "rechaza acciones después de game over seed " + seed);
                }
                else check(estado.tasaSupervivencia() >= 0.6 || estado.pacientesLlegados() < 3, "sigue vivo con tasa ok seed " + seed);
                check(estado.emergenciasActivas() == estado.pacientesActivos().size(), "carrusel == activos seed " + seed);
                check(estado.pacientesFallecidos() <= estado.pacientesLlegados(), "muertos <= llegados");
                check(estado.pacientesActivos().stream().allMatch(paciente ->
                        paciente.posicion() != null && paciente.ritmoCardiaco() >= 0), "snapshot clínico válido seed " + seed);
                check(estado.ambulanciasEnCamino().stream().allMatch(v ->
                        !v.ruta().isEmpty() && v.turnosTotales() >= v.turnosRestantes()),
                        "snapshot de ambulancias válido seed " + seed);
                totalAlertas += ui.alertas;
            } catch (Throwable e) { System.out.println("EXCEPCION seed " + seed + ": " + e); e.printStackTrace(System.out); fallos++; }
        }
        System.out.println("partidas sin error: " + sinError + "/60, game over: " + partidasGO + ", alertas totales: " + totalAlertas);
        try {
            PruebasMotor.ejecutar();
            check(true, "derivaciones y recepción pendiente");
        } catch (Throwable e) {
            e.printStackTrace(System.out);
            check(false, "derivaciones y recepción pendiente");
        }
        System.out.println("OK=" + ok + " FALLOS=" + fallos);
        if (fallos > 0) {
            throw new AssertionError("Fallaron " + fallos + " comprobaciones.");
        }
    }
}
