package com.cyberhospital.ui.javafx;

import com.cyberhospital.excepciones.CyberHospitalException;
import com.cyberhospital.logica.AccionJugador;
import com.cyberhospital.logica.EstadoJuego;
import com.cyberhospital.logica.MotorJuego;
import com.cyberhospital.logica.OpcionesDespacho;
import com.cyberhospital.logica.ResultadoAccion;
import com.cyberhospital.ui.HUDEmergencias;
import com.cyberhospital.ui.VistaJuego;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.FutureTask;

public final class JavaFxVista implements VistaJuego {
    private static final String[] FASES = {
            "DESPACHO", "RECEPCIÓN", "DIAGNÓSTICO", "TRASLADO", "CIRUGÍA", "CONTROL GLOBAL", "EVALUACIÓN"
    };

    private final Stage stage;
    private MediaPlayer mediaPlayer;
    private final ExecutorService motorExecutor = Executors.newSingleThreadExecutor(r -> {
        Thread thread = new Thread(r, "cyberhospital-game-engine");
        thread.setDaemon(true);
        return thread;
    });

    private final Label turnLabel = new Label("TURNO 00 / JORNADA 01");
    private final Label doctorLabel = new Label("Personal médico: —");
    private final Label survivalLabel = new Label("SUPERVIVENCIA 100%");
    private final Label resourceLabel = new Label("Ambulancias — · Triaje — · Nanobots — · Suero —");
    private final ProgressBar survivalBar = new ProgressBar(1);
    private final Label phaseLabel = new Label("LISTO");
    private final HBox phaseItems = new HBox(5);
    private final VBox patientCards = new VBox(6);
    private final Label focusLabel = new Label("Sin emergencias activas");
    private final VBox symptoms = new VBox(3);
    private final GridPane hospitalMap = new GridPane();
    private final Label actionTitle = new Label("ACCIONES DEL TURNO");
    private final Label actionDescription = new Label("Pulsa iniciar para comenzar la partida.");
    private final HBox actionButtons = new HBox(7);
    private final Label statusMessage = new Label("Partida lista.");
    private final VBox statusPanel;
    private CompletableFuture<AccionJugador> pendingAction;
    private CompletableFuture<Void> pendingContinue;
    private EstadoJuego currentState;
    private boolean controlGlobalActivo;
    private volatile boolean cerrado;

    public JavaFxVista(Stage stage) {
        this.stage = stage;
        statusPanel = crearPanelEstado();
        configurarVentana();
    }

    public void mostrar() {
        stage.show();
    }

    public void iniciarPartida() {
        motorExecutor.execute(() -> {
            try {
                MotorJuego motor = new MotorJuego(this);
                actualizarEstado(motor.obtenerEstado());
                motor.iniciar();
            } catch (RuntimeException error) {
                mostrarError(error);
            }
        });
    }

