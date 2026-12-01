package com.cyberhospital.modelos.personas;

import com.cyberhospital.modelos.EntidadHospitalaria;

public abstract class Persona extends EntidadHospitalaria {
    protected int edad;

    public Persona(String nombre, int edad, int fila, int col) {
        super(nombre, fila, col);
        this.edad = edad;
    }

    public int getEdad() {
        return edad;
    }
}
