package com.cyberhospital.modelos.salas;

import com.cyberhospital.estructuras.lineales.PilaBandejaQuirurgica;
import com.cyberhospital.estructuras.listas.ListaProtocolo;
import com.cyberhospital.excepciones.ProtocoloIncompletoException;
import com.cyberhospital.excepciones.QuirofanoOcupadoException;
import com.cyberhospital.modelos.personas.Paciente;

public class Quirofano extends Sala {
    private boolean ocupado;
    private PilaBandejaQuirurgica bandeja;
    private ListaProtocolo protocoloActivo;
    private Paciente pacienteActual;

    public Quirofano(String nombre, int fila, int col) {
        super(nombre, fila, col, 1);
    }

    @Override
    public char getSimbolo() {
        return 'Q';
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public PilaBandejaQuirurgica getBandeja() {
        return bandeja;
    }

    public ListaProtocolo getProtocoloActivo() {
        return protocoloActivo;
    }

    public Paciente getPacienteActual() {
        return pacienteActual;
    }

    public void iniciarCirugia(Paciente p) {
        if (ocupado) {
            throw new QuirofanoOcupadoException(this);
        }
        ocupado = true;
        pacienteActual = p;
        protocoloActivo = ListaProtocolo.estandar();
        bandeja = new PilaBandejaQuirurgica();
        bandeja.cargarEstandar();
    }

    public void finalizarCirugia() {
        if (!ocupado || protocoloActivo == null) {
            throw new IllegalStateException("No hay cirugía en curso");
        }
        if (!protocoloActivo.esCirugiaCompleta()) {
            throw new ProtocoloIncompletoException(protocoloActivo.getPasoActual().descripcion);
        }
        ocupado = false;
        pacienteActual = null;
    }

    /** Cierra la cirugía sin completarla (por ejemplo, si el paciente muere). */
    public void abortarCirugia() {
        ocupado = false;
        pacienteActual = null;
        protocoloActivo = null;
        bandeja = null;
    }
}
