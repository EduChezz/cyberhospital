package com.cyberhospital.logica;

public record DerivacionPaciente(
        String pacienteId,
        String nombrePaciente,
        String hospitalDestino,
        int turno
) {
}
