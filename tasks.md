# Plan de Tareas — CyberHospital
**Versión:** 1.1  
**Proyecto:** CyberHospital — Juego de Gestión Hospitalaria Futurista

Cada tarea referencia su(s) requisito(s) de `requirements.md`. Las tareas deben completarse en el orden de las fases; dentro de una fase, el orden es sugerido salvo dependencia explícita.

---

## Fase 1 — Modelos Base

### TASK-01: Crear clase abstracta `EntidadHospitalaria`
**Requisito:** FEAT-01  
**Archivo:** `com/cyberhospital/modelos/EntidadHospitalaria.java`  
- [ ] Declarar como `public abstract class`.
- [ ] Atributos `protected`: `id` (String), `nombre` (String), `ubicacionMatriz` (int[2]).
- [ ] Constructor que recibe `nombre`, `fila`, `col`; genera `id` con `UUID.randomUUID().toString()`.
- [ ] Getters para los tres atributos; setter para `ubicacionMatriz`.

### TASK-02: Crear clase `Persona`
**Requisito:** FEAT-01  
**Archivo:** `com/cyberhospital/modelos/personas/Persona.java`  
**Depende de:** TASK-01  
- [ ] Extiende `EntidadHospitalaria`.
- [ ] Atributo `protected int edad`.
- [ ] Constructor que llama a `super` y asigna `edad`.

### TASK-03: Crear clases de modelo del hospital
**Requisito:** FEAT-01  
**Archivos:** `SignoVital.java`, `CeldaHospital.java`, `TipoCelda.java`, `Diagnostico.java`  
- [ ] `SignoVital`: atributos `ritmoCardiaco`, `presion`, `oxigenacion`, `turnoRegistro` (todos int); constructor con los cuatro.
- [ ] `TipoCelda`: enum con valores `PARED`, `PASILLO`, `PUERTA`, `SALA`.
- [ ] `CeldaHospital`: atributos `tipo` (TipoCelda), `sala` (Sala, puede ser null), `ocupada` (boolean).
- [ ] `Diagnostico`: atributos `nombre` (String), `descripcion` (String), `tratamiento` (Tratamiento).

### TASK-04: Crear interfaces `Monitoreable` y `Enrutable`
**Requisito:** FEAT-02, FEAT-03  
**Archivos:** `com/cyberhospital/interfaces/`  
- [ ] `Monitoreable`: declarar `obtenerHistorialSignos()`, `registrarSignoVital(SignoVital)`, `detectarParoCardiaco()`.
- [ ] `Enrutable`: declarar `getPosicionActual()`, `moverHacia(int[], CeldaHospital[][])`, `calcularRuta(int[], int[], CeldaHospital[][])`.

### TASK-05: Crear clase `Paciente`
**Requisito:** FEAT-01, FEAT-02  
**Archivo:** `com/cyberhospital/modelos/personas/Paciente.java`  
**Depende de:** TASK-02, TASK-03, TASK-04  
- [ ] Extiende `Persona`, implementa `Monitoreable`.
- [ ] Atributos: `nivelGravedad` (int 1–10), `tiempoVidaRestante` (int), `sintomas` (String[]), `historialSignos` (SignoVital[8]), `cabeza` (int), `diagnostico` (Diagnostico).
- [ ] Inicializar `historialSignos = new SignoVital[8]` y `cabeza = 0` en el constructor.
- [ ] Implementar `registrarSignoVital`: escribe en `historialSignos[cabeza]`, avanza `cabeza = (cabeza+1)%8`.
- [ ] Implementar `detectarParoCardiaco`: compara las últimas 3 lecturas por orden de inserción; retorna `true` si son estrictamente decrecientes.

### TASK-06: Crear jerarquía de `PersonalMedico`, `Cirujano`, `Enfermero`
**Requisito:** FEAT-01  
**Archivos:** `PersonalMedico.java`, `Cirujano.java`, `Enfermero.java`  
**Depende de:** TASK-02  
- [ ] `PersonalMedico`: abstracta, extiende `Persona`; atributos `velocidadAccion`, `energiaActual`; método abstracto `ejecutarAccionTurno(CeldaHospital[][])`.
- [ ] `Cirujano`: extiende `PersonalMedico`; `velocidadAccion = 3`; implementar `ejecutarAccionTurno` como stub (cuerpo vacío por ahora).
- [ ] `Enfermero`: extiende `PersonalMedico`, implementa `Enrutable`; `velocidadAccion = 2`; implementar `ejecutarAccionTurno` y `moverHacia` como stubs.

