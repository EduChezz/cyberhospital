package com.cyberhospital.estructuras.listas;

import com.cyberhospital.modelos.personas.PersonalMedico;

public class RotacionTurnos {
    private final ListaCircularSimple<PersonalMedico> lista = new ListaCircularSimple<>();

    public void agregarPersonal(PersonalMedico medico) {
        lista.agregar(medico);
    }

    public void removerPersonal(PersonalMedico medico) {
        lista.eliminar(medico);
    }

    /** actual = actual.siguiente, sin condición de parada. */
    public PersonalMedico avanzarTurno() {
        return lista.avanzar();
    }

    public boolean completoVuelta() {
        return lista.completoVuelta();
    }

    public PersonalMedico getActual() {
        return lista.getActual();
    }

    public int getTamanio() {
        return lista.getTamanio();
    }

    public boolean estaVacia() {
        return lista.estaVacia();
    }
}
