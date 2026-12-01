package com.cyberhospital.modelos.hospital;

import com.cyberhospital.modelos.salas.Sala;

public class CeldaHospital {
    private TipoCelda tipo;
    private Sala sala;
    private boolean ocupada;

    public CeldaHospital(TipoCelda tipo) {
        this.tipo = tipo;
    }

    public TipoCelda getTipo() {
        return tipo;
    }

    public void setTipo(TipoCelda tipo) {
        this.tipo = tipo;
    }

    public Sala getSala() {
        return sala;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public boolean isOcupada() {
        return ocupada;
    }

    public void setOcupada(boolean ocupada) {
        this.ocupada = ocupada;
    }
}
