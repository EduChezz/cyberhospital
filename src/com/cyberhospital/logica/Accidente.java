package com.cyberhospital.logica;

import com.cyberhospital.estructuras.grafos.VerticeDistrito;
import com.cyberhospital.modelos.personas.Paciente;

/** Un accidente sin despachar: el paciente y el vértice dinámico del grafo. */
public class Accidente {
    private final Paciente paciente;
    private final VerticeDistrito distrito;
    private final VerticeDistrito vertice;

    public Accidente(Paciente paciente, VerticeDistrito distrito, VerticeDistrito vertice) {
        this.paciente = paciente;
        this.distrito = distrito;
        this.vertice = vertice;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public VerticeDistrito getDistrito() {
        return distrito;
    }

    public VerticeDistrito getVertice() {
        return vertice;
    }
}
