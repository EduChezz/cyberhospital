package com.cyberhospital.logica;

import java.util.List;

public record OpcionesDespacho(
        String paciente,
        String distrito,
        List<String> ruta,
        int minutos,
        int turnos,
        int ambulanciasDisponibles
) {
    public OpcionesDespacho {
        ruta = List.copyOf(ruta);
    }
}
