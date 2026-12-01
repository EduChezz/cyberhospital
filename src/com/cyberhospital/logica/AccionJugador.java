package com.cyberhospital.logica;

public sealed interface AccionJugador permits
        AccionJugador.ConfirmarDespacho,
        AccionJugador.DecidirAtencion,
        AccionJugador.ResponderDiagnostico,
        AccionJugador.DeshacerDiagnostico,
        AccionJugador.CiclarEmergencias,
        AccionJugador.NavegarHistorial,
        AccionJugador.IntentarFinalizarCirugia,
        AccionJugador.CerrarTurno {

    record ConfirmarDespacho(boolean confirmar) implements AccionJugador {
    }

    record DecidirAtencion(boolean atender) implements AccionJugador {
    }

    record ResponderDiagnostico(boolean respuestaSi) implements AccionJugador {
    }

    record DeshacerDiagnostico() implements AccionJugador {
    }

    record CiclarEmergencias(int desplazamiento) implements AccionJugador {
        public CiclarEmergencias {
            if (desplazamiento != -1 && desplazamiento != 1) {
                throw new IllegalArgumentException("El desplazamiento debe ser -1 o 1.");
            }
        }
    }

    record NavegarHistorial(String pacienteId, int desplazamiento) implements AccionJugador {
        public NavegarHistorial {
            if (pacienteId == null || pacienteId.isBlank()) {
                throw new IllegalArgumentException("El ID del paciente es obligatorio.");
            }
            if (desplazamiento != -1 && desplazamiento != 1) {
                throw new IllegalArgumentException("El desplazamiento debe ser -1 o 1.");
            }
        }
    }

    record IntentarFinalizarCirugia(boolean intentar) implements AccionJugador {
    }

    record CerrarTurno() implements AccionJugador {
    }
}
