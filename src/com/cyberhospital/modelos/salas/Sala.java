package com.cyberhospital.modelos.salas;

import com.cyberhospital.modelos.EntidadHospitalaria;

public abstract class Sala extends EntidadHospitalaria {
    protected int capacidad;

    protected Sala(String nombre, int fila, int col, int capacidad) {
        super(nombre, fila, col);
        this.capacidad = capacidad;
    }

    public int getCapacidad() {
        return capacidad;
    }

    /** Letra con la que se dibuja la sala en el plano de consola. */
    public abstract char getSimbolo();
}
