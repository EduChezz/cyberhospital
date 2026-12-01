package com.cyberhospital.estructuras.grafos;

public class AristaRuta {
    private final VerticeDistrito origen;
    private final VerticeDistrito destino;
    private final int pesoMinutos;

    public AristaRuta(VerticeDistrito origen, VerticeDistrito destino, int pesoMinutos) {
        this.origen = origen;
        this.destino = destino;
        this.pesoMinutos = pesoMinutos;
    }

    public VerticeDistrito getOrigen() {
        return origen;
    }

    public VerticeDistrito getDestino() {
        return destino;
    }

    public int getPesoMinutos() {
        return pesoMinutos;
    }
}
