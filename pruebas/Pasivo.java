import com.cyberhospital.logica.*;
import com.cyberhospital.ui.*;
import java.io.*;
import java.util.*;
public class Pasivo {
    public static void main(String[] a) {
        int go = 0;
        int fallos = 0;
        for (int seed = 0; seed < 20; seed++) {
            Pruebas.Auto ui = new Pruebas.Auto(true, seed) {
                @Override public AccionJugador decidirAtencion(int n) {
                    return new AccionJugador.DecidirAtencion(false);
                }
            };
            MotorJuego m = new MotorJuego(ui, new Random(seed));
            int t = 0; while (!m.obtenerEstado().juegoTerminado() && t++ < 100) m.ejecutarTurno();
            EstadoJuego estado = m.obtenerEstado();
            if (estado.juegoTerminado()) go++;
            if (estado.juegoTerminado()
                    && m.aplicarAccion(new AccionJugador.CiclarEmergencias(1)).aceptada()) {
                fallos++;
                System.out.println("FALLO: se aceptó una acción después de GAME OVER seed " + seed);
            }
            if (!estado.juegoTerminado() || estado.pacientesLlegados() < MotorJuego.MIN_LLEGADOS_GAME_OVER
                    || estado.tasaSupervivencia() >= MotorJuego.UMBRAL_MINIMO
                    || estado.pacientesFallecidos() > estado.pacientesLlegados()
                    || estado.emergenciasActivas() != estado.pacientesActivos().size()) {
                fallos++;
                System.out.println("FALLO: estado pasivo incoherente seed " + seed);
            }
            if (seed < 3) System.out.println("pasivo seed " + seed + " turnos=" + estado.turnoActual() + " llegados=" + estado.pacientesLlegados() + " muertos=" + estado.pacientesFallecidos() + " tasa=" + estado.tasaSupervivencia() + " GO=" + estado.juegoTerminado() + " alertas=" + ui.alertas);
        }
        System.out.println("pasivo: game over en " + go + "/20");
        if (fallos > 0) {
            throw new AssertionError("Fallaron " + fallos + " partidas pasivas.");
        }
    }
}
