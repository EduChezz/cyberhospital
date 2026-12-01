package com.cyberhospital.modelos.tratamientos;

import com.cyberhospital.modelos.personas.Paciente;
import com.cyberhospital.modelos.salas.Quirofano;

public class SueroCriogenico extends Tratamiento {
    public static final int TURNOS_CONGELADO = 5;

    public SueroCriogenico() {
        super("Suero Criogénico", 1);
    }

    @Override
    public void aplicarEfecto(Paciente p, Quirofano q) {
        p.setTurnosCongelado(TURNOS_CONGELADO);
        p.ajustarGravedad(-1);
    }
}
