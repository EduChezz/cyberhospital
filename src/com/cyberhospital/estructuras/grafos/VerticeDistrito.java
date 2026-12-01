package com.cyberhospital.estructuras.grafos;

import java.util.Objects;

public class VerticeDistrito {
    private final String id;
    private final String nombre;
    private final boolean esCentroMedico;

    public VerticeDistrito(String id, String nombre, boolean esCentroMedico) {
        this.id = id;
        this.nombre = nombre;
        this.esCentroMedico = esCentroMedico;
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public boolean isEsCentroMedico() {
        return esCentroMedico;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof VerticeDistrito otro)) {
            return false;
        }
        return id.equals(otro.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
