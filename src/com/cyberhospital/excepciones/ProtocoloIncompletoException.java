package com.cyberhospital.excepciones;

public class ProtocoloIncompletoException extends CyberHospitalException {
    private static final long serialVersionUID = 1L;

    public ProtocoloIncompletoException(String paso) {
        super("PROTOCOLO: Debe completarse el paso '" + paso + "' antes de avanzar.");
    }
}
