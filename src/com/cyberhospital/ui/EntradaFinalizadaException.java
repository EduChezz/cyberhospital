package com.cyberhospital.ui;

public class EntradaFinalizadaException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public EntradaFinalizadaException() {
        super("La entrada del jugador se cerró.");
    }
}
