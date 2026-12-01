# Software Design Document (SDD)
## CyberHospital — Juego de Gestión Hospitalaria Futurista
**Versión:** 1.1  
**Lenguaje:** Java 17+  
**Paradigma:** Programación Orientada a Objetos  
**Fecha:** 2026

---

## 1. Visión General

CyberHospital es un juego de gestión por turnos. El jugador dirige un hospital futurista con recursos limitados: despacha ambulancias, recorre un diagnóstico, dirige la cirugía paso a paso y gestiona emergencias desde la consola, la interfaz web o la interfaz JavaFX alternativa. Una excepción crítica pausa el turno hasta que el jugador confirma.

**Objetivo del jugador:** Mantener la tasa de supervivencia de pacientes por encima del umbral mínimo por turno, usando eficientemente al personal médico, el instrumental quirúrgico y los recursos del hospital.

---

## 2. Arquitectura del Sistema

### 2.1 Estructura de Paquetes

```
com.cyberhospital
 ├── modelos/
 │    ├── EntidadHospitalaria.java      # Clase abstracta raíz
 │    ├── personas/
 │    │    ├── Persona.java
 │    │    ├── Paciente.java
 │    │    ├── PersonalMedico.java
 │    │    ├── Cirujano.java
 │    │    └── Enfermero.java
 │    ├── salas/
 │    │    ├── Sala.java
 │    │    ├── Quirofano.java
 │    │    ├── SalaTriaje.java
 │    │    ├── Farmacia.java
 │    │    └── EstacionAmbulancias.java
 │    ├── tratamientos/
 │    │    ├── Tratamiento.java
 │    │    ├── CirugiaLaser.java
 │    │    ├── Nanobots.java
 │    │    └── SueroCriogenico.java
 │    └── hospital/
 │         ├── CeldaHospital.java
 │         └── SignoVital.java
 ├── estructuras/
 │    ├── listas/
 │    │    ├── ListaSimple.java
 │    │    ├── ListaDoble.java
 │    │    ├── ListaCircularSimple.java
 │    │    └── ListaCircularDoble.java
 │    ├── lineales/
 │    │    ├── Pila.java
 │    │    └── Cola.java
 │    ├── arboles/
 │    │    ├── NodoDiagnostico.java
 │    │    └── ArbolDiagnostico.java
 │    └── grafos/
 │         ├── VerticeDistrito.java
 │         ├── AristaRuta.java
 │         └── GrafoCiudad.java
 ├── logica/
 │    ├── MotorJuego.java
 │    ├── GestorTurnos.java
 │    └── GeneradorEmergencias.java
 ├── excepciones/
 │    ├── PacienteCriticoException.java
 │    ├── QuirofanoOcupadoException.java
 │    └── ProtocoloIncompletoException.java
 └── ui/
      ├── InterfazConsola.java
      ├── RenderizadorMatriz.java
      └── HUDEmergencias.java
```

---

## 3. Modelo de Clases

### 3.1 Jerarquía de Entidades

#### `EntidadHospitalaria` (abstracta)
Clase raíz de todo objeto con identidad dentro del hospital.

| Atributo | Tipo | Descripción |
|---|---|---|
| `id` | `String` | Identificador único UUID |
| `nombre` | `String` | Nombre visible en UI |
| `ubicacionMatriz` | `int[2]` | Posición `[fila, columna]` en `planoPiso` |

```
EntidadHospitalaria
 ├── Persona
 │    ├── Paciente
 │    └── PersonalMedico
 │         ├── Cirujano
 │         └── Enfermero
 └── Sala
      ├── Quirofano
      ├── SalaTriaje
      ├── Farmacia
      └── EstacionAmbulancias
```

---

### 3.2 Subclases de Persona

#### `Paciente`
| Atributo | Tipo | Descripción |
|---|---|---|
| `nivelGravedad` | `int` (1–10) | 10 = muerte inminente |
| `tiempoVidaRestante` | `int` | Turnos restantes antes de muerte |
| `sintomas` | `String[]` | Lista de síntomas activos |
| `historialSignos` | `SignoVital[8]` | Vector circular de últimas 8 lecturas |
| `historialClinico` | `HistorialClinico` | Lista doblemente enlazada de intervenciones |
| `diagnostico` | `Diagnostico` | Resultado del árbol de decisión |

