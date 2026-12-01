# Especificación de Requisitos — CyberHospital
**Versión:** 1.1  
**Proyecto:** CyberHospital — Juego de Gestión Hospitalaria Futurista  
**Lenguaje:** Java 17+  
**Ritmo:** por turnos. No hay simulación en tiempo real.

---

## Introducción

CyberHospital es un juego de gestión y estrategia táctica por turnos. El jugador dirige un hospital futurista con recursos limitados: despacha ambulancias, diagnostica pacientes, dirige cirugías paso a paso y gestiona múltiples emergencias simultáneas desde la consola o la interfaz web.

---

## Requisitos

### FEAT-01 — Modelo de Entidades del Hospital

**Como** desarrollador,  
**quiero** una jerarquía de clases que modele todas las entidades del hospital,  
**para que** el sistema tenga una base orientada a objetos coherente y extensible.

**Criterios de aceptación:**
- [ ] Existe una clase abstracta `EntidadHospitalaria` con atributos `id` (String UUID), `nombre` (String) y `ubicacionMatriz` (int[2]).
- [ ] `Persona` extiende `EntidadHospitalaria` y es la raíz de las entidades humanas.
- [ ] `Paciente` extiende `Persona` con atributos `nivelGravedad` (int 1–10), `tiempoVidaRestante` (int), `sintomas` (String[]).
- [ ] `PersonalMedico` extiende `Persona`, es abstracta, y declara el método abstracto `ejecutarAccionTurno(CeldaHospital[][] plano)`.
- [ ] `Cirujano` extiende `PersonalMedico` con `velocidadAccion = 3`; su `ejecutarAccionTurno()` avanza la `ListaProtocolo` y extrae de `PilaBandejaQuirurgica`.
- [ ] `Enfermero` extiende `PersonalMedico` con velocidad de traslado de 2 celdas/turno; su `ejecutarAccionTurno()` estabiliza signos vitales y mueve al paciente en la matriz.
- [ ] `Sala` extiende `EntidadHospitalaria` y es la raíz de las salas.
- [ ] Existen subclases `Quirofano`, `SalaTriaje`, `Farmacia` y `EstacionAmbulancias`.

---

### FEAT-02 — Monitoreo de Signos Vitales (Vector)

**Como** jugador,  
**quiero** que cada paciente tenga un historial de signos vitales en tiempo real,  
**para** detectar deterioros y reaccionar antes de que el paciente muera.

**Criterios de aceptación:**
- [ ] Cada `Paciente` tiene un arreglo `SignoVital[8]` llamado `historialSignos` que funciona como buffer circular.
- [ ] El método `registrarSignoVital(SignoVital sv)` escribe en la posición `cabeza` y avanza `cabeza = (cabeza + 1) % 8`.
- [ ] `SignoVital` tiene atributos `ritmoCardiaco` (int), `presion` (int) y `oxigenacion` (int).
- [ ] `detectarParoCardiaco()` retorna `true` solo si hay al menos 3 lecturas no nulas y sus `ritmoCardiaco`, en orden de inserción, son estrictamente decrecientes. No mira la presión. Con menos de 3 lecturas retorna `false`. No lanza excepciones.
- [ ] Quien llama a `registrarSignoVital` (el `MotorJuego`) lanza `PacienteCriticoException` si `detectarParoCardiaco()` acaba de retornar `true`.
- [ ] `Paciente` implementa la interfaz `Monitoreable`.

---

### FEAT-03 — Plano Físico del Hospital (Matriz)

**Como** jugador,  
**quiero** ver y navegar el plano del hospital en la consola,  
**para** mover al personal médico y los pacientes entre salas.

**Criterios de aceptación:**
- [ ] `MotorJuego` contiene una matriz `CeldaHospital[15][20]` llamada `planoPiso`.
- [ ] `CeldaHospital` tiene un atributo `tipo` del enum `TipoCelda` con valores `PARED`, `PASILLO`, `PUERTA`, `SALA`.
- [ ] Las celdas de tipo `SALA` tienen una referencia al objeto `Sala` correspondiente.
- [ ] El movimiento de cualquier `Enrutable` valida que la celda destino no sea `PARED`; si lo es, el movimiento se cancela.
- [ ] `RenderizadorMatriz` imprime el plano en consola usando caracteres ASCII distintos por tipo de celda y muestra la posición del personal con sus iniciales.

---

