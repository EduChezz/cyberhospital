package com.cyberhospital.modelos.personas;

import com.cyberhospital.estructuras.listas.HistorialClinico;
import com.cyberhospital.interfaces.Monitoreable;
import com.cyberhospital.modelos.hospital.Diagnostico;
import com.cyberhospital.modelos.hospital.SignoVital;

public class Paciente extends Persona implements Monitoreable {
    private int nivelGravedad;
    private int tiempoVidaRestante;
    private String[] sintomas;
    private SignoVital[] historialSignos;
    private int cabeza;
    private int lecturas;
    private HistorialClinico historialClinico;
    private Diagnostico diagnostico;
    private int turnosCongelado;
    private boolean vivo = true;

    public Paciente(String nombre, int edad, int gravedad, int tiempoVida, String[] sintomas, int fila, int col) {
        super(nombre, edad, fila, col);
        this.nivelGravedad = clamp(gravedad);
        this.tiempoVidaRestante = tiempoVida;
        this.sintomas = sintomas;
        this.historialSignos = new SignoVital[8];
        this.cabeza = 0;
        this.historialClinico = new HistorialClinico();
    }

    public int getNivelGravedad() {
        return nivelGravedad;
    }

    public int getTiempoVidaRestante() {
        return tiempoVidaRestante;
    }

    public int getTurnosCongelado() {
        return turnosCongelado;
    }

    public void setTurnosCongelado(int turnos) {
        this.turnosCongelado = Math.max(0, turnos);
    }

    public void consumirCongelado() {
        if (turnosCongelado > 0) {
            turnosCongelado--;
        }
    }

    public boolean isVivo() {
        return vivo;
    }

    public void morir() {
        vivo = false;
        tiempoVidaRestante = 0;
    }

    public String[] getSintomas() {
        return sintomas.clone();
    }

    public HistorialClinico getHistorialClinico() {
        return historialClinico;
    }

    public Diagnostico getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(Diagnostico diagnostico) {
        this.diagnostico = diagnostico;
    }

    public void ajustarGravedad(int delta) {
        nivelGravedad = clamp(nivelGravedad + delta);
    }

    public void restarVida(int cantidad) {
        tiempoVidaRestante -= cantidad;
    }

    private int clamp(int valor) {
        return Math.max(1, Math.min(10, valor));
    }

    @Override
    public SignoVital[] obtenerHistorialSignos() {
        return historialSignos.clone();
    }

    @Override
    public void registrarSignoVital(SignoVital sv) {
        historialSignos[cabeza] = sv;
        cabeza = (cabeza + 1) % 8;
        if (lecturas < 8) {
            lecturas++;
        }
    }

    @Override
    public boolean detectarParoCardiaco() {
        if (lecturas < 3) {
            return false;
        }
        int idx2 = (cabeza - 1 + 8) % 8;
        int idx1 = (cabeza - 2 + 8) % 8;
        int idx0 = (cabeza - 3 + 8) % 8;
        SignoVital a = historialSignos[idx0];
        SignoVital b = historialSignos[idx1];
        SignoVital c = historialSignos[idx2];
        if (a == null || b == null || c == null) {
            return false;
        }
        return c.getRitmoCardiaco() < b.getRitmoCardiaco()
                && b.getRitmoCardiaco() < a.getRitmoCardiaco();
    }
}