**Regla de alerta:** `detectarParoCardiaco()` mira solo el ritmo cardíaco y solo retorna boolean. Con menos de 3 lecturas retorna `false`. `MotorJuego` lanza `PacienteCriticoException` cuando el método retorna `true`.

#### `PersonalMedico` (abstracta)
| Atributo | Tipo | Descripción |
|---|---|---|
| `velocidadAccion` | `int` | Pasos que puede ejecutar por turno |
| `energiaActual` | `int` | Fatiga acumulada |

**Método abstracto:** `ejecutarAccionTurno(CeldaHospital[][] plano)`

#### `Cirujano` extends `PersonalMedico`
- `velocidadAccion` alta (3 pasos/turno en protocolo quirúrgico).
- `ejecutarAccionTurno()`: avanza al siguiente nodo de `ListaProtocolo` y extrae el instrumento superior de `PilaBandejaQuirurgica`.

#### `Enfermero` extends `PersonalMedico`
- Alta velocidad de traslado en la matriz (2 celdas/turno).
- `ejecutarAccionTurno()`: estabiliza signos vitales del paciente asignado y lo mueve en `planoPiso` hacia la sala destino.

---

### 3.3 Subclases de Sala

| Clase | Capacidad | Atributos adicionales |
|---|---|---|
| `Quirofano` | 1 paciente | `ocupado: boolean`, `bandeja: PilaBandejaQuirurgica`, `protocoloActivo: ListaProtocolo` |
| `SalaTriaje` | N pacientes | `colaEspera: ColaTriaje` |
| `Farmacia` | — | `inventarioMedicamentos: Map<String, Integer>` |
| `EstacionAmbulancias` | M unidades | `ambulanciasDisponibles: int` |

---

### 3.4 Tratamientos

Clase abstracta `Tratamiento` con método polimórfico:

```java
public abstract void aplicarEfecto(Paciente p, Quirofano q);
```

| Subclase | Efecto en `aplicarEfecto()` |
|---|---|
| `CirugiaLaser` | Recibe el `Quirofano` por parámetro. Si es null o está ocupado, lanza `QuirofanoOcupadoException`. Si no, baja la gravedad en 4 (mínimo 1). |
| `Nanobots` | Escribe 3 signos estables. El motor solo lo llama si `Farmacia` tiene stock. |
| `SueroCriogenico` | Pone `turnosCongelado = 5` y baja 1 de gravedad. El motor aplica el resto del congelamiento turno a turno. |

---

### 3.5 Interfaces

#### `Monitoreable`
```java
public interface Monitoreable {
    SignoVital[] obtenerHistorialSignos();
    void registrarSignoVital(SignoVital sv);
    boolean detectarParoCardiaco(); // true si últimas 3 lecturas bajan consecutivamente
}
```
Implementada por: `Paciente`.

#### `Enrutable`
```java
public interface Enrutable {
    int[] getPosicionActual();
    void moverHacia(int[] destino, CeldaHospital[][] plano);
    List<int[]> calcularRuta(int[] origen, int[] destino, CeldaHospital[][] plano);
}
```
Implementada por: `Enfermero`. El despacho de ambulancias es un viaje sobre `GrafoCiudad`, no una clase `Ambulancia`.

---

## 4. Estructuras de Datos

### 4.1 Vector — `SignoVital[8]`

**Ubicación:** atributo `historialSignos` en `Paciente`.  
**Tamaño fijo:** 8 posiciones. Funciona como buffer circular con índice `cabeza`.

```
Índice:  [0]   [1]   [2]   [3]   [4]   [5]   [6]   [7]
Lectura:  98    97    95    93    ...   ...   ...   ...
                             ↑
                          cabeza (siguiente escritura aquí)
```

**Operación clave:**
- `registrarSignoVital(sv)`: escribe en `cabeza`, incrementa `cabeza % 8`.
- `detectarParoCardiaco()`: evalúa las últimas 3 posiciones por orden de inserción y retorna `true` si sus ritmos son estrictamente decrecientes. `MotorJuego` lanza `PacienteCriticoException` cuando recibe `true`.

---

### 4.2 Matriz — `CeldaHospital[15][20]`

