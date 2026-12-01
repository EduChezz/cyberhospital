package com.cyberhospital.modelos.salas;

public class EstacionAmbulancias extends Sala {
    private int ambulanciasDisponibles;

    public EstacionAmbulancias(String nombre, int fila, int col, int unidades) {
        super(nombre, fila, col, unidades);
        this.ambulanciasDisponibles = unidades;
    }

    @Override
    public char getSimbolo() {
        return 'E';
    }

    public int getAmbulanciasDisponibles() {
        return ambulanciasDisponibles;
    }

    public boolean hayUnidades() {
        return ambulanciasDisponibles > 0;
    }

    public void despachar() {
        if (ambulanciasDisponibles <= 0) {
            throw new IllegalStateException("No hay ambulancias disponibles");
        }
        ambulanciasDisponibles--;
    }

    public void regresar() {
        if (ambulanciasDisponibles < capacidad) {
            ambulanciasDisponibles++;
        }
    }
}
