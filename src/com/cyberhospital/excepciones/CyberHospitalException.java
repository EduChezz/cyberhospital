package com.cyberhospital.excepciones;

public class CyberHospitalException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public CyberHospitalException(String mensaje) {
        super(mensaje);
    }
}