### TASK-07: Crear jerarquía de `Sala`
**Requisito:** FEAT-01  
**Archivos:** `Sala.java`, `Quirofano.java`, `SalaTriaje.java`, `Farmacia.java`, `EstacionAmbulancias.java`  
**Depende de:** TASK-01  
- [ ] `Sala`: abstracta, extiende `EntidadHospitalaria`; atributo `capacidad` (int).
- [ ] `Quirofano`: atributos `ocupado` (boolean); stubs para `bandeja` y `protocoloActivo` (se conectan en Fase 3).
- [ ] `SalaTriaje`: stub para `colaEspera` (se conecta en Fase 3).
- [ ] `Farmacia`: `Map<String, Integer> inventarioMedicamentos`.
- [ ] `EstacionAmbulancias`: `ambulanciasDisponibles` (int).

### TASK-08: Crear jerarquía de `Tratamiento`
**Requisito:** FEAT-12  
**Archivos:** `Tratamiento.java`, `CirugiaLaser.java`, `Nanobots.java`, `SueroCriogenico.java`  
**Depende de:** TASK-05  
- [ ] `Tratamiento`: abstracta; atributos `nombre`, `costoRecurso`; método abstracto `aplicarEfecto(Paciente p, Quirofano q)`.
- [ ] `aplicarEfecto(Paciente p, Quirofano q)` en las tres subclases.
- [ ] `CirugiaLaser`: baja gravedad en 4 si el quirófano recibido está libre; si no, lanza `QuirofanoOcupadoException`.
- [ ] `Nanobots`: llama `registrarSignoVital` 3 veces con valores estables.
- [ ] `SueroCriogenico`: asigna `turnosCongelado = 5` y baja la gravedad en 1.

### TASK-09: Crear excepciones propias
**Requisito:** FEAT-13  
**Archivos:** `com/cyberhospital/excepciones/`  
- [ ] `CyberHospitalException extends RuntimeException`: constructor con String.
- [ ] `PacienteCriticoException`: constructor recibe `Paciente`, construye mensaje con nombre.
- [ ] `QuirofanoOcupadoException`: constructor recibe `Quirofano`, usa su id.
- [ ] `ProtocoloIncompletoException`: constructor recibe String con nombre del paso.

---

## Fase 2 — Estructuras de Datos

### TASK-10: Implementar nodos genéricos
**Archivo:** `com/cyberhospital/estructuras/listas/`  
- [ ] `NodoSimple<T>`: atributos `dato` (T), `siguiente` (NodoSimple<T>); constructor con dato.
- [ ] `NodoDoble<T>`: atributos `dato`, `anterior`, `siguiente`; constructor con dato.

### TASK-11: Implementar `ListaSimple<T>`
**Requisito:** FEAT-04  
**Depende de:** TASK-10  
- [ ] `agregarAlFinal(T)`, `agregarAlInicio(T)`.
- [ ] `eliminarInicio()`: retorna el dato del nodo eliminado.
- [ ] `obtener(int indice)`: retorna dato por índice, lanza `IndexOutOfBoundsException` si inválido.
- [ ] `getTamanio()`, `estaVacia()`.
- [ ] `ListaProtocolo` es una clase aparte, no una subclase de `ListaSimple`.
  - `NodoPaso`: `descripcion`, `completado`, `siguiente`, y `requiereInstrumento` (boolean). Anestesia no lo requiere.
  - `avanzarPaso()`: lanza `ProtocoloIncompletoException` si `pasoActual.completado == false`.
  - `completarPasoActual()`: marca `completado = true`.
  - `esCirugiaCompleta()`: retorna `pasoActual == null`.

### TASK-12: Implementar `ListaDoble<T>`
**Requisito:** FEAT-05  
**Depende de:** TASK-10  
- [ ] `agregarAlFinal(T)`, con `cursor` apuntando al nuevo nodo.
- [ ] `navegarAtras()`: mueve `cursor` a `anterior`; retorna `false` si ya es el primero.
- [ ] `navegarAdelante()`: mueve `cursor` a `siguiente`; retorna `false` si ya es el último.
- [ ] `getDatoCursor()`.
- [ ] Clase `HistorialClinico` que usa `ListaDoble<EntradaHistorial>`:
  - `EntradaHistorial`: `descripcion` (String), `turno` (int).
  - `agregarIntervencion(String desc, int turno)`.

