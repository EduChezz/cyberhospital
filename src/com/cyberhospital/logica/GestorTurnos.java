package com.cyberhospital.logica;

import com.cyberhospital.estructuras.listas.RotacionTurnos;
import com.cyberhospital.modelos.personas.PersonalMedico;

import java.util.List;

public class GestorTurnos {
    private final RotacionTurnos rotacionTurnos;
    private final List<PersonalMedico> personal;
    private int jornada = 1;
    private int turno = 0;

    public GestorTurnos(RotacionTurnos rotacionTurnos, List<PersonalMedico> personal) {
        this.rotacionTurnos = rotacionTurnos;
        this.personal = personal;
    }

    /**
     * Avanza la rotación. Solo si la llamada a avanzar() vuelve a caer en el nodo inicio,
     * sube la jornada y restaura la energía. Retorna true si empezó una jornada nueva.
     */
    public boolean avanzarTurno() {
        turno++;
        rotacionTurnos.avanzarTurno();
        if (rotacionTurnos.completoVuelta()) {
            jornada++;
            for (PersonalMedico medico : personal) {
                medico.restaurarEnergia();
            }
            return true;
        }
        return false;
    }

    public PersonalMedico getMedicoActivo() {
        return rotacionTurnos.getActual();
    }

    public int getJornada() {
        return jornada;
    }

    public int getTurno() {
        return turno;
    }
}
