package com.cyberhospital.modelos.personas;

import com.cyberhospital.estructuras.lineales.Cola;
import com.cyberhospital.interfaces.Enrutable;
import com.cyberhospital.modelos.hospital.CeldaHospital;
import com.cyberhospital.modelos.hospital.SignoVital;
import com.cyberhospital.modelos.hospital.TipoCelda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Enfermero extends PersonalMedico implements Enrutable {
    private static final int[][] DIRECCIONES = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};

    private Paciente pacienteAsignado;
    private int[] destino;
    private int turnoActual;

    public Enfermero(String nombre, int edad, int fila, int col) {
        super(nombre, edad, fila, col, 2);
    }

    public void asignar(Paciente paciente, int[] destino) {
        this.pacienteAsignado = paciente;
        this.destino = new int[] {destino[0], destino[1]};
    }

    public void liberar() {
        pacienteAsignado = null;
        destino = null;
    }

    public boolean estaOcupado() {
        return pacienteAsignado != null;
    }

    public Paciente getPacienteAsignado() {
        return pacienteAsignado;
    }

    public void setTurnoActual(int turno) {
        this.turnoActual = turno;
    }

    public boolean llegoADestino() {
        return destino != null && ubicacionMatriz[0] == destino[0] && ubicacionMatriz[1] == destino[1];
    }

    @Override
    public int[] getPosicionActual() {
        return getUbicacionMatriz();
    }

    @Override
    public List<int[]> calcularRuta(int[] origen, int[] destino, CeldaHospital[][] plano) {
        List<int[]> ruta = new ArrayList<>();
        int filas = plano.length;
        int cols = plano[0].length;
        if (!dentro(destino, filas, cols) || !dentro(origen, filas, cols)
                || plano[destino[0]][destino[1]].getTipo() == TipoCelda.PARED
                || (origen[0] == destino[0] && origen[1] == destino[1])) {
            return ruta;
        }
        int[][][] previo = new int[filas][cols][];
        boolean[][] visitado = new boolean[filas][cols];
        Cola<int[]> cola = new Cola<>();
        cola.enqueue(origen);
        visitado[origen[0]][origen[1]] = true;
        boolean encontrado = false;
        while (!cola.estaVacia() && !encontrado) {
            int[] actual = cola.dequeue();
            for (int[] d : DIRECCIONES) {
                int f = actual[0] + d[0];
                int c = actual[1] + d[1];
                if (!dentro(new int[] {f, c}, filas, cols) || visitado[f][c]
                        || plano[f][c].getTipo() == TipoCelda.PARED) {
                    continue;
                }
                visitado[f][c] = true;
                previo[f][c] = actual;
                if (f == destino[0] && c == destino[1]) {
                    encontrado = true;
                    break;
                }
                cola.enqueue(new int[] {f, c});
            }
        }
        if (!encontrado) {
            return ruta;
        }
        int[] cursor = new int[] {destino[0], destino[1]};
        while (!(cursor[0] == origen[0] && cursor[1] == origen[1])) {
            ruta.add(cursor);
            cursor = previo[cursor[0]][cursor[1]];
        }
        Collections.reverse(ruta);
        return ruta;
    }

    /** Da un solo paso hacia el destino. Si la celda siguiente es PARED o no hay ruta, se cancela. */
    @Override
    public void moverHacia(int[] destino, CeldaHospital[][] plano) {
        List<int[]> ruta = calcularRuta(ubicacionMatriz, destino, plano);
        if (ruta.isEmpty()) {
            return;
        }
        int[] paso = ruta.get(0);
        if (plano[paso[0]][paso[1]].getTipo() == TipoCelda.PARED) {
            return;
        }
        setUbicacionMatriz(paso[0], paso[1]);
        if (pacienteAsignado != null) {
            pacienteAsignado.setUbicacionMatriz(paso[0], paso[1]);
        }
    }

    @Override
    public void ejecutarAccionTurno(CeldaHospital[][] plano) {
        if (pacienteAsignado == null || destino == null) {
            return;
        }
        pacienteAsignado.registrarSignoVital(new SignoVital(80, 120, 98, turnoActual));
        for (int i = 0; i < velocidadAccion && !llegoADestino(); i++) {
            moverHacia(destino, plano);
        }
    }

    private boolean dentro(int[] p, int filas, int cols) {
        return p[0] >= 0 && p[0] < filas && p[1] >= 0 && p[1] < cols;
    }
}