### TASK-13: Implementar `ListaCircularSimple<T>`
**Requisito:** FEAT-06  
**Depende de:** TASK-10  
- [ ] Nodo final apunta al primero (nunca `null` en `siguiente` si hay elementos).
- [ ] `agregar(T)`: inserta al final, mantiene circularidad.
- [ ] `eliminar(T)`: reajusta punteros del nodo anterior.
- [ ] `avanzar()`: `actual = actual.siguiente`; retorna `actual.dato`.
- [ ] `completoVuelta()`: `false` al crear la lista. `true` solo cuando `avanzar()` acaba de caer otra vez en `inicio`.
- [ ] Clase `RotacionTurnos` que usa `ListaCircularSimple<PersonalMedico>`.

### TASK-14: Implementar `ListaCircularDoble<T>`
**Requisito:** FEAT-07  
**Depende de:** TASK-10  
- [ ] Nodo final apunta al primero en `siguiente`; nodo primero apunta al final en `anterior`.
- [ ] `agregarDespuesDeFoco(T)`: inserta a la derecha de `foco`, mantiene circularidad.
- [ ] `eliminarFoco()`: remueve el nodo `foco`, mueve `foco` al `siguiente`; si era el único, `foco = null`.
- [ ] `ciclarDerecha()`, `ciclarIzquierda()`.
- [ ] Clase `CarruselEmergencias` que usa `ListaCircularDoble<Paciente>`.

### TASK-15: Implementar `Pila<T>`
**Requisito:** FEAT-08  
**Depende de:** TASK-10  
- [ ] `push(T)`, `pop()` (lanza `EmptyStackException`), `peek()` (lanza `EmptyStackException`).
- [ ] `estaVacia()`, `getTamanio()`.

### TASK-16: Implementar `Cola<T>`
**Requisito:** FEAT-09  
**Depende de:** TASK-10  
- [ ] `enqueue(T)`, `dequeue()` (lanza `NoSuchElementException`), `peek()`.
- [ ] `estaVacia()`, `getTamanio()`.
- [ ] Clase `ColaTriaje` que usa `Cola<NodoTriaje>`:
  - `NodoTriaje`: `paciente` (Paciente), `tiempoEsperaRestante` (int).
  - `decrementarTodos()`: baja el tiempo de cada nodo. Primera vez en 0: gravedad +2 (tope 10), excepción, recarga a 3 y marca `yaEscalado`. Segunda vez: el paciente muere y sale de la cola.

### TASK-17: Implementar `ArbolDiagnostico`
**Requisito:** FEAT-10  
**Depende de:** TASK-08, TASK-15  
- [ ] `NodoDiagnostico`: atributos `pregunta`, `hijoIzq`, `hijoDer`, `diagnostico`, `tratamientoRequerido`; método `esHoja()`.
- [ ] `ArbolDiagnostico`: campo `raiz`, `nodoActual`, `pilaDecisiones` (Pila<NodoDiagnostico>).
- [ ] `getPreguntaActual()`, `responderSi()`, `responderNo()`, `deshacerPaso()`, `reiniciar()`.
- [ ] `diagnosticoCompleto()`: retorna `nodoActual.esHoja()`.
- [ ] `obtenerDiagnostico()`: retorna `Diagnostico` construido desde la hoja; lanza `IllegalStateException` si no es hoja.
- [ ] Construir el árbol predeterminado con 4 enfermedades en un método `construirArbolPredeterminado()`.

### TASK-18: Implementar `GrafoCiudad` con Dijkstra y BFS
**Requisito:** FEAT-11  
**Archivos:** `VerticeDistrito.java`, `AristaRuta.java`, `GrafoCiudad.java`  
- [ ] `VerticeDistrito`: `id`, `nombre`, `esCentroMedico`; equals/hashCode por `id`.
- [ ] `AristaRuta`: `origen`, `destino`, `pesoMinutos`.
- [ ] `GrafoCiudad`: `Map<VerticeDistrito, List<AristaRuta>> adyacencia`.
- [ ] `agregarVertice(VerticeDistrito)`, `agregarArista(origen, destino, peso)`.
- [ ] `rutaMasRapida(origen, destino)`: Dijkstra con `PriorityQueue`; retorna `List<VerticeDistrito>` vacía si no hay camino.
- [ ] `hospitalMasCercano(origen)`: BFS por saltos; ignora el origen; retorna un `VerticeDistrito` o `null`.
- [ ] `construirGrafoPredeterminado()`: aristas bidireccionales, Hospital Central, Clínica Aliada y la arista directa de 20 min entre Hospital Central y Zona Industrial. El accidente se agrega aparte, en ambos sentidos.