### FEAT-04 — Protocolo Quirúrgico (Lista Simple)

**Como** jugador,  
**quiero** que las cirugías tengan pasos obligatorios en orden fijo,  
**para** que no pueda saltarme etapas críticas del procedimiento.

**Criterios de aceptación:**
- [ ] `ListaProtocolo` es una lista simplemente enlazada propia de nodos `NodoPaso`. No extiende `ListaSimple`: `NodoPaso` ya es el eslabón. El paso de anestesia no consume instrumento; los tres siguientes hacen `pop()` de la bandeja.
- [ ] `NodoPaso` tiene atributos `descripcion` (String), `completado` (boolean) y `siguiente` (NodoPaso).
- [ ] El cirujano solo puede acceder al nodo `pasoActual`; avanzar requiere que `pasoActual.completado == true`.
- [ ] Si se intenta avanzar con `completado == false`, se lanza `ProtocoloIncompletoException`.
- [ ] Al llegar el `pasoActual` a `null`, la cirugía queda marcada como completada en el `Quirofano`.
- [ ] El protocolo predeterminado tiene 4 pasos: Anestesia → Incisión Láser → Extracción → Sutura.

---

### FEAT-05 — Historial Clínico del Paciente (Lista Doble)

**Como** jugador,  
**quiero** revisar el historial de intervenciones de un paciente,  
**para** evitar aplicar tratamientos duplicados o medicamentos con alergias conocidas.

**Criterios de aceptación:**
- [ ] `HistorialClinico` es una lista doblemente enlazada con nodos que tienen `descripcion` (String), `timestamp` (int turno), `anterior` y `siguiente`.
- [ ] `agregarIntervencion(String desc, int turno)` inserta al final y mueve `cursorActual` al nuevo nodo.
- [ ] `navegarAtras()` mueve `cursorActual` al nodo `anterior`; no hace nada si ya es el primero.
- [ ] `navegarAdelante()` mueve `cursorActual` al nodo `siguiente`; no hace nada si ya es el último.
- [ ] Cada `Paciente` tiene su propio `HistorialClinico` inicializado con la entrada "Triaje Inicial".

---

### FEAT-06 — Rotación de Turnos del Personal (Lista Circular Simple)

**Como** sistema,  
**quiero** rotar automáticamente los turnos del personal médico,  
**para** simular guardias continuas sin que el ciclo se interrumpa.

**Criterios de aceptación:**
- [ ] `RotacionTurnos` es una lista simplemente enlazada circular; el último nodo apunta al primero.
- [ ] `avanzarTurno()` hace `actual = actual.siguiente` sin ninguna condición de parada.
- [ ] `completoVuelta()` es `false` al construir la lista. Pasa a `true` solo en la llamada a `avanzar()` que vuelve a caer en el nodo `inicio`. `GestorTurnos` incrementa la jornada y restaura la energía únicamente en ese caso.
- [ ] Se puede agregar y remover personal de la rotación reajustando los punteros `siguiente`.

---

### FEAT-07 — Carrusel de Emergencias en HUD (Lista Circular Doble)

**Como** jugador,  
**quiero** ciclar entre las emergencias activas con las teclas Q y E,  
**para** supervisar múltiples pacientes críticos desde la misma pantalla.

**Criterios de aceptación:**
- [ ] `CarruselEmergencias` es una lista doblemente enlazada circular.
- [ ] `ciclarDerecha()` avanza `foco = foco.siguiente`.
- [ ] `ciclarIzquierda()` retrocede `foco = foco.anterior`.
- [ ] Nunca retorna `null` si la lista tiene al menos un nodo.
- [ ] `agregarEmergencia(Paciente p)` inserta a continuación del `foco` actual y mueve el foco al nuevo nodo.
- [ ] `eliminarEmergencia()` remueve el nodo `foco` y mueve el foco al `siguiente`; si era el único nodo, `foco` queda `null`.
- [ ] `HUDEmergencias` muestra el nombre y `nivelGravedad` del paciente en `foco`.

---

### FEAT-08 — Bandeja Quirúrgica e Historial de Decisiones (Pila)

**Como** jugador,  
**quiero** gestionar el instrumental del quirófano en orden LIFO y poder deshacer diagnósticos,  
**para** controlar qué herramientas uso y corregir errores en el diagnóstico.

