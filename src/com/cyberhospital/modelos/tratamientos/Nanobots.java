package com.cyberhospital.modelos.tratamientos;

import com.cyberhospital.modelos.hospital.SignoVital;
import com.cyberhospital.modelos.personas.Paciente;
import com.cyberhospital.modelos.salas.Quirofano;

public class Nanobots extends Tratamiento {
    public Nanobots() {
        super("Nanobots", 1);
    }

    @Override
    public void aplicarEfecto(Paciente p, Quirofano q) {
        for (int i = 0; i < 3; i++) {
            p.registrarSignoVital(new SignoVital(80, 120, 98, 0));
        }
    }
}