    public void cerrar() {
        if (cerrado) {
            return;
        }
        cerrado = true;
        CompletableFuture<AccionJugador> action = pendingAction;
        if (action != null) {
            action.cancel(true);
        }
        CompletableFuture<Void> continuation = pendingContinue;
        if (continuation != null) {
            continuation.cancel(true);
        }
        motorExecutor.shutdownNow();
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.dispose();
            mediaPlayer = null;
        }
    }

    private void configurarVentana() {
        StackPane root = new StackPane();
        root.getStyleClass().add("game-root");

        StackPane background = crearFondo(root);
        AnchorPane overlay = crearSuperposicion();
        root.getChildren().addAll(background, overlay);

        Scene scene = new Scene(root, 1360, 820);
        URL stylesheet = getClass().getResource("cyberhospital.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }
        scene.setOnKeyPressed(event -> {
            if (!controlGlobalActivo) {
                return;
            }
            if (event.getCode() == KeyCode.Q) {
                enviarAccion(new AccionJugador.CiclarEmergencias(-1));
            } else if (event.getCode() == KeyCode.E) {
                enviarAccion(new AccionJugador.CiclarEmergencias(1));
            } else if (event.getCode() == KeyCode.ENTER) {
                enviarAccion(new AccionJugador.CerrarTurno());
            }
        });

        stage.setTitle("CyberHospital — JavaFX");
        stage.setMinWidth(900);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.setMaximized(true);
    }

    private StackPane crearFondo(StackPane root) {
        StackPane background = new StackPane();
        background.getStyleClass().add("scene-background");
        background.setPickOnBounds(false);

        URL videoUrl = getClass().getResource("/images/backgrounds/hospital-animado.mp4");
        if (videoUrl != null) {
            mediaPlayer = new MediaPlayer(new Media(videoUrl.toExternalForm()));
            mediaPlayer.setMute(true);
            mediaPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            mediaPlayer.setOnError(() -> mostrarErrorMultimedia(mediaPlayer));

            MediaView mediaView = new MediaView(mediaPlayer);
            mediaView.setPreserveRatio(false);
            mediaView.fitWidthProperty().bind(root.widthProperty());
            mediaView.fitHeightProperty().bind(root.heightProperty());
            background.getChildren().add(mediaView);
            mediaPlayer.play();
            return background;
        }

        URL imageUrl = buscarImagenFondo();
        if (imageUrl == null) {
            Label placeholder = new Label(
                    "Coloca hospital-animado.mp4 o una imagen en web/assets/images/backgrounds");
            placeholder.getStyleClass().add("scene-placeholder");
            background.getChildren().add(placeholder);
            return background;
        }

        ImageView imageView = new ImageView(new Image(imageUrl.toExternalForm(), false));
        imageView.setPreserveRatio(false);
        imageView.fitWidthProperty().bind(root.widthProperty());
        imageView.fitHeightProperty().bind(root.heightProperty());
        background.getChildren().add(imageView);
        return background;
    }

    private URL buscarImagenFondo() {
        String[] extensions = {"webp", "png", "jpg", "jpeg"};
        for (String extension : extensions) {
            URL image = getClass().getResource("/images/backgrounds/hospital-isometrico." + extension);
            if (image != null) {
                return image;
            }
        }
        return null;
    }

    private void mostrarErrorMultimedia(MediaPlayer player) {
        if (cerrado) {
            return;
        }
        MediaException error = player.getError();
        String detalle = error == null ? "formato no compatible o archivo no válido" : error.getMessage();
        Platform.runLater(() -> {
            if (!cerrado) {
                statusMessage.setText("No se pudo reproducir el video del hospital: " + detalle);
                statusMessage.getStyleClass().removeAll("message-alert", "message-warning");
                statusMessage.getStyleClass().add("message-alert");
            }
        });
    }

    private AnchorPane crearSuperposicion() {
        AnchorPane overlay = new AnchorPane();
        overlay.getStyleClass().add("hud-overlay");

        AnchorPane.setTopAnchor(statusPanel, 15.0);
        AnchorPane.setLeftAnchor(statusPanel, 16.0);

        VBox phasePanel = crearPanelFases();
        AnchorPane.setTopAnchor(phasePanel, 15.0);
        AnchorPane.setLeftAnchor(phasePanel, 300.0);
        AnchorPane.setRightAnchor(phasePanel, 280.0);

        VBox emergencies = crearPanelEmergencias();
        AnchorPane.setTopAnchor(emergencies, 15.0);
        AnchorPane.setRightAnchor(emergencies, 15.0);
        AnchorPane.setBottomAnchor(emergencies, 210.0);

        VBox mapPanel = crearPanelMapa();
        AnchorPane.setLeftAnchor(mapPanel, 15.0);
        AnchorPane.setBottomAnchor(mapPanel, 15.0);

        VBox actions = crearPanelAcciones();
        AnchorPane.setLeftAnchor(actions, 350.0);
        AnchorPane.setRightAnchor(actions, 15.0);
        AnchorPane.setBottomAnchor(actions, 15.0);

        statusMessage.getStyleClass().add("status-message");
        statusMessage.setWrapText(true);
        AnchorPane.setLeftAnchor(statusMessage, 360.0);
        AnchorPane.setRightAnchor(statusMessage, 280.0);
        AnchorPane.setBottomAnchor(statusMessage, 200.0);

        overlay.getChildren().addAll(statusPanel, phasePanel, emergencies, mapPanel, actions, statusMessage);
        return overlay;
    }

    private VBox crearPanelEstado() {
        turnLabel.getStyleClass().add("hud-title");
        doctorLabel.getStyleClass().add("hud-secondary");
        survivalLabel.getStyleClass().add("section-title");
        resourceLabel.getStyleClass().add("hud-secondary");
        survivalBar.setMaxWidth(Double.MAX_VALUE);

        VBox panel = panel(turnLabel, doctorLabel, survivalLabel, survivalBar, resourceLabel);
        panel.setPrefWidth(265);
        return panel;
    }

    private VBox crearPanelFases() {
        Label title = new Label("FASES DEL TURNO");
        title.getStyleClass().add("section-title");
        phaseItems.setAlignment(Pos.CENTER);
        for (int i = 0; i < FASES.length; i++) {
            VBox phase = new VBox(4, new Label(Integer.toString(i + 1)), new Label(cortar(FASES[i], 11)));
            phase.setAlignment(Pos.CENTER);
            phase.getStyleClass().add("phase");
            phaseItems.getChildren().add(phase);
            HBox.setHgrow(phase, Priority.ALWAYS);
        }
        phaseLabel.getStyleClass().add("hud-title");
        VBox panel = panel(title, phaseItems, phaseLabel);
        panel.getStyleClass().add("phase-panel");
        return panel;
    }

    private VBox crearPanelEmergencias() {
        Label title = new Label("EMERGENCIAS ACTIVAS");
        title.getStyleClass().add("section-title");
        focusLabel.getStyleClass().add("focus-label");

        ScrollPane scroll = new ScrollPane(patientCards);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("patient-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        Label detailTitle = new Label("PACIENTE EN FOCO");
        detailTitle.getStyleClass().add("section-title");
        symptoms.getStyleClass().add("symptom-list");

        VBox panel = panel(title, focusLabel, scroll, detailTitle, symptoms);
        panel.setPrefWidth(260);
        panel.getStyleClass().add("emergency-panel");
        return panel;
    }

    private VBox crearPanelMapa() {
        Label title = new Label("PLANO DEL HOSPITAL");
        title.getStyleClass().add("section-title");
        hospitalMap.getStyleClass().add("hospital-map");

        GridPane.setHgrow(hospitalMap, Priority.NEVER);
        VBox panel = panel(title, hospitalMap);
        panel.setPrefWidth(330);
        return panel;
    }

    private VBox crearPanelAcciones() {
        actionTitle.getStyleClass().add("section-title");
        actionDescription.setWrapText(true);
        actionDescription.getStyleClass().add("hud-secondary");
        actionButtons.setAlignment(Pos.CENTER_LEFT);
        actionButtons.setFillHeight(true);

        Button startButton = new Button("Iniciar turno");
        startButton.getStyleClass().add("primary-action");
        startButton.setOnAction(event -> continuar());
        actionButtons.getChildren().add(startButton);

        VBox panel = panel(actionTitle, actionDescription, actionButtons);
        panel.getStyleClass().add("action-panel");
        VBox.setVgrow(actionButtons, Priority.NEVER);
        return panel;
    }

    private Button crearBoton(String text, boolean primary, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(primary ? "primary-action" : "secondary-action");
        button.setOnAction(event -> action.run());
        return button;
    }

    private VBox panel(Node... children) {
        VBox panel = new VBox(8, children);
        panel.setPadding(new Insets(10));
        panel.getStyleClass().add("hud-panel");
        return panel;
    }

    private void actualizarEstado(EstadoJuego estado) {
        runOnUiAndWait(() -> actualizarEstadoEnUi(estado));
    }

    private void actualizarEstadoEnUi(EstadoJuego estado) {
        currentState = estado;
        turnLabel.setText(String.format("TURNO %02d / JORNADA %02d", estado.turnoActual(), estado.jornada()));
        doctorLabel.setText("Médico activo: " + estado.medicoActivo()
                + " · Energía: " + estado.energiaMedicoActivo());
        survivalLabel.setText(String.format("SUPERVIVENCIA %.0f%% · %d LLEGADOS · %d FALLECIDOS",
                estado.tasaSupervivencia() * 100, estado.pacientesLlegados(), estado.pacientesFallecidos()));
        survivalBar.setProgress(Math.max(0, Math.min(1, estado.tasaSupervivencia())));
        resourceLabel.setText(String.format("Ambulancias %d · Triaje %d/%d · Nanobots %d · Suero %d",
                estado.ambulanciasDisponibles(), estado.pacientesEnTriaje(), estado.capacidadTriaje(),
                estado.stockNanobots(), estado.stockSuero()));
        renderizarMapa(estado.planoPiso());
        renderizarPacientes(estado);
    }

    private void renderizarMapa(List<String> rows) {
        hospitalMap.getChildren().clear();
        hospitalMap.getColumnConstraints().clear();
        int columns = rows.stream().mapToInt(String::length).max().orElse(0);
        for (int col = 0; col < columns; col++) {
            ColumnConstraints constraints = new ColumnConstraints();
            constraints.setMinWidth(13);
            constraints.setPrefWidth(13);
            hospitalMap.getColumnConstraints().add(constraints);
        }
        for (int row = 0; row < rows.size(); row++) {
            String line = rows.get(row);
            for (int col = 0; col < line.length(); col++) {
                char symbol = line.charAt(col);
                Label tile = new Label(String.valueOf(symbol));
                tile.getStyleClass().add("map-tile");
                tile.getStyleClass().add(claseCelda(symbol));
                tile.setMinSize(13, 13);
                tile.setAlignment(Pos.CENTER);
                hospitalMap.add(tile, col, row);
            }
        }
    }

    private String claseCelda(char symbol) {
        return switch (symbol) {
            case '#' -> "map-wall";
            case '+' -> "map-door";
            case 'Q', 'T', 'F', 'E' -> "map-room";
            case 'P' -> "map-patient";
            case 'C', 'N' -> "map-staff";
            default -> "map-corridor";
        };
    }

    private void renderizarPacientes(EstadoJuego estado) {
        patientCards.getChildren().clear();
        for (EstadoJuego.PacienteResumen patient : estado.pacientesActivos()) {
            boolean focused = estado.emergenciaEnFoco() != null
                    && patient.id().equals(estado.emergenciaEnFoco().id());
            Label initials = new Label(iniciales(patient.nombre()));
            initials.getStyleClass().add("patient-portrait");

            Label name = new Label(patient.nombre());
            name.getStyleClass().add("patient-name");
            Label risk = new Label(String.format("GRAVEDAD %d/10 · VIDA %d T",
                    patient.gravedad(), patient.vidaRestante()));
            risk.getStyleClass().add(patient.gravedad() >= 7 ? "patient-critical" : "patient-risk");
            Label status = new Label(patient.diagnostico() == null || patient.diagnostico().isBlank()
                    ? "Sin diagnóstico" : patient.diagnostico());
            status.getStyleClass().add("hud-secondary");

            VBox details = new VBox(3, name, risk, status);
            HBox card = new HBox(8, initials, details);
            card.setAlignment(Pos.CENTER_LEFT);
            card.getStyleClass().add("patient-card");
            if (focused) {
                card.getStyleClass().add("patient-focused");
            }
            patientCards.getChildren().add(card);
        }

        EstadoJuego.PacienteResumen focus = estado.emergenciaEnFoco();
        if (focus == null) {
            focusLabel.setText("Sin emergencias activas");
            symptoms.getChildren().setAll(new Label("No hay pacientes en el carrusel."));
            return;
        }

        focusLabel.setText(String.format("EMERGENCIA %d/%d · %s",
                estado.posicionEmergenciaEnFoco(), estado.emergenciasActivas(), focus.nombre()));
        List<Node> symptomNodes = new ArrayList<>();
        symptomNodes.add(new Label("Espera: " + (focus.turnosEspera() < 0
                ? "fuera de triaje" : focus.turnosEspera() + " turno(s)")));
        symptomNodes.add(new Label(focus.turnosCongelado() > 0
                ? "Congelado: " + focus.turnosCongelado() + " turno(s)" : "No está congelado"));
        symptomNodes.add(new Label("Historial: " + (focus.historialActual() == null
                ? "vacío" : focus.historialActual() + " · turno " + focus.turnoHistorialActual())));
        for (String symptom : focus.sintomas()) {
            symptomNodes.add(new Label("• " + symptom));
        }
        symptoms.getChildren().setAll(symptomNodes);
    }

    private String iniciales(String name) {
        return java.util.Arrays.stream(name.trim().split("\\s+"))
                .filter(part -> !part.isBlank())
                .limit(2)
                .map(part -> part.substring(0, 1).toUpperCase())
                .reduce("", String::concat);
    }

    private String cortar(String text, int maxLength) {
        return text.length() <= maxLength ? text : text.substring(0, maxLength - 1) + "…";
    }

    private void actualizarFase(String title) {
        runOnUiAndWait(() -> {
            phaseLabel.setText(title);
            int phaseIndex = extraerNumeroFase(title) - 1;
            for (int i = 0; i < phaseItems.getChildren().size(); i++) {
                Node item = phaseItems.getChildren().get(i);
                item.getStyleClass().removeAll("phase-complete", "phase-current");
                if (i < phaseIndex) {
                    item.getStyleClass().add("phase-complete");
                } else if (i == phaseIndex) {
                    item.getStyleClass().add("phase-current");
                }
            }
        });
    }

    private int extraerNumeroFase(String title) {
        if (!title.isEmpty() && Character.isDigit(title.charAt(0))) {
            return Character.digit(title.charAt(0), 10);
        }
        for (int i = 0; i < FASES.length; i++) {
            if (title.contains(FASES[i])) {
                return i + 1;
            }
        }
        return 0;
    }

    private AccionJugador esperarAccion(String prompt, List<Eleccion> choices) {
        return esperarAccion(prompt, choices, false);
    }

    private AccionJugador esperarAccion(String prompt, List<Eleccion> choices, boolean controlGlobal) {
        CompletableFuture<AccionJugador> future = new CompletableFuture<>();
        runOnUiAndWait(() -> {
            controlGlobalActivo = controlGlobal;
            pendingAction = future;
            actionTitle.setText(phaseLabel.getText());
            actionDescription.setText(prompt);
            actionButtons.getChildren().clear();
            for (Eleccion choice : choices) {
                actionButtons.getChildren().add(crearBoton(choice.texto(), choice.principal(),
                        () -> completarAccion(choice.accion())));
            }
        });
        return esperarAccionJugador(future);
    }

    private void esperarContinuacion(String prompt) {
        CompletableFuture<Void> future = new CompletableFuture<>();
        runOnUiAndWait(() -> {
            controlGlobalActivo = false;
            pendingContinue = future;
            actionTitle.setText("TURNO " + (currentState == null ? "" : currentState.turnoActual() + 1));
            actionDescription.setText(prompt);
            actionButtons.getChildren().clear();
            actionButtons.getChildren().add(crearBoton("Continuar", true, this::continuar));
        });
        esperarContinuacionJugador(future);
    }

    private void completarAccion(AccionJugador action) {
        CompletableFuture<AccionJugador> future = pendingAction;
        if (future != null) {
            future.complete(action);
        }
    }

    private void continuar() {
        CompletableFuture<Void> future = pendingContinue;
        if (future != null) {
            future.complete(null);
        }
    }

    private AccionJugador esperarAccionJugador(CompletableFuture<AccionJugador> future) {
        try {
            return future.get();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la espera de una acción del jugador.", error);
        } catch (ExecutionException error) {
            throw new IllegalStateException("No se pudo recibir la acción del jugador.", error.getCause());
        }
    }

    private void esperarContinuacionJugador(CompletableFuture<Void> future) {
        try {
            future.get();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la espera de la interfaz.", error);
        } catch (ExecutionException error) {
            throw new IllegalStateException("No se pudo continuar la partida.", error.getCause());
        }
    }

    private void enviarAccion(AccionJugador action) {
        completarAccion(action);
    }

    private void mostrarMensajeEnUi(String text, String styleClass) {
        runOnUiAndWait(() -> {
            statusMessage.setText(text);
            statusMessage.getStyleClass().removeAll("message-alert", "message-warning");
            if (styleClass != null) {
                statusMessage.getStyleClass().add(styleClass);
            }
        });
    }

    private void runOnUiAndWait(Runnable action) {
        if (cerrado) {
            return;
        }
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }
        FutureTask<Void> task = new FutureTask<>(action, null);
        Platform.runLater(task);
        try {
            task.get();
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Se interrumpió la actualización de JavaFX.", error);
        } catch (ExecutionException error) {
            throw new IllegalStateException("Falló la actualización de la interfaz JavaFX.", error.getCause());
        }
    }

    private void mostrarError(RuntimeException error) {
        if (cerrado) {
            return;
        }
        error.printStackTrace(System.err);
        Platform.runLater(() -> mostrarMensajeEnUi(
                "Error al ejecutar la partida: " + error.getMessage(), "message-alert"));
    }

    @Override
    public void esperarInicioTurno(int turno) {
        esperarContinuacion("Revisa el estado del hospital y comienza el turno " + turno + ".");
    }

    @Override
    public void mostrarTablero(EstadoJuego estado) {
        actualizarEstado(estado);
    }

    @Override
    public void actualizarSnapshot(EstadoJuego estado) {
        actualizarEstado(estado);
    }

    @Override
    public void mostrarFase(String titulo) {
        actualizarFase(titulo);
    }

    @Override
    public void mostrarMensaje(String texto) {
        mostrarMensajeEnUi(texto, null);
    }

    @Override
    public void mostrarAlerta(CyberHospitalException error, String colorANSI) {
        String styleClass = HUDEmergencias.AMARILLO.equals(colorANSI)
                || HUDEmergencias.NARANJA.equals(colorANSI) ? "message-warning" : "message-alert";
        mostrarMensajeEnUi(error.getMessage(), styleClass);
    }

    @Override
    public void mostrarEvaluacion(double tasa, int llegados, int muertos) {
        runOnUiAndWait(() -> {
            survivalLabel.setText(String.format("SUPERVIVENCIA %.0f%% · %d LLEGADOS · %d FALLECIDOS",
                    tasa * 100, llegados, muertos));
            survivalBar.setProgress(Math.max(0, Math.min(1, tasa)));
            statusMessage.setText(String.format(
                    "Evaluación del turno: supervivencia %.0f%%. Llegados: %d · fallecidos: %d.",
                    tasa * 100, llegados, muertos));
        });
    }

    @Override
    public void mostrarGameOver(double tasa, int llegados, int muertos, int turnos) {
        mostrarMensajeEnUi(String.format(
                "GAME OVER · %d turnos · %d pacientes llegados · %d fallecidos · supervivencia final %.0f%%.",
                turnos, llegados, muertos, tasa * 100), "message-alert");
        runOnUiAndWait(() -> {
            actionTitle.setText("PARTIDA TERMINADA");
            actionDescription.setText("Cierra la ventana para salir.");
            actionButtons.getChildren().clear();
        });
    }

    @Override
    public void pausar(String mensaje) {
        esperarContinuacion(mensaje);
    }

    @Override
    public AccionJugador confirmarDespacho(OpcionesDespacho opciones) {
        String route = String.join(" → ", opciones.ruta());
        return esperarAccion(
                String.format("Paciente: %s · Accidente: %s · Ruta: %s · %d min / %d turno(s) · Ambulancias: %d",
                        opciones.paciente(), opciones.distrito(), route, opciones.minutos(), opciones.turnos(),
                        opciones.ambulanciasDisponibles()),
                List.of(
                        new Eleccion("Despachar", new AccionJugador.ConfirmarDespacho(true), true),
                        new Eleccion("Esperar", new AccionJugador.ConfirmarDespacho(false), false)));
    }

    @Override
    public AccionJugador decidirAtencion(int enFila) {
        return esperarAccion(
                "Hay " + enFila + " paciente(s) en triaje. ¿Atender al siguiente?",
                List.of(
                        new Eleccion("Diagnosticar", new AccionJugador.DecidirAtencion(true), true),
                        new Eleccion("Omitir", new AccionJugador.DecidirAtencion(false), false)));
    }

    @Override
    public void recorrerDiagnostico(EstadoJuego estado,
                                    java.util.function.Function<AccionJugador, ResultadoAccion> enviarAccion) {
        while (!estado.diagnosticoCompleto()) {
            EstadoJuego.PacienteResumen patient = estado.pacienteEnDiagnostico();
            if (patient == null || estado.preguntaDiagnostico() == null) {
                throw new IllegalStateException("El motor no proporcionó una pregunta de diagnóstico válida.");
            }
            String question = patient.nombre() + " · " + String.join(" · ", patient.sintomas())
                    + " · " + estado.preguntaDiagnostico();
            AccionJugador action = esperarAccion(question, List.of(
                    new Eleccion("Sí", new AccionJugador.ResponderDiagnostico(true), true),
                    new Eleccion("No", new AccionJugador.ResponderDiagnostico(false), false),
                    new Eleccion("Deshacer", new AccionJugador.DeshacerDiagnostico(), false)));
            ResultadoAccion result = enviarAccion.apply(action);
            estado = result.estado();
            actualizarEstado(estado);
            if (!result.aceptada()) {
                mostrarMensaje(result.mensaje());
            }
        }
    }

    @Override
    public AccionJugador decidirIntentarFinalizar() {
        return esperarAccion("La cirugía sigue en curso. ¿Intentar finalizarla ahora?",
                List.of(
                        new Eleccion("Intentar finalizar", new AccionJugador.IntentarFinalizarCirugia(true), true),
                        new Eleccion("Continuar cirugía", new AccionJugador.IntentarFinalizarCirugia(false), false)));
    }

    @Override
    public void controlGlobal(EstadoJuego estado,
                              java.util.function.Function<AccionJugador, ResultadoAccion> enviarAccion) {
        controlGlobalActivo = true;
        while (true) {
            actualizarEstado(estado);
            EstadoJuego.PacienteResumen focus = estado.emergenciaEnFoco();
            String focusName = focus == null ? "Sin emergencias activas" : "En foco: " + focus.nombre();
            AccionJugador action = esperarAccion(
                    focusName + " · Revisa el hospital; puedes cambiar la emergencia o cerrar turno.",
                    crearAccionesControl(focus), true);
            ResultadoAccion result = enviarAccion.apply(action);
            estado = result.estado();
            actualizarEstado(estado);
            if (!result.aceptada()) {
                mostrarMensaje(result.mensaje());
                continue;
            }
            if (action instanceof AccionJugador.CerrarTurno) {
                controlGlobalActivo = false;
                return;
            }
        }
    }

    private List<Eleccion> crearAccionesControl(EstadoJuego.PacienteResumen focus) {
        List<Eleccion> choices = new ArrayList<>();
        choices.add(new Eleccion("Emergencia anterior (Q)", new AccionJugador.CiclarEmergencias(-1), false));
        choices.add(new Eleccion("Siguiente (E)", new AccionJugador.CiclarEmergencias(1), false));
        if (focus != null) {
            choices.add(new Eleccion("Historial ←", new AccionJugador.NavegarHistorial(focus.id(), -1), false));
            choices.add(new Eleccion("Historial →", new AccionJugador.NavegarHistorial(focus.id(), 1), false));
        }
        choices.add(new Eleccion("Cerrar turno", new AccionJugador.CerrarTurno(), true));
        return choices;
    }

    private record Eleccion(String texto, AccionJugador accion, boolean principal) {
    }
}