**Criterios de aceptación:**
- [ ] `PilaBandejaQuirurgica` implementa una pila genérica con operaciones `push(T)`, `pop()` y `peek()`.
- [ ] `pop()` lanza una excepción estándar si la pila está vacía.
- [ ] Cada `Quirofano` inicializa su bandeja con los instrumentos: BisturiPlasma (fondo), PinzasMagneticas, Cauterizador (tope).
- [ ] `PilaDecisiones` es `Pila<NodoDiagnostico>`. Cada respuesta apila el nodo actual antes de bajar al hijo. No existe la clase `AccionDiagnostico`.
- [ ] "Rebobinar Diagnóstico" hace `pop()` y deja `nodoActual` en ese nodo. Si la pila está vacía, no cambia el recorrido.

---

### FEAT-09 — Cola de Triaje con Tiempo Límite (Cola)

**Como** jugador,  
**quiero** que los pacientes en espera se deterioren si no son atendidos a tiempo,  
**para** que la gestión de prioridades tenga consecuencias reales.

**Criterios de aceptación:**
- [ ] `ColaTriaje` implementa una cola genérica FIFO con operaciones `enqueue(T)`, `dequeue()` e `isEmpty()`.
- [ ] Cada nodo de la cola almacena el `Paciente` y un `tiempoEsperaRestante` (int turnos).
- [ ] Al cierre de cada turno, `ColaTriaje` decrementa `tiempoEsperaRestante` de todos los nodos, no solo del frente.
- [ ] La gravedad queda siempre entre 1 y 10. La primera vez que un nodo llega a 0, `nivelGravedad` sube 2 (tope 10), se lanza `PacienteCriticoException`, `yaEscalado` pasa a `true` y el tiempo se recarga a 3. No se repite el aviso en el mismo turno.
- [ ] Si un nodo ya escalado vuelve a llegar a 0, el paciente muere, sale de la cola y cuenta como fallecido. La cola sigue atendiendo al resto.
- [ ] `dequeue()` retorna el paciente del frente y lo elimina de la cola.

---

### FEAT-10 — Diagnóstico por Árbol de Decisión (Árbol Binario)

**Como** jugador,  
**quiero** diagnosticar a los pacientes respondiendo preguntas síntoma a síntoma,  
**para** identificar la enfermedad exacta y el tratamiento correcto.

**Criterios de aceptación:**
- [ ] `NodoDiagnostico` tiene atributos `pregunta` (String), `hijoIzq` (Sí), `hijoDer` (No), `diagnostico` (String, solo en hojas), `tratamientoRequerido` (Tratamiento, solo en hojas).
- [ ] Un nodo es hoja cuando `hijoIzq == null && hijoDer == null`.
- [ ] `ArbolDiagnostico` inicia el recorrido desde la raíz; cada respuesta Sí/No mueve al hijo correspondiente.
- [ ] Al llegar a una hoja, se asigna `diagnostico` y `tratamientoRequerido` al `Paciente`.
- [ ] El árbol predeterminado cubre al menos 4 enfermedades: Sepsis, Infección, Infarto Agudo, Contusión.
- [ ] Cada paso del recorrido se apila en `PilaDecisiones` para permitir Undo.

---

### FEAT-11 — Despacho de Ambulancias por Grafo (Dijkstra + BFS)

**Como** jugador,  
**quiero** calcular la ruta más rápida para despachar ambulancias,  
**para** minimizar el tiempo de llegada al accidente y maximizar la supervivencia del paciente.

**Criterios de aceptación:**
- [ ] `GrafoCiudad` representa la ciudad con listas de adyacencia (`Map<VerticeDistrito, List<AristaRuta>>`).
- [ ] `VerticeDistrito` tiene `id` (String), `nombre` (String) y `esCentroMedico` (boolean).
- [ ] `AristaRuta` tiene `origen`, `destino` (VerticeDistrito) y `pesoMinutos` (int).
- [ ] `rutaMasRapida(origen, destino)` implementa Dijkstra y retorna la lista ordenada de vértices de la ruta óptima.
- [ ] `hospitalMasCercano(origen)` implementa BFS por saltos y retorna un solo `VerticeDistrito` con `esCentroMedico == true`. Ignora al origen. Retorna `null` si no hay otro centro alcanzable.
- [ ] Toda arista del mapa base existe en los dos sentidos, con el mismo peso. Si no, el regreso al hospital no existe.
- [ ] Hay dos centros: Hospital Central y Clínica Aliada. Desde Zona Industrial, BFS (1 salto por la arista directa de 20 min) y Dijkstra (8 min vía Distrito Norte) no eligen el mismo camino.
- [ ] El accidente es un vértice dinámico. Cada emergencia lo reconecta en ambos sentidos (peso 2) a un distrito que no es centro médico. El generador no crea el paciente encima de un hospital.
- [ ] Si `SalaTriaje` está llena (3 pacientes), el paciente se deriva al `hospitalMasCercano` y no entra en la cola ni en la tasa de este hospital.