**Ubicación:** `MotorJuego.planoPiso`.

Cada celda tiene un tipo:

| Enum `TipoCelda` | Descripción |
|---|---|
| `PARED` | Obstáculo, bloquea movimiento |
| `PASILLO` | Libre para caminar |
| `PUERTA` | Transición entre zonas |
| `SALA` | Referencia a objeto `Sala` |

**Uso:**
- `Enrutable.moverHacia()` valida que la celda destino no sea `PARED`.
- `RenderizadorMatriz` imprime el plano en consola con caracteres ASCII por tipo y posición del personal.

---

### 4.3 Listas Enlazadas

#### Lista Simplemente Enlazada — `ListaProtocolo`

**Propósito:** Pasos obligatorios de una cirugía, en orden estricto.

```
[Anestesia] -> [Incisión Láser] -> [Extracción] -> [Sutura] -> null
      ↑
  pasoActual
```

- Solo se puede acceder al nodo `pasoActual`; no se puede saltar al siguiente sin completar el actual.
- Avanzar sin completar el paso lanza `ProtocoloIncompletoException`.
- Al llegar a `null`, la cirugía se marca como completada.

**Clase `NodoPaso`:** `descripcion: String`, `completado: boolean`, `siguiente: NodoPaso`.

---

#### Lista Doblemente Enlazada — `HistorialClinico`

**Propósito:** Registro cronológico de intervenciones y diagnósticos del paciente.

```
null <- [Triaje Inicial] <-> [Diagnóstico: Sepsis] <-> [CirugiaLaser aplicada] -> null
                                                                 ↑
                                                           cursorActual
```

- `navegarAtras()`: mueve `cursorActual` al nodo `anterior` para revisar intervenciones previas.
- `navegarAdelante()`: regresa hacia el estado más reciente.
- `agregarIntervención(desc)`: inserta al final y mueve `cursorActual` al nuevo nodo.

**Uso en juego:** antes de aplicar un medicamento, el jugador puede navegar el historial para verificar alergias o tratamientos previos.

---

#### Lista Simplemente Enlazada Circular — `RotacionTurnos`

**Propósito:** Ciclo continuo de guardias del personal médico y mantenimiento de generadores.

```
[Cirujano A] -> [Enfermero B] -> [Enfermero C] -> [Cirujano D]
      ↑_______________________________________________|
```

- `avanzarTurno()`: `actual = actual.siguiente` sin condición de parada (nunca llega a `null`).
- Cada vez que el `GestorTurnos` llama `avanzarTurno()`, el médico activo cambia.
- Si `actual` completa una vuelta completa, se incrementa el contador de jornada y se restaura energía.

---

#### Lista Doblemente Enlazada Circular — `CarruselEmergencias`

**Propósito:** Selector en HUD de camillas críticas y drones activos.

```
... <-> [Emergencia 3] <-> [Emergencia 1] <-> [Emergencia 2] <-> ...
                                 ↑
                           foco (pantalla)
```

- `ciclarDerecha()` (tecla `E`): `foco = foco.siguiente`.
- `ciclarIzquierda()` (tecla `Q`): `foco = foco.anterior`.
- Nunca llega a `null`; siempre hay una emergencia en foco si la lista no está vacía.
- Agregar o eliminar una emergencia reajusta los punteros `anterior`/`siguiente` del vecino.

---

### 4.4 Pila — `PilaBandejaQuirurgica` (LIFO)

**Propósito:** Instrumental esterilizado del quirófano.

```
Tope →  [Cauterizador]
        [PinzasMagneticas]
Fondo → [BisturiPlasma]
```

- Para usar `BisturiPlasma`, el cirujano debe hacer `pop()` de `Cauterizador` y `PinzasMagneticas` primero.
- `push(instrumento)`: al esterilizar un instrumento nuevo.
- `pop()`: al usarlo en la cirugía (lo elimina de la bandeja).
- `peek()`: inspecciona sin consumir.

**Segunda pila — `PilaDecisiones`:**
- Cada respuesta apila el `NodoDiagnostico` actual. No hay clase `AccionDiagnostico`.
- El botón "Rebobinar Diagnóstico" (Undo) hace `pop()` y revierte el estado del `ArbolDiagnostico` al nodo padre.

---