---

## Fase 3 — Motor de Juego

### TASK-19: Implementar `MotorJuego` (núcleo)
**Requisito:** FEAT-14  
**Depende de:** todas las tareas de Fase 1 y Fase 2  
- [ ] Atributos: `planoPiso` (CeldaHospital[15][20]), `grafoCiudad`, `colaTriaje`, `rotacionTurnos`, `carruselEmergencias`, `turnoActual` (int), `juegoTerminado` (boolean).
- [ ] `inicializar()`: construye el plano, el grafo predeterminado, carga personal inicial.
- [ ] `ejecutarTurno()`: llama en orden a los 7 pasos del bucle de juego (ver diseño sección 7).
- [ ] `calcularTasaSupervivencia()`: retorna double entre 0.0 y 1.0.
- [ ] `iniciar()`: bucle `while (!juegoTerminado)` que llama `ejecutarTurno()`.

### TASK-20: Conectar `Quirofano` con `ListaProtocolo` y `PilaBandejaQuirurgica`
**Requisito:** FEAT-04, FEAT-08  
**Depende de:** TASK-07, TASK-11, TASK-15  
- [ ] Agregar atributos `bandeja` (Pila<String>) y `protocoloActivo` (ListaProtocolo) a `Quirofano`.
- [ ] `iniciarCirugia(Paciente p)`: marca `ocupado = true`, construye `ListaProtocolo` predeterminada, llena `bandeja` con BisturiPlasma, PinzasMagneticas, Cauterizador.
- [ ] `finalizarCirugia()`: lanza `ProtocoloIncompletoException` si `!protocoloActivo.esCirugiaCompleta()`; si completa, marca `ocupado = false`.

### TASK-21: Conectar `SalaTriaje` con `ColaTriaje`
**Requisito:** FEAT-09  
**Depende de:** TASK-07, TASK-16  
- [ ] Agregar atributo `colaEspera` (ColaTriaje) a `SalaTriaje`.
- [ ] `recibirPaciente(Paciente p, int tiempoBase)`: llama `colaEspera.enqueue(new NodoTriaje(p, tiempoBase))`.
- [ ] `atenderSiguiente()`: llama `colaEspera.dequeue()` y retorna el `Paciente`.

### TASK-22: Implementar `Cirujano.ejecutarAccionTurno()` completo
**Requisito:** FEAT-01, FEAT-04  
**Depende de:** TASK-06, TASK-20  
- [ ] Por cada punto de `velocidadAccion` disponible: completar paso actual y avanzar al siguiente en `protocoloActivo`.
- [ ] Hacer `pop()` del instrumento correspondiente de la `bandeja` antes de cada paso.
- [ ] Reducir `energiaActual` en 10 por cada paso ejecutado.

### TASK-23: Implementar `Enfermero.ejecutarAccionTurno()` y `moverHacia()` completos
**Requisito:** FEAT-01, FEAT-03  
**Depende de:** TASK-06  
- [ ] `moverHacia(destino, plano)`: calcula un paso en dirección a `destino` verificando que la celda siguiente no sea `PARED`.
- [ ] `ejecutarAccionTurno()`: mueve al `pacienteAsignado` y al enfermero `velocidadAccion` celdas hacia el destino asignado.
- [ ] Actualizar `ubicacionMatriz` del enfermero y del paciente en cada movimiento.

### TASK-24: Implementar `GestorTurnos`
**Requisito:** FEAT-06, FEAT-14  
**Depende de:** TASK-13, TASK-19  
- [ ] Atributos: `rotacionTurnos` (RotacionTurnos), `jornada` (int), `turno` (int).
- [ ] `avanzarTurno()`: llama `rotacionTurnos.avanzar()`; si `completoVuelta()`, incrementa `jornada` y llama `restaurarEnergia()` en todo el personal.
- [ ] `getMedicoActivo()`: retorna el `PersonalMedico` apuntado por `actual` en `rotacionTurnos`.

### TASK-25: Implementar `GeneradorEmergencias`
**Requisito:** FEAT-14  
**Depende de:** TASK-18, TASK-19  
- [ ] Atributos: `intervaloTurnos` (int, configurable), `grafoCiudad`.
- [ ] `intentarGenerarAccidente(int turnoActual)`: si `turnoActual % intervaloTurnos == 0`, elige un vértice no-hospital aleatorio y crea un `Paciente` con gravedad aleatoria (5–9).
- [ ] Retorna el `Paciente` generado o `null` si no corresponde generar en este turno.

