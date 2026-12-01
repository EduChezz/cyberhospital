package com.cyberhospital.modelos.hospital;

import com.cyberhospital.modelos.tratamientos.Tratamiento;

public class Diagnostico {
    private String nombre;
    private String descripcion;
    private Tratamiento tratamiento;

    public Diagnostico(String nombre, String descripcion, Tratamiento tratamiento) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tratamiento = tratamiento;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public Tratamiento getTratamiento() {
        return tratamiento;
    }
}
