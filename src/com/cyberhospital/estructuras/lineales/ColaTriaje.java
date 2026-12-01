package com.cyberhospital.estructuras.lineales;

import com.cyberhospital.excepciones.PacienteCriticoException;
import com.cyberhospital.modelos.personas.Paciente;

import java.util.ArrayList;
import java.util.List;

public class ColaTriaje {
    private final Cola<NodoTriaje> cola = new Cola<>();
    private final List<Paciente> fallecidosRecientes = new ArrayList<>();

    public void enqueue(NodoTriaje nodo) {
        cola.enqueue(nodo);
    }

    public Paciente dequeue() {
        return cola.dequeue().paciente;
    }

    public boolean estaVacia() {
        return cola.estaVacia();
    }

    public int getTamanio() {
        return cola.getTamanio();
    }

    /** Quita a un paciente concreto de la fila (por ejemplo, si murió). */
    public void quitar(Paciente paciente) {
        List<NodoTriaje> restantes = new ArrayList<>();
        for (NodoTriaje nodo : cola.comoLista()) {
            if (nodo.paciente != paciente) {
                restantes.add(nodo);
            }
        }
        cola.reemplazar(restantes);
    }

    /** Turnos de espera restantes de un paciente, o -1 si no está en la fila. */
    public int tiempoDe(Paciente paciente) {
        for (NodoTriaje nodo : cola.comoLista()) {
            if (nodo.paciente == paciente) {
                return nodo.tiempoEsperaRestante;
            }
        }
        return -1;
    }

    public int tiempoFrente() {
        if (cola.estaVacia()) {
            return 0;
        }
        return cola.peek().tiempoEsperaRestante;
    }

    public List<Paciente> retirarFallecidosRecientes() {
        List<Paciente> copia = new ArrayList<>(fallecidosRecientes);
        fallecidosRecientes.clear();
        return copia;
    }

    /**
     * Baja el tiempo de toda la fila. La primera vez en cero escala y recarga.
     * La segunda vez saca al paciente. Lanza después de actualizar a todos.
     */
    public void decrementarTodos() {
        List<NodoTriaje> siguen = new ArrayList<>();
        Paciente primerCritico = null;
        for (NodoTriaje nodo : cola.comoLista()) {
            nodo.tiempoEsperaRestante--;
            if (nodo.tiempoEsperaRestante > 0) {
                siguen.add(nodo);
                continue;
            }
            if (!nodo.yaEscalado) {
                nodo.paciente.ajustarGravedad(2);
                nodo.yaEscalado = true;
                nodo.tiempoEsperaRestante = 3;
                if (primerCritico == null) {
                    primerCritico = nodo.paciente;
                }
                siguen.add(nodo);
            } else {
                fallecidosRecientes.add(nodo.paciente);
            }
        }
        cola.reemplazar(siguen);
        if (primerCritico != null) {
            throw new PacienteCriticoException(primerCritico, "la espera de triaje se agotó");
        }
    }
}
