package com.cyberhospital.estructuras.listas;

import com.cyberhospital.excepciones.ProtocoloIncompletoException;

public class NodoPaso {
    public String descripcion;
    public boolean completado;
    public boolean requiereInstrumento;
    public NodoPaso siguiente;

    public NodoPaso(String descripcion, boolean requiereInstrumento) {
        this.descripcion = descripcion;
        this.requiereInstrumento = requiereInstrumento;
    }
}
