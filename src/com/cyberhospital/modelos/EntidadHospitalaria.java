package com.cyberhospital.modelos;

import java.util.UUID;

public abstract class EntidadHospitalaria {
    protected String id;
    protected String nombre;
    protected int[] ubicacionMatriz;

    public EntidadHospitalaria(String nombre, int fila, int col) {
        this.id = UUID.randomUUID().toString();
        this.nombre = nombre;
        this.ubicacionMatriz = new int[] {fila, col};
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int[] getUbicacionMatriz() {
        return new int[] {ubicacionMatriz[0], ubicacionMatriz[1]};
    }

    public void setUbicacionMatriz(int fila, int col) {
        ubicacionMatriz[0] = fila;
        ubicacionMatriz[1] = col;
    }
}
