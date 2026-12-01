package com.cyberhospital.logica;

import com.cyberhospital.estructuras.arboles.ArbolDiagnostico;
import com.cyberhospital.estructuras.listas.ListaProtocolo;

import java.util.List;

public record EstadoJuego(
        int turnoActual,
        int jornada,
        boolean juegoTerminado,
        String medicoActivo,
        int energiaMedicoActivo,
        int pacientesLlegados,
        int pacientesFallecidos,
        double tasaSupervivencia,
        List<String> planoPiso,
        int pacientesEnTriaje,
        int capacidadTriaje,
        int ambulanciasDisponibles,
        int stockNanobots,
        int stockSuero,
        int pacientesPendientesRecepcion,
        int emergenciasActivas,
        int posicionEmergenciaEnFoco,
        PacienteResumen emergenciaEnFoco,
        PacienteResumen pacienteEnDiagnostico,
        String preguntaDiagnostico,
        boolean diagnosticoCompleto,
        List<PacienteResumen> pacientesActivos,
        List<DerivacionPaciente> pacientesDerivados,
        PersonalResumen cirujano,
        PersonalResumen enfermero,
        String pasoCirugiaActual,
        List<ListaProtocolo.PasoResumen> protocoloCirugia,
        List<String> bandejaInstrumentos,
        String ultimoInstrumento,
        List<DistritoResumen> distritosCiudad,
        List<ConexionResumen> conexionesCiudad,
        List<AmbulanciaResumen> ambulanciasEnCamino,
        AccidenteResumen accidentePendiente,
        List<String> rutaDespacho,
        ArbolDiagnostico.NodoResumen arbolDiagnostico
) {
    public EstadoJuego {
        planoPiso = List.copyOf(planoPiso);
        pacientesActivos = List.copyOf(pacientesActivos);
        pacientesDerivados = List.copyOf(pacientesDerivados);
        protocoloCirugia = List.copyOf(protocoloCirugia);
        bandejaInstrumentos = List.copyOf(bandejaInstrumentos);
        distritosCiudad = List.copyOf(distritosCiudad);
        conexionesCiudad = List.copyOf(conexionesCiudad);
        ambulanciasEnCamino = List.copyOf(ambulanciasEnCamino);
        rutaDespacho = List.copyOf(rutaDespacho);
    }

    public record PacienteResumen(
            String id,
            String nombre,
            int gravedad,
            int vidaRestante,
            int turnosCongelado,
            int turnosEspera,
            String diagnostico,
            String historialActual,
            int turnoHistorialActual,
            List<String> sintomas,
            PosicionResumen posicion,
            int ritmoCardiaco
    ) {
        public PacienteResumen {
            sintomas = List.copyOf(sintomas);
        }
    }

    public record PosicionResumen(int fila, int columna) {
    }

    public record PersonalResumen(
            String id,
            String nombre,
            PosicionResumen posicion,
            int energia,
            boolean trasladando,
            String pacienteAsignadoId
    ) {
    }

    public record DistritoResumen(String id, String nombre, boolean centroMedico) {
    }

    public record ConexionResumen(String origenId, String destinoId, int minutos) {
    }

    public record AmbulanciaResumen(
            String pacienteId,
            String paciente,
            String distritoId,
            String distrito,
            int turnosRestantes,
            int turnosTotales,
            List<String> ruta
    ) {
        public AmbulanciaResumen {
            ruta = List.copyOf(ruta);
        }
    }

    public record AccidenteResumen(
            String pacienteId,
            String paciente,
            String distritoId,
            String distrito,
            int gravedad
    ) {
    }
}
