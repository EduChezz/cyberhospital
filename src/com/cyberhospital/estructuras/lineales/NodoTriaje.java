package com.cyberhospital.estructuras.lineales;

import com.cyberhospital.excepciones.PacienteCriticoException;
import com.cyberhospital.modelos.personas.Paciente;

import java.util.ArrayList;
import java.util.List;

public class NodoTriaje {
    public Paciente paciente;
    public int tiempoEsperaRestante;
    public boolean yaEscalado;

    public NodoTriaje(Paciente paciente, int tiempoEsperaRestante) {
        this.paciente = paciente;
        this.tiempoEsperaRestante = tiempoEsperaRestante;
    }
}
