package com.cyberhospital.estructuras.listas;

import com.cyberhospital.excepciones.ProtocoloIncompletoException;

import java.util.ArrayList;
import java.util.List;

public class ListaProtocolo {
    private NodoPaso cabeza;
    private NodoPaso pasoActual;

    public static ListaProtocolo estandar() {
        ListaProtocolo lista = new ListaProtocolo();
        lista.agregar("Anestesia", false);
        lista.agregar("Incisión Láser", true);
        lista.agregar("Extracción", true);
        lista.agregar("Sutura", true);
        return lista;
    }

    public void agregar(String descripcion, boolean requiereInstrumento) {
        NodoPaso nuevo = new NodoPaso(descripcion, requiereInstrumento);
        if (cabeza == null) {
            cabeza = nuevo;
            pasoActual = nuevo;
            return;
        }
        NodoPaso actual = cabeza;
        while (actual.siguiente != null) {
            actual = actual.siguiente;
        }
        actual.siguiente = nuevo;
    }

    public NodoPaso getPasoActual() {
        return pasoActual;
    }

    public List<PasoResumen> obtenerResumenPasos() {
        List<PasoResumen> pasos = new ArrayList<>();
        for (NodoPaso paso = cabeza; paso != null; paso = paso.siguiente) {
            pasos.add(new PasoResumen(paso.descripcion, paso.completado,
                    paso.requiereInstrumento, paso == pasoActual));
        }
        return List.copyOf(pasos);
    }

    public void completarPasoActual() {
        if (pasoActual != null) {
            pasoActual.completado = true;
        }
    }

    public void avanzarPaso() {
        if (pasoActual == null) {
            return;
        }
        if (!pasoActual.completado) {
            throw new ProtocoloIncompletoException(pasoActual.descripcion);
        }
        pasoActual = pasoActual.siguiente;
    }

    public boolean esCirugiaCompleta() {
        return pasoActual == null;
    }

    public record PasoResumen(
            String descripcion,
            boolean completado,
            boolean requiereInstrumento,
            boolean actual
    ) {
    }
}
