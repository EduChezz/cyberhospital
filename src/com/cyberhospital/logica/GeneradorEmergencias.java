package com.cyberhospital.logica;

import com.cyberhospital.estructuras.grafos.GrafoCiudad;
import com.cyberhospital.estructuras.grafos.VerticeDistrito;
import com.cyberhospital.modelos.personas.Paciente;

import java.util.List;
import java.util.Locale;
import java.util.Random;

public class GeneradorEmergencias {
    private static final String[] NOMBRES = {
        "Juan Pérez", "María Gómez", "Luis Andrade", "Ana Torres", "Carlos Mora",
        "Lucía Vera", "Pedro Salazar", "Sofía León", "Diego Rojas", "Camila Núñez"
    };

    private final GrafoCiudad grafoCiudad;
    private final Random rng;
    private int intervaloTurnos = 2;
    private int gravedadBase = 5;
    private int ultimoTurnoGenerado = -1;

    public GeneradorEmergencias(GrafoCiudad grafoCiudad, Random rng) {
        this.grafoCiudad = grafoCiudad;
        this.rng = rng;
    }

    public int getIntervaloTurnos() {
        return intervaloTurnos;
    }

    public void setIntervaloTurnos(int intervaloTurnos) {
        this.intervaloTurnos = intervaloTurnos;
    }

    public int getGravedadBase() {
        return gravedadBase;
    }

    /**
     * Crea un accidente en el turno 1 y luego cada intervaloTurnos,
     * siempre que no haya otro accidente sin despachar.
     */
    public Accidente intentarGenerarAccidente(int turnoActual, boolean hayAccidentePendiente) {
        if (hayAccidentePendiente) {
            return null;
        }
        if (ultimoTurnoGenerado >= 0 && turnoActual - ultimoTurnoGenerado < intervaloTurnos) {
            return null;
        }
        List<VerticeDistrito> distritos = grafoCiudad.distritosNoMedicos();
        if (distritos.isEmpty()) {
            return null;
        }
        VerticeDistrito distrito = distritos.get(rng.nextInt(distritos.size()));
        VerticeDistrito vertice = grafoCiudad.colocarAccidente(distrito);
        ultimoTurnoGenerado = turnoActual;
        return new Accidente(crearPaciente(), distrito, vertice);
    }

    /** Cada 5 jornadas baja el intervalo en 1 (mínimo 2). Cada 3 jornadas sube la gravedad base en 1 (máximo 9). */
    public void aumentarDificultad(int jornada) {
        if (jornada % 5 == 0) {
            intervaloTurnos = Math.max(2, intervaloTurnos - 1);
        }
        if (jornada % 3 == 0) {
            gravedadBase = Math.min(9, gravedadBase + 1);
        }
    }

    private Paciente crearPaciente() {
        int gravedad = gravedadBase + rng.nextInt(9 - gravedadBase + 1);
        int tiempoVida = 10 + rng.nextInt(6);
        int tipo = rng.nextInt(4);
        boolean fiebre = tipo <= 1;
        double temperatura = fiebre ? 39.2 + rng.nextInt(18) / 10.0 : 36.5 + rng.nextInt(23) / 10.0;
        int frecuencia = tipo == 0 ? 125 + rng.nextInt(35) : 70 + rng.nextInt(41);
        boolean dolorToracico = tipo == 2;
        String[] sintomas = {
            String.format(Locale.US, "Temperatura: %.1f°C", temperatura),
            "Frecuencia cardíaca: " + frecuencia + " lpm",
            "Dolor torácico: " + (dolorToracico ? "sí" : "no")
        };
        String nombre = NOMBRES[rng.nextInt(NOMBRES.length)];
        return new Paciente(nombre, 18 + rng.nextInt(60), gravedad, tiempoVida, sintomas, 0, 0);
    }
}
