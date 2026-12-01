package com.cyberhospital.excepciones;

import com.cyberhospital.modelos.salas.Quirofano;

public class QuirofanoOcupadoException extends CyberHospitalException {
    private static final long serialVersionUID = 1L;

    public QuirofanoOcupadoException(Quirofano q) {
        super("OCUPADO: Quirófano " + (q == null ? "inexistente" : q.getId()) + " está en uso.");
    }
}
