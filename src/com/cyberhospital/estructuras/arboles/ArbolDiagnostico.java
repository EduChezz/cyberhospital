package com.cyberhospital.estructuras.arboles;

import com.cyberhospital.estructuras.lineales.Pila;
import com.cyberhospital.modelos.hospital.Diagnostico;
import com.cyberhospital.modelos.tratamientos.CirugiaLaser;
import com.cyberhospital.modelos.tratamientos.Nanobots;
import com.cyberhospital.modelos.tratamientos.SueroCriogenico;

public class ArbolDiagnostico {
    private NodoDiagnostico raiz;
    private NodoDiagnostico nodoActual;
    private final Pila<NodoDiagnostico> pilaDecisiones = new Pila<>();

    public ArbolDiagnostico() {
        construirArbolPredeterminado();
        nodoActual = raiz;
    }

    private void construirArbolPredeterminado() {
        NodoDiagnostico sepsis = hoja("Sepsis", new CirugiaLaser());
        NodoDiagnostico infeccion = hoja("Infección", new Nanobots());
        NodoDiagnostico infarto = hoja("Infarto Agudo", new CirugiaLaser());
        NodoDiagnostico contusion = hoja("Contusión", new SueroCriogenico());
        NodoDiagnostico frecuencia = pregunta("¿Frecuencia cardíaca > 120?", sepsis, infeccion);
        NodoDiagnostico dolor = pregunta("¿Dolor torácico?", infarto, contusion);
        raiz = pregunta("¿Temperatura > 39°C?", frecuencia, dolor);
    }

    private NodoDiagnostico hoja(String diagnostico, com.cyberhospital.modelos.tratamientos.Tratamiento tratamiento) {
        NodoDiagnostico nodo = new NodoDiagnostico();
        nodo.diagnostico = diagnostico;
        nodo.tratamientoRequerido = tratamiento;
        return nodo;
    }

    private NodoDiagnostico pregunta(String texto, NodoDiagnostico si, NodoDiagnostico no) {
        NodoDiagnostico nodo = new NodoDiagnostico();
        nodo.pregunta = texto;
        nodo.hijoIzq = si;
        nodo.hijoDer = no;
        return nodo;
    }

    public String getPreguntaActual() {
        if (nodoActual == null || nodoActual.esHoja()) {
            return null;
        }
        return nodoActual.pregunta;
    }

    public NodoResumen obtenerResumen() {
        return resumir(raiz);
    }

    private NodoResumen resumir(NodoDiagnostico nodo) {
        if (nodo == null) {
            return null;
        }
        return new NodoResumen(nodo.pregunta, nodo.diagnostico, nodo == nodoActual,
                resumir(nodo.hijoIzq), resumir(nodo.hijoDer));
    }

    public void responderSi() {
        bajar(true);
    }

    public void responderNo() {
        bajar(false);
    }

    private void bajar(boolean si) {
        if (nodoActual == null || nodoActual.esHoja()) {
            return;
        }
        pilaDecisiones.push(nodoActual);
        nodoActual = si ? nodoActual.hijoIzq : nodoActual.hijoDer;
    }

    public boolean diagnosticoCompleto() {
        return nodoActual != null && nodoActual.esHoja();
    }

    public Diagnostico obtenerDiagnostico() {
        if (!diagnosticoCompleto()) {
            throw new IllegalStateException("El recorrido todavía no llega a una hoja");
        }
        return new Diagnostico(nodoActual.diagnostico, "Resultado del árbol de decisión", nodoActual.tratamientoRequerido);
    }

    public boolean deshacerPaso() {
        if (pilaDecisiones.estaVacia()) {
            return false;
        }
        nodoActual = pilaDecisiones.pop();
        return true;
    }

    public void reiniciar() {
        nodoActual = raiz;
        while (!pilaDecisiones.estaVacia()) {
            pilaDecisiones.pop();
        }
    }

    public record NodoResumen(
            String pregunta,
            String diagnostico,
            boolean actual,
            NodoResumen si,
            NodoResumen no
    ) {
    }
}