### 4.5 Cola — `ColaTriaje` (FIFO)

**Propósito:** Sala de espera de recepción.

```
Frente → [Paciente A: 3s] [Paciente B: 8s] [Paciente C: 15s] ← Fondo
```

- `enqueue(paciente)`: llega desde la ambulancia.
- `dequeue()`: el enfermero atiende al paciente del frente.
- Cada cierre de turno se decrementa el tiempo de todos los nodos.
- Primera vez en 0: gravedad +2 (tope 10), excepción crítica, recarga de 3 turnos.
- Segunda vez en 0: el paciente muere, sale de la cola y la fila sigue.

---

### 4.6 Árbol Binario de Decisión — `ArbolDiagnostico`

**Propósito:** Sistema experto de diagnóstico síntoma a síntoma.

```
                [¿Temperatura > 39°C?]
               /                      \
            Sí                          No
  [¿Frecuencia cardíaca > 120?]    [¿Dolor torácico?]
       /           \                  /          \
     Sí            No               Sí            No
[Sepsis]    [Infección]     [Infarto Agudo]  [Contusión]
```

- Nodo interno: `pregunta: String`, `hijoIzq (Sí)`, `hijoDer (No)`.
- Nodo hoja: `diagnostico: String`, `tratamientoRequerido: Tratamiento`.
- Recorrido: el jugador responde Sí/No en cada nodo hasta una hoja.
- `PilaDecisiones` guarda el camino para el Undo.

---

### 4.7 Grafo Ponderado Dirigido — `GrafoCiudad`

**Propósito:** Mapa de la ciudad para despacho de ambulancias.

**Representación:** listas de adyacencia (`Map<VerticeDistrito, List<AristaRuta>>`).

```
Hospital Central ──(5)── Distrito Norte ──(3)── Zona Industrial
Hospital Central ──(20)─ Zona Industrial          ← BFS la prefiere (1 salto)
Hospital Central ──(8)── Distrito Sur ──(4)── Zona Residencial ──(4)── Clínica Aliada
Accidente dinámico ──(2, ambos sentidos)── distrito no médico
```

Dijkstra desde Zona Industrial hasta Hospital Central va por Norte (8 min), no por la arista de 20. `hospitalMasCercano` retorna un `VerticeDistrito`.

| Clase | Atributos |
|---|---|
| `VerticeDistrito` | `id`, `nombre`, `esCentroMedico: boolean` |
| `AristaRuta` | `origen`, `destino`, `pesoMinutos: int` |

**Algoritmos implementados:**

- **Dijkstra** (`GrafoCiudad.rutaMasRapida(origen, destino)`): calcula la ruta óptima para despachar una ambulancia hacia el accidente. Usa `PriorityQueue` interna con distancias acumuladas.
- **BFS** (`GrafoCiudad.hospitalMasCercano(origen)`): si `SalaTriaje` está llena, busca el hospital aliado más próximo en términos de saltos (sin considerar pesos), derivando al paciente.

---

## 5. Excepciones Propias

| Excepción | Cuándo se lanza | Efecto en juego |
|---|---|---|
| `PacienteCriticoException` | 3 signos vitales consecutivos en caída, o tiempo de espera en cola llega a 0 | Pausa táctica obligatoria; el jugador debe atender al paciente en ese turno |
| `QuirofanoOcupadoException` | Se intenta asignar un paciente a un `Quirofano` con `ocupado = true` | Bloquea la asignación; sugiere esperar o derivar |
| `ProtocoloIncompletoException` | Se intenta avanzar un paso con `completado == false` | El paso no avanza, la cirugía sigue abierta y el cirujano pierde 5 de energía |

Todas extienden `CyberHospitalException extends RuntimeException`.

---

## 6. Bucle de Juego (Game Loop)

