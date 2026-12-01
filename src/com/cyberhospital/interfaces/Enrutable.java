package com.cyberhospital.interfaces;

import com.cyberhospital.modelos.hospital.CeldaHospital;

import java.util.List;

public interface Enrutable {
    int[] getPosicionActual();
    void moverHacia(int[] destino, CeldaHospital[][] plano);
    List<int[]> calcularRuta(int[] origen, int[] destino, CeldaHospital[][] plano);
}
