package com.cyberhospital.web;

import com.cyberhospital.logica.AccionJugador;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class AccionesJson {
    private static final int MAX_REQUEST_BYTES = 4096;

    public record Solicitud(String tipo, String pacienteId) {
    }

    public Solicitud leer(InputStream input) throws IOException {
        byte[] bytes = input.readNBytes(MAX_REQUEST_BYTES + 1);
        if (bytes.length > MAX_REQUEST_BYTES) {
            throw new IllegalArgumentException("La petición excede el tamaño permitido.");
        }

        JsonElement element;
        try {
            element = JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8));
        } catch (JsonParseException causa) {
            throw new IllegalArgumentException("JSON mal formado.", causa);
        }
        if (!element.isJsonObject()) {
            throw new IllegalArgumentException("El cuerpo debe ser un objeto JSON.");
        }

        JsonObject body = element.getAsJsonObject();
        return new Solicitud(texto(body, "type", true), texto(body, "patientId", false));
    }

    public AccionJugador convertir(Solicitud solicitud, String prompt) {
        String tipo = solicitud.tipo();
        boolean permitida = switch (prompt) {
            case "DISPATCH" -> "dispatch".equals(tipo) || "wait_dispatch".equals(tipo);
            case "TRIAGE" -> "triage".equals(tipo) || "skip_triage".equals(tipo);
            case "DIAGNOSIS" -> "diagnosis_yes".equals(tipo) || "diagnosis_no".equals(tipo)
                    || "diagnosis_undo".equals(tipo);
            case "SURGERY" -> "surgery_finish".equals(tipo) || "surgery_continue".equals(tipo);
            case "CONTROL" -> "cycle_previous".equals(tipo) || "cycle_next".equals(tipo)
                    || "history_previous".equals(tipo) || "history_next".equals(tipo) || "close_turn".equals(tipo);
            default -> false;
        };
        if (!permitida) {
            throw new IllegalArgumentException("Esa acción no corresponde a la fase actual.");
        }

        return switch (tipo) {
            case "dispatch" -> new AccionJugador.ConfirmarDespacho(true);
            case "wait_dispatch" -> new AccionJugador.ConfirmarDespacho(false);
            case "triage" -> new AccionJugador.DecidirAtencion(true);
            case "skip_triage" -> new AccionJugador.DecidirAtencion(false);
            case "diagnosis_yes" -> new AccionJugador.ResponderDiagnostico(true);
            case "diagnosis_no" -> new AccionJugador.ResponderDiagnostico(false);
            case "diagnosis_undo" -> new AccionJugador.DeshacerDiagnostico();
            case "surgery_finish" -> new AccionJugador.IntentarFinalizarCirugia(true);
            case "surgery_continue" -> new AccionJugador.IntentarFinalizarCirugia(false);
            case "cycle_previous" -> new AccionJugador.CiclarEmergencias(-1);
            case "cycle_next" -> new AccionJugador.CiclarEmergencias(1);
            case "history_previous" -> new AccionJugador.NavegarHistorial(exigirPaciente(solicitud.pacienteId()), -1);
            case "history_next" -> new AccionJugador.NavegarHistorial(exigirPaciente(solicitud.pacienteId()), 1);
            case "close_turn" -> new AccionJugador.CerrarTurno();
            default -> throw new IllegalArgumentException("Acción desconocida.");
        };
    }

    private String texto(JsonObject body, String property, boolean required) {
        JsonElement element = body.get(property);
        if (element == null && !required) {
            return null;
        }
        if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException("Falta el campo de texto '" + property + "'.");
        }
        String value = element.getAsString();
        if (required && value.isBlank()) {
            throw new IllegalArgumentException("El campo '" + property + "' no puede estar vacío.");
        }
        return value;
    }

    private String exigirPaciente(String pacienteId) {
        if (pacienteId == null || pacienteId.isBlank()) {
            throw new IllegalArgumentException("Falta el identificador del paciente.");
        }
        return pacienteId;
    }
}