```
┌──────────────────────────────────────────────────────────┐
│                    INICIO DE TURNO                       │
│                                                          │
│  1. DESPACHO (Grafo + Dijkstra)                          │
│     GeneradorEmergencias crea accidente en distrito.     │
│     Jugador ejecuta Dijkstra → elige ruta ambulancia.    │
│                                                          │
│  2. RECEPCIÓN (Cola + Vector)                            │
│     Paciente llega → enqueue(ColaTriaje).                │
│     Comienza registro en SignoVital[8] cada turno.       │
│                                                          │
│  3. DIAGNÓSTICO (Árbol Binario + Pila)                   │
│     Jugador recorre ArbolDiagnostico respondiendo Sí/No. │
│     PilaDecisiones guarda el camino (Undo disponible).   │
│                                                          │
│  4. TRASLADO (Matriz + Enrutable)                        │
│     Enfermero mueve paciente por planoPiso al Quirofano. │
│     Validación de celdas; lanza excepción si hay pared.  │
│                                                          │
│  5. CIRUGÍA (ListaProtocolo + Pila Bandeja)              │
│     Cirujano ejecuta paso a paso ListaProtocolo.         │
│     Extrae instrumentos de PilaBandejaQuirurgica.        │
│     ProtocoloIncompletoException si se salta un paso.    │
│                                                          │
│  6. CONTROL GLOBAL (Listas Circulares + Lista Doble)     │
│     CarruselEmergencias: Q/E para ciclar emergencias.    │
│     HistorialClinico: revisar alergias/tratamientos.     │
│     Al final del turno: RotacionTurnos.avanzarTurno().   │
│                                                          │
│  7. EVALUACIÓN                                           │
│     Calcular tasa de supervivencia del turno.            │
│     ¿Umbral mínimo superado? → Continuar. Si no → Game Over│
└──────────────────────────────────────────────────────────┘
```

---

## 7. Diseño de Clases Clave (Firmas)

```java
// modelos/EntidadHospitalaria.java
public abstract class EntidadHospitalaria {
    protected String id;
    protected String nombre;
    protected int[] ubicacionMatriz; // [fila, columna]
}

// modelos/personas/PersonalMedico.java
public abstract class PersonalMedico extends Persona {
    protected int velocidadAccion;
    protected int energiaActual;
    public abstract void ejecutarAccionTurno(CeldaHospital[][] plano);
}

// modelos/personas/Cirujano.java
public class Cirujano extends PersonalMedico {
    private ListaProtocolo protocoloActivo;
    private PilaBandejaQuirurgica bandeja;
    @Override
    public void ejecutarAccionTurno(CeldaHospital[][] plano) { ... }
}

// modelos/tratamientos/Tratamiento.java
public abstract class Tratamiento {
    protected String nombre;
    protected int costoRecurso;
    public abstract void aplicarEfecto(Paciente p, Quirofano q);
}

// estructuras/grafos/GrafoCiudad.java
public class GrafoCiudad {
    private Map<VerticeDistrito, List<AristaRuta>> adyacencia;
    public List<VerticeDistrito> rutaMasRapida(VerticeDistrito origen, VerticeDistrito destino) { /* Dijkstra */ }
    public VerticeDistrito hospitalMasCercano(VerticeDistrito origen) { /* BFS, un vértice */ }
}

// excepciones/PacienteCriticoException.java
public class PacienteCriticoException extends CyberHospitalException {
    public PacienteCriticoException(Paciente p) {
        super("Paciente " + p.getNombre() + " en estado crítico.");
    }
}
```

---

## 8. Tabla Resumen: Estructura de Datos → Uso en Juego

| Estructura | Clase Java | Dónde se usa | Operación clave |
|---|---|---|---|
| Vector `SignoVital[8]` | `Paciente` | Monitor de signos vitales | Buffer circular, detección de paro |
| Matriz `CeldaHospital[15][20]` | `MotorJuego` | Plano físico del hospital | Validación de movimiento |
| Lista Simple | `ListaProtocolo` | Pasos de cirugía | Avance lineal sin saltos |
| Lista Doble | `HistorialClinico` | Expediente del paciente | Navegación bidireccional |
| Lista Circular Simple | `RotacionTurnos` | Turnos del personal | Ciclo infinito sin `null` |
| Lista Circular Doble | `CarruselEmergencias` | HUD de emergencias activas | Ciclar Q/E sin límite |
| Pila (LIFO) | `PilaBandejaQuirurgica`, `PilaDecisiones` | Instrumental quirúrgico, Undo | `push`, `pop`, `peek` |
| Cola (FIFO) | `ColaTriaje` | Sala de espera | `enqueue`, `dequeue`, tiempo límite |
| Árbol Binario | `ArbolDiagnostico` | Sistema de diagnóstico | Recorrido Sí/No hasta hoja |
| Grafo Dirigido Ponderado | `GrafoCiudad` | Mapa de ciudad | Dijkstra (ruta), BFS (hospital cercano) |

