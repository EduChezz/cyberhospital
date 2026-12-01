package com.cyberhospital.modelos.personas;

import com.cyberhospital.modelos.hospital.CeldaHospital;

public abstract class PersonalMedico extends Persona {
    protected int velocidadAccion;
    protected int energiaActual;

    public PersonalMedico(String nombre, int edad, int fila, int col, int velocidadAccion) {
        super(nombre, edad, fila, col);
        this.velocidadAccion = velocidadAccion;
        this.energiaActual = 100;
    }

    public int getEnergiaActual() {
        return energiaActual;
    }

    public int getVelocidadAccion() {
        return velocidadAccion;
    }

    public void reducirEnergia(int cantidad) {
        energiaActual = Math.max(0, energiaActual - cantidad);
    }

    public void restaurarEnergia() {
        energiaActual = 100;
    }

    public abstract void ejecutarAccionTurno(CeldaHospital[][] plano);
}
