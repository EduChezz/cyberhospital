package com.cyberhospital.modelos.personas;

import com.cyberhospital.estructuras.lineales.PilaBandejaQuirurgica;
import com.cyberhospital.estructuras.listas.ListaProtocolo;
import com.cyberhospital.estructuras.listas.NodoPaso;
import com.cyberhospital.modelos.hospital.CeldaHospital;

import java.util.EmptyStackException;

public class Cirujano extends PersonalMedico {
    private ListaProtocolo protocoloActivo;
    private PilaBandejaQuirurgica bandeja;
    private int pasosEsteTurno;
    private String ultimoInstrumento = "";

    public Cirujano(String nombre, int edad, int fila, int col) {
        super(nombre, edad, fila, col, 3);
    }

    public void asignarCirugia(ListaProtocolo protocolo, PilaBandejaQuirurgica bandeja) {
        this.protocoloActivo = protocolo;
        this.bandeja = bandeja;
    }

    public int getPasosEsteTurno() {
        return pasosEsteTurno;
    }

    public String getUltimoInstrumento() {
        return ultimoInstrumento;
    }

    @Override
    public void ejecutarAccionTurno(CeldaHospital[][] plano) {
        pasosEsteTurno = 0;
        ultimoInstrumento = "";
        if (protocoloActivo == null || protocoloActivo.esCirugiaCompleta()) {
            return;
        }
        while (pasosEsteTurno < velocidadAccion && !protocoloActivo.esCirugiaCompleta()) {
            if (energiaActual < 10) {
                break;
            }
            NodoPaso paso = protocoloActivo.getPasoActual();
            if (paso.requiereInstrumento) {
                try {
                    ultimoInstrumento = bandeja.pop();
                } catch (EmptyStackException ex) {
                    break;
                }
            }
            protocoloActivo.completarPasoActual();
            protocoloActivo.avanzarPaso();
            reducirEnergia(10);
            pasosEsteTurno++;
        }
    }
}
