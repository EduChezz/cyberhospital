package com.cyberhospital.ui;

import com.cyberhospital.modelos.EntidadHospitalaria;
import com.cyberhospital.modelos.hospital.CeldaHospital;
import com.cyberhospital.modelos.personas.Cirujano;
import com.cyberhospital.modelos.personas.Enfermero;
import com.cyberhospital.modelos.personas.Paciente;

import java.io.PrintStream;
import java.util.List;

public class RenderizadorMatriz {
    private final PrintStream out;

    public RenderizadorMatriz(PrintStream out) {
        this.out = out;
    }

    public static void limpiarPantalla(PrintStream out) {
        out.print("\033[H\033[2J");
        out.flush();
    }

    public void render(CeldaHospital[][] plano, List<EntidadHospitalaria> entidades) {
        int filas = plano.length;
        int cols = plano[0].length;
        char[][] dibujo = new char[filas][cols];
        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < cols; c++) {
                CeldaHospital celda = plano[f][c];
                switch (celda.getTipo()) {
                    case PARED -> dibujo[f][c] = '#';
                    case PASILLO -> dibujo[f][c] = '.';
                    case PUERTA -> dibujo[f][c] = '+';
                    case SALA -> dibujo[f][c] = celda.getSala() == null ? 'S' : celda.getSala().getSimbolo();
                }

            }
        }
        for (EntidadHospitalaria e : entidades) {
            if (e instanceof Paciente) {
                colocar(dibujo, e, 'P');
            }
        }
        for (EntidadHospitalaria e : entidades) {
            if (e instanceof Cirujano) {
                colocar(dibujo, e, 'C');
            } else if (e instanceof Enfermero) {
                colocar(dibujo, e, 'N');
            }
        }
        for (char[] fila : dibujo) {
            out.println(new String(fila));
        }
        out.println("# pared  . pasillo  + puerta  Q quirófano  T triaje  F farmacia  E ambulancias");
        out.println("C cirujano  N enfermero  P paciente");
    }

    public void render(List<String> filas) {
        for (String fila : filas) {
            out.println(fila);
        }
        out.println("# pared  . pasillo  + puerta  Q quirófano  T triaje  F farmacia  E ambulancias");
        out.println("C cirujano  N enfermero  P paciente");
    }

    private void colocar(char[][] dibujo, EntidadHospitalaria e, char simbolo) {
        int[] pos = e.getUbicacionMatriz();
        if (pos[0] >= 0 && pos[0] < dibujo.length && pos[1] >= 0 && pos[1] < dibujo[0].length) {
            dibujo[pos[0]][pos[1]] = simbolo;
        }
    }
}
