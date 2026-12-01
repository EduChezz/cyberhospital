package com.cyberhospital.excepciones;

import com.cyberhospital.modelos.personas.Paciente;

public class PacienteCriticoException extends CyberHospitalException {
    private static final long serialVersionUID = 1L;

    public PacienteCriticoException(Paciente p) {
        super("CRÍTICO: Paciente " + p.getNombre() + " — paro cardíaco inminente.");
    }

    public PacienteCriticoException(Paciente p, String detalle) {
        super("CRÍTICO: Paciente " + p.getNombre() + " — " + detalle);
    }
}
