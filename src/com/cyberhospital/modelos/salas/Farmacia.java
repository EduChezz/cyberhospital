package com.cyberhospital.modelos.salas;

import java.util.HashMap;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

public class Farmacia extends Sala {
    private final Map<String, Integer> inventarioMedicamentos = new HashMap<>();

    public Farmacia(String nombre, int fila, int col) {
        super(nombre, fila, col, 1);
    }

    @Override
    public char getSimbolo() {
        return 'F';
    }

    public void agregarStock(String medicamento, int cantidad) {
        Objects.requireNonNull(medicamento, "El nombre del medicamento es obligatorio.");
        if (cantidad < 0) {
            throw new IllegalArgumentException("La cantidad de stock no puede ser negativa.");
        }
        inventarioMedicamentos.merge(medicamento, cantidad, Integer::sum);
    }

    public int getStock(String medicamento) {
        return inventarioMedicamentos.getOrDefault(medicamento, 0);
    }

    public boolean tieneStock(String medicamento) {
        return getStock(medicamento) > 0;
    }

    /** Gasta una unidad. Retorna false si no había stock. */
    public boolean consumir(String medicamento) {
        Objects.requireNonNull(medicamento, "El nombre del medicamento es obligatorio.");
        if (!tieneStock(medicamento)) {
            return false;
        }
        inventarioMedicamentos.put(medicamento, getStock(medicamento) - 1);
        return true;
    }

    public Map<String, Integer> getInventarioMedicamentos() {
        return Collections.unmodifiableMap(inventarioMedicamentos);
    }
}
