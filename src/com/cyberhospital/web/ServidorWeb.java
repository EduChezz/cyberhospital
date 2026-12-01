package com.cyberhospital.web;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class ServidorWeb implements AutoCloseable {
    public static final int PORT = 8080;
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private final VistaWeb vista;
    private final AccionesJson accionesJson = new AccionesJson();
    private HttpServer server;
    private ExecutorService executor;

    public ServidorWeb(VistaWeb vista) {
        this.vista = vista;
    }

    public void iniciar() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getByName("127.0.0.1"), PORT), 0);
        server.createContext("/", this::atender);
        executor = Executors.newCachedThreadPool();
        server.setExecutor(executor);
        server.start();
    }

    @Override
    public void close() {
        if (server != null) {
            server.stop(0);
        }
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    private void atender(HttpExchange exchange) throws IOException {
        try {
            String path = exchange.getRequestURI().getPath();
            String method = exchange.getRequestMethod();
            if ("GET".equals(method) && "/api/estado".equals(path)) {
                responderJson(exchange, 200, GSON.toJson(vista.obtenerEstado()));
            } else if ("POST".equals(method) && "/api/accion".equals(path)) {
                AccionesJson.Solicitud solicitud = accionesJson.leer(exchange.getRequestBody());
                boolean accepted = "continue".equals(solicitud.tipo())
                        ? vista.continuarPartida()
                        : vista.enviarAccion(accionesJson.convertir(solicitud, vista.promptActual()));
                if (!accepted) {
                    responderJson(exchange, 409, "{\"error\":\"Ya hay una acción en proceso.\"}");
                } else {
                    responderJson(exchange, 202, GSON.toJson(vista.obtenerEstado()));
                }
            } else if ("GET".equals(method)) {
                servirArchivo(exchange, path);
            } else {
                responderJson(exchange, 405, "{\"error\":\"Método no permitido.\"}");
            }
        } catch (IllegalArgumentException | JsonParseException causa) {
            responderJson(exchange, 400, GSON.toJson(errorJson(causa.getMessage())));
        } finally {
            exchange.close();
        }
    }

    private JsonObject errorJson(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("error", message == null ? "Petición no válida." : message);
        return error;
    }

    private void servirArchivo(HttpExchange exchange, String path) throws IOException {
        String resource;
        if ("/".equals(path) || "/index.html".equals(path)) {
            resource = "/web/index.html";
        } else if (path.startsWith("/assets/") && !path.contains("..") && !path.contains("\\")) {
            resource = "/web" + path;
        } else {
            responderJson(exchange, 404, "{\"error\":\"Recurso no encontrado.\"}");
            return;
        }

        try (InputStream input = getClass().getResourceAsStream(resource)) {
            if (input == null) {
                responderJson(exchange, 404, "{\"error\":\"Recurso no encontrado.\"}");
                return;
            }
            byte[] content = input.readAllBytes();
            exchange.getResponseHeaders().set("Content-Type", contentType(path));
            exchange.getResponseHeaders().set("Cache-Control", "no-store");
            exchange.sendResponseHeaders(200, content.length);
            exchange.getResponseBody().write(content);
        }
    }

    private String contentType(String path) {
        if (path.endsWith(".html") || "/".equals(path)) return "text/html; charset=utf-8";
        if (path.endsWith(".js")) return "text/javascript; charset=utf-8";
        if (path.endsWith(".css")) return "text/css; charset=utf-8";
        if (path.endsWith(".svg")) return "image/svg+xml";
        if (path.endsWith(".png")) return "image/png";
        if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
        if (path.endsWith(".webp")) return "image/webp";
        if (path.endsWith(".mp4")) return "video/mp4";
        return "application/octet-stream";
    }

    private void responderJson(HttpExchange exchange, int status, String json) throws IOException {
        byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(status, bytes.length);
        exchange.getResponseBody().write(bytes);
    }
}