---

### FEAT-12 — Tratamientos Polimórficos

**Como** sistema,  
**quiero** que cada tratamiento aplique efectos distintos sobre el paciente,  
**para** que el diagnóstico correcto tenga impacto real en el juego.

**Criterios de aceptación:**
- [ ] `Tratamiento` es una clase abstracta con atributos `nombre` (String) y `costoRecurso` (int), y método abstracto `aplicarEfecto(Paciente p, Quirofano q)`.
- [ ] `aplicarEfecto(Paciente p, Quirofano q)`. El tratamiento no consulta a `MotorJuego`. El motor le pasa el quirófano.
- [ ] `CirugiaLaser` reduce `nivelGravedad` en 4 (mínimo 1). Si `q` es null o está ocupado, lanza `QuirofanoOcupadoException`.
- [ ] `Nanobots` escribe 3 signos vitales estables. `Farmacia` debe tener stock; si no, el motor no llama al tratamiento.
- [ ] `SueroCriogenico` pone `turnosCongelado = 5` y baja la gravedad en 1. Mientras `turnosCongelado > 0`, el motor no resta vida, baja 1 de gravedad por turno (mínimo 1) y descuenta el congelamiento. También gasta stock de farmacia.

---

### FEAT-13 — Excepciones Propias del Dominio

**Como** sistema,  
**quiero** lanzar excepciones específicas del dominio hospitalario,  
**para** distinguir errores de juego de errores de programación y manejarlos con lógica propia.

**Criterios de aceptación:**
- [ ] Existe una clase base `CyberHospitalException extends RuntimeException` con constructor que acepta un mensaje String.
- [ ] `PacienteCriticoException` extiende `CyberHospitalException`; recibe un `Paciente` y construye el mensaje con su nombre.
- [ ] `QuirofanoOcupadoException` extiende `CyberHospitalException`; recibe un `Quirofano` e indica su ID.
- [ ] `ProtocoloIncompletoException` extiende `CyberHospitalException`; indica el paso que falta completar. El paso no avanza, la cirugía sigue abierta y el cirujano pierde 5 de energía. No hay reversión automática.
- [ ] `MotorJuego` captura estas excepciones y las muestra en el HUD con colores ANSI distintos (rojo crítico, amarillo ocupado, naranja protocolo).

---

### FEAT-14 — Motor de Juego y Bucle de Turnos

**Como** jugador,  
**quiero** un bucle de juego funcional que integre todas las mecánicas,  
**para** poder jugar una partida completa de principio a fin.

**Criterios de aceptación:**
- [ ] `MotorJuego` mantiene el estado global: `planoPiso`, `grafoCiudad`, `colaTriaje`, `rotacionTurnos`, `carruselEmergencias` y la lista de pacientes activos.
- [ ] Cada turno sigue el orden: Despacho → Recepción → Diagnóstico → Traslado → Cirugía → Control Global → Evaluación.
- [ ] `GeneradorEmergencias` crea un accidente en el turno 1 y luego cada `intervaloTurnos` (por defecto 2), si no hay otro accidente sin despachar.
- [ ] Cada cierre de turno resta 1 a `tiempoVidaRestante` (2 si la gravedad es 10), salvo paciente congelado. En 0 el paciente muere y sale de las listas vivas.
- [ ] `EstacionAmbulancias` empieza con 2 unidades. Despachar gasta 1. Al llegar, la unidad vuelve y el paciente entra a triaje. Sin unidades no hay despacho. El viaje dura `max(1, ceil(minutosDijkstra / 5))` turnos.
- [ ] Tasa de supervivencia = vivos / (vivos + muertos) de este hospital. Sin pacientes llegados vale 1.0. GAME OVER solo si llegaron al menos 3 y la tasa baja de 0.60.
- [ ] El jugador cierra el turno cuando quiere. Mientras tanto puede ver el historial y ciclar el carrusel. Una excepción crítica pausa hasta que confirme.
