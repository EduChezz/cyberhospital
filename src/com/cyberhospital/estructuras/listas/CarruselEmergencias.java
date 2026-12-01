package com.cyberhospital.estructuras.listas;

import com.cyberhospital.modelos.personas.Paciente;

public class CarruselEmergencias {
    private final ListaCircularDoble<Paciente> lista = new ListaCircularDoble<>();
    private int indiceFoco;

    /** Inserta a continuación del foco actual y mueve el foco al nuevo nodo. */
    public void agregarEmergencia(Paciente p) {
        boolean estabaVacia = lista.estaVacia();
        lista.agregarDespuesDeFoco(p);
        indiceFoco = estabaVacia ? 0 : indiceFoco + 1;
    }

    /** Quita el nodo foco y mueve el foco al siguiente. Si era el único, el foco queda null. */
    public Paciente eliminarEmergencia() {
        Paciente eliminado = lista.eliminarFoco();
        if (lista.estaVacia()) {
            indiceFoco = 0;
        } else {
            indiceFoco = indiceFoco % lista.getTamanio();
        }
        return eliminado;
    }

    /** Quita un paciente concreto y deja el foco donde estaba (salvo que fuera el foco). */
    public void eliminarPaciente(Paciente p) {
        if (lista.estaVacia() || !contiene(p)) {
            return;
        }
        Paciente original = lista.getFocoDato();
        if (original == p) {
            eliminarEmergencia();
            return;
        }
        irA(p);
        eliminarEmergencia();
        irA(original);
    }

    public Paciente ciclarDerecha() {
        Paciente p = lista.ciclarDerecha();
        if (p != null) {
            indiceFoco = (indiceFoco + 1) % lista.getTamanio();
        }
        return p;
    }

    public Paciente ciclarIzquierda() {
        Paciente p = lista.ciclarIzquierda();
        if (p != null) {
            indiceFoco = (indiceFoco - 1 + lista.getTamanio()) % lista.getTamanio();
        }
        return p;
    }

    public Paciente getFoco() {
        return lista.getFocoDato();
    }

    /** Posición del foco empezando en 1, para mostrar "2/4" en el HUD. */
    public int getPosicionFoco() {
        return lista.estaVacia() ? 0 : indiceFoco + 1;
    }

    public int getTamanio() {
        return lista.getTamanio();
    }

    public boolean estaVacia() {
        return lista.estaVacia();
    }

    /** Recorre la vuelta completa para dejar el foco exactamente donde estaba. */
    private boolean contiene(Paciente p) {
        boolean encontrado = false;
        for (int i = 0; i < lista.getTamanio(); i++) {
            if (lista.getFocoDato() == p) {
                encontrado = true;
            }
            lista.ciclarDerecha();
        }
        return encontrado;
    }

    private void irA(Paciente p) {
        for (int i = 0; i < lista.getTamanio() && lista.getFocoDato() != p; i++) {
            ciclarDerecha();
        }
    }
}
