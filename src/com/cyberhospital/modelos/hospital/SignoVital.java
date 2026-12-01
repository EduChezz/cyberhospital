package com.cyberhospital.modelos.hospital;

public class SignoVital {
    private int ritmoCardiaco;
    private int presion;
    private int oxigenacion;
    private int turnoRegistro;

    public SignoVital(int ritmoCardiaco, int presion, int oxigenacion, int turnoRegistro) {
        this.ritmoCardiaco = ritmoCardiaco;
        this.presion = presion;
        this.oxigenacion = oxigenacion;
        this.turnoRegistro = turnoRegistro;
    }

    public int getRitmoCardiaco() {
        return ritmoCardiaco;
    }

    public int getPresion() {
        return presion;
    }

    public int getOxigenacion() {
        return oxigenacion;
    }

    public int getTurnoRegistro() {
        return turnoRegistro;
    }
}
