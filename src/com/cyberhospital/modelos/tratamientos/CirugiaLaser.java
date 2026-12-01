package com.cyberhospital.modelos.tratamientos;

import com.cyberhospital.excepciones.QuirofanoOcupadoException;
import com.cyberhospital.modelos.personas.Paciente;
import com.cyberhospital.modelos.salas.Quirofano;

public class CirugiaLaser extends Tratamiento {
    public CirugiaLaser() {
        super("Cirugía Láser", 0);
    }

    @Override
    public boolean requiereQuirofano() {
        return true;
    }

    @Override
    public boolean requiereFarmacia() {
        return false;
    }

    @Override
    public void aplicarEfecto(Paciente p, Quirofano q) {
        if (q == null || q.isOcupado()) {
            throw new QuirofanoOcupadoException(q);
        }
        p.ajustarGravedad(-4);
    }
}
