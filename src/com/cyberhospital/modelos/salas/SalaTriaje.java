package com.cyberhospital.modelos.salas;

import com.cyberhospital.estructuras.lineales.ColaTriaje;
import com.cyberhospital.estructuras.lineales.NodoTriaje;
import com.cyberhospital.modelos.personas.Paciente;

public class SalaTriaje extends Sala {
    private final ColaTriaje colaEspera = new ColaTriaje();

    public SalaTriaje(String nombre, int fila, int col) {
        super(nombre, fila, col, 3);
    }

    @Override
    public char getSimbolo() {
        return 'T';
    }

    public ColaTriaje getColaEspera() {
        return colaEspera;
    }

    public boolean estaLlena() {
        return colaEspera.getTamanio() >= capacidad;
    }

    public void recibirPaciente(Paciente p, int tiempoBase) {
        if (estaLlena()) {
            throw new IllegalStateException("La sala de triaje está llena");
        }
        colaEspera.enqueue(new NodoTriaje(p, tiempoBase));
    }

    public Paciente atenderSiguiente() {
        return colaEspera.dequeue();
    }
}
