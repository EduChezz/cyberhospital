package com.cyberhospital.modelos.tratamientos;

import com.cyberhospital.modelos.personas.Paciente;
import com.cyberhospital.modelos.salas.Quirofano;

public abstract class Tratamiento {
    protected String nombre;
    protected int costoRecurso;

    protected Tratamiento(String nombre, int costoRecurso) {
        this.nombre = nombre;
        this.costoRecurso = costoRecurso;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCostoRecurso() {
        return costoRecurso;
    }

    /** true si el paciente debe pasar por el quirófano. */
    public boolean requiereQuirofano() {
        return false;
    }

    /** true si el tratamiento gasta stock de la farmacia. */
    public boolean requiereFarmacia() {
        return true;
    }

    /** El tratamiento no consulta al motor: el motor le pasa el quirófano. */
    public abstract void aplicarEfecto(Paciente p, Quirofano q);
}
