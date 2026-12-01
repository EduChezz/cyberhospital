package com.cyberhospital.estructuras.arboles;

import com.cyberhospital.modelos.tratamientos.Tratamiento;

public class NodoDiagnostico {
    public String pregunta;
    public NodoDiagnostico hijoIzq;
    public NodoDiagnostico hijoDer;
    public String diagnostico;
    public Tratamiento tratamientoRequerido;

    public boolean esHoja() {
        return hijoIzq == null && hijoDer == null;
    }
}
