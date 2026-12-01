package com.cyberhospital.estructuras.listas;

public class HistorialClinico {
    private final ListaDoble<EntradaHistorial> entradas = new ListaDoble<>();

    public HistorialClinico() {
        entradas.agregarAlFinal(new EntradaHistorial("Triaje Inicial", 0));
    }

    public void agregarIntervencion(String desc, int turno) {
        entradas.agregarAlFinal(new EntradaHistorial(desc, turno));
    }

    public boolean navegarAtras() {
        return entradas.navegarAtras();
    }

    public boolean navegarAdelante() {
        return entradas.navegarAdelante();
    }

    public EntradaHistorial getCursor() {
        return entradas.getDatoCursor();
    }
}
