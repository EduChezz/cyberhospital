package com.cyberhospital.interfaces;

import com.cyberhospital.modelos.hospital.SignoVital;

public interface Monitoreable {
    SignoVital[] obtenerHistorialSignos();
    void registrarSignoVital(SignoVital sv);
    boolean detectarParoCardiaco();
}
