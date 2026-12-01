package com.cyberhospital.web;

import com.cyberhospital.logica.EstadoJuego;
import com.cyberhospital.logica.OpcionesDespacho;

import java.util.List;

public record EstadoWeb(
        EstadoJuego estado,
        String fase,
        String prompt,
        String mensaje,
        String alerta,
        OpcionesDespacho despacho,
        int pacientesEnTriaje,
        List<String> eventos,
        String error
) {
    public EstadoWeb {
        eventos = List.copyOf(eventos);
    }
}