---

## Fase 4 — Integración de Tratamientos y Excepciones

### TASK-26: Completar `CirugiaLaser.aplicarEfecto()`
**Requisito:** FEAT-12, FEAT-13  
**Depende de:** TASK-08, TASK-09, TASK-20  
- [ ] `aplicarEfecto(Paciente, Quirofano)` usa el quirófano recibido. Si es null o `ocupado`, lanza `QuirofanoOcupadoException`. No lee `MotorJuego`.
- [ ] Reducir `nivelGravedad` del paciente en 4 (mínimo 1).

### TASK-27: Integrar captura de excepciones en `MotorJuego`
**Requisito:** FEAT-13  
**Depende de:** TASK-09, TASK-19  
- [ ] Envolver cada paso del bucle en `try-catch` para `PacienteCriticoException`, `QuirofanoOcupadoException`, `ProtocoloIncompletoException`.
- [ ] Al capturar, llamar `HUDEmergencias.mostrarAlerta(excepcion, colorANSI)`.
- [ ] `PacienteCriticoException`: forzar pausa táctica hasta que el jugador confirme atención.

---

## Fase 5 — Interfaz de Consola y HUD

### TASK-28: Implementar `RenderizadorMatriz`
**Requisito:** FEAT-03  
**Depende de:** TASK-03, TASK-19  
- [ ] `render(CeldaHospital[][] plano, List<EntidadHospitalaria> entidades)`: imprime el plano completo.
- [ ] Usar caracteres: `#` pared, `.` pasillo, `+` puerta, inicial de sala para `SALA`.
- [ ] Superponer iniciales del personal y `P` para pacientes sobre sus celdas.
- [ ] Limpiar pantalla entre turnos con `\033[H\033[2J`.

### TASK-29: Implementar `HUDEmergencias`
**Requisito:** FEAT-07  
**Depende de:** TASK-14, TASK-19  
- [ ] `render(CarruselEmergencias carrusel)`: muestra el HUD con el paciente en foco, su gravedad como barra y su tiempo de espera.
- [ ] `mostrarAlerta(CyberHospitalException e, String colorANSI)`: imprime el mensaje con el color indicado y lo resetea con `\u001B[0m`.

### TASK-30: Implementar `InterfazConsola`
**Requisito:** FEAT-14  
**Depende de:** TASK-28, TASK-29, TASK-19  
- [ ] Leer input del jugador con `Scanner`.
- [ ] Mapear teclas: `Q`/`E` → ciclar carrusel, `S`/`N` → responder árbol de diagnóstico, `U` → deshacer diagnóstico, `ENTER` → confirmar acción.
- [ ] Llamar a `MotorJuego.ejecutarTurno()` tras cada confirmación.
- [ ] Mostrar pantalla de GAME OVER con tasa final de supervivencia.

---

## Fase 6 — Pulido y Balance

### TASK-31: Ajustar dificultad progresiva
**Requisito:** FEAT-14  
**Depende de:** TASK-25  
- [ ] Cada 5 jornadas, reducir `intervaloTurnos` del `GeneradorEmergencias` en 1 (mínimo 2).
- [ ] Cada 3 jornadas, incrementar `nivelGravedad` base de los pacientes generados en 1 (máximo 9).

### TASK-32: Inicializar el plano de hospital predeterminado
**Requisito:** FEAT-03  
**Depende de:** TASK-07, TASK-19  
- [ ] Definir el layout 15×20 completo en `MotorJuego.inicializar()`.
- [ ] Colocar `Quirofano` en (1,5), `SalaTriaje` en (1,11), `Farmacia` en (3,5), `EstacionAmbulancias` en (3,11).
- [ ] Asegurarse de que todos los pasillos entre salas estén conectados (sin bloques de pared que corten el camino).

### TASK-33: Pruebas manuales del bucle completo
- [ ] Jugar al menos 3 turnos completos verificando que las 7 fases del bucle ocurren en orden.
- [ ] Verificar que `PacienteCriticoException` se muestra en rojo y pausa el turno.
- [ ] Verificar que `ProtocoloIncompletoException` revierte al paso anterior y no marca la cirugía como completa.
- [ ] Verificar que el `CarruselEmergencias` cicla infinitamente con Q/E sin `NullPointerException`.
- [ ] Verificar que Dijkstra retorna una ruta válida en el grafo predeterminado.