---

## 9. Consideraciones de Implementación

### Orden de desarrollo recomendado

1. **Fase 1 — Modelos base:** `EntidadHospitalaria`, `Paciente`, `PersonalMedico`, `Sala`. Sin lógica de juego aún.
2. **Fase 2 — Estructuras:** Implementar todas las clases de `estructuras/` con pruebas unitarias independientes.
3. **Fase 3 — Motor:** `MotorJuego` integra la matriz, el grafo y la cola de triaje. Turnos funcionales.
4. **Fase 4 — Cirugía:** `ListaProtocolo`, `PilaBandejaQuirurgica`, excepciones y validaciones.
5. **Fase 5 — HUD:** `CarruselEmergencias`, `HistorialClinico`, renderizado de consola.
6. **Fase 6 — Balance:** `GeneradorEmergencias`, dificultad progresiva, condición de Game Over.

### Notas de diseño

- Las estructuras de datos en `estructuras/` deben ser implementaciones propias (no usar `java.util.LinkedList` para las listas del enunciado), pero `PriorityQueue` de Java puede usarse internamente en Dijkstra.
- Cada excepción propia debe imprimirse en el HUD con un color distinto (ANSI en consola) para que el jugador las distinga visualmente.
- El `MotorJuego` mantiene el estado global; las clases de modelo no se conocen entre sí directamente, sino a través del motor (patrón Mediator ligero).

### Recepción segura y preparación para otras interfaces

- La UI emite valores de `AccionJugador`; `MotorJuego.aplicarAccion()` valida
  cada comando según el estado actual y devuelve `ResultadoAccion` con el
  resultado y el snapshot actualizado. Las acciones no contienen referencias a
  nodos, pacientes mutables ni estructuras internas.
- `VistaJuego` recibe snapshots y un despachador de acciones, nunca una
  referencia a `MotorJuego` ni al árbol de diagnóstico. Las acciones fuera de
  contexto se rechazan sin mutar el estado.
- El acceso público al estado del juego se realiza por `obtenerEstado()`. Los
  getters de implementación que exponen colecciones o estructuras quedan
  restringidos al paquete de lógica; el snapshot copia listas y síntomas.
- La ejecución del turno sigue siendo síncrona dentro del motor. La vista web
  ejecuta el motor en un hilo de trabajo y espera cada decisión en una cola;
  `GET /api/estado` publica snapshots y `POST /api/accion` entrega el comando
  pendiente. No se requiere una segunda máquina de estados para reanudar el turno.
- Si triaje está lleno al llegar una ambulancia, el motor busca un centro médico
  alcanzable desde el distrito del accidente y excluye al Hospital Central, que
  es el hospital que está lleno. La derivación se registra por separado y no
  afecta a la cola, a los pacientes activos ni a la tasa de supervivencia local.
- Si no hay un centro alternativo alcanzable, el paciente permanece pendiente
  de recepción bajo observación del hospital. Cuenta en sus estadísticas, su
  estado vital sigue avanzando y el motor vuelve a evaluarlo cada turno hasta
  admitirlo cuando se libera una plaza; no lo descarta ni lo deja inmune al
  deterioro.
- Las interfaces implementan `VistaJuego`; el motor no depende de una clase de
  vista concreta. `MotorJuego.obtenerEstado()` entrega snapshots inmutables y
  `actualizarSnapshot()` publica el estado más reciente antes de decisiones y
  al cerrar cada fase.
- La consola, JavaFX y la web resuelven las decisiones mediante `AccionJugador`.
  La web las recibe por la API y el motor valida el contexto antes de aplicarlas.
- Una entrada cerrada en consola se informa como partida interrumpida, no como
  `GAME OVER`. Las opciones de despacho, triaje y cirugía rechazan entradas
  desconocidas y vuelven a preguntar.
- Ejecutar `mvn test` compila y ejecuta las pruebas funcionales y las
  simulaciones pasivas. En Windows, `.\run-tests.ps1` también permite ejecutar
  las mismas pruebas usando un directorio temporal.
