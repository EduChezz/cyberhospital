package com.cyberhospital.estructuras.listas;

public class EntradaHistorial {
    public String descripcion;
    public int turno;

    public EntradaHistorial(String descripcion, int turno) {
        this.descripcion = descripcion;
        this.turno = turno;
    }

    @Override
    public String toString() {
        return "T" + turno + " " + descripcion;
    }
}
