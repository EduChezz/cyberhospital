# Documento de Diseño — CyberHospital
**Versión:** 1.1  
**Proyecto:** CyberHospital — Juego de Gestión Hospitalaria Futurista

---

## 1. Arquitectura General

El sistema sigue un mediador ligero: `MotorJuego` coordina los subsistemas y les pasa los colaboradores por parámetro. Un paciente puede guardar su historial y un quirófano su bandeja. Ningún tratamiento ni sala busca al motor.

```
┌─────────────────────────────────────────────────┐
│                  MotorJuego                     │
│  planoPiso  grafoCiudad  colaTriaje  rotacion   │
└────┬──────────┬──────────┬──────────┬───────────┘
     │          │          │          │
  modelos    grafos     listas     logica
  personas   GrafoCiudad  Cola/Pila  GestorTurnos
  salas      Dijkstra/BFS  Listas    GeneradorEmerg
```

---

## 2. Estructura de Paquetes

```
com.cyberhospital
 ├── modelos/
 │    ├── EntidadHospitalaria.java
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
 │         ├── TipoCelda.java          (enum)
 │         ├── SignoVital.java
 │         └── Diagnostico.java
 ├── interfaces/
 │    ├── Monitoreable.java
 │    └── Enrutable.java
 ├── estructuras/
 │    ├── listas/
 │    │    ├── NodoSimple.java
 │    │    ├── NodoDoble.java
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
 │    ├── CyberHospitalException.java
 │    ├── PacienteCriticoException.java
 │    ├── QuirofanoOcupadoException.java
 │    └── ProtocoloIncompletoException.java
 └── ui/
      ├── InterfazConsola.java
      ├── RenderizadorMatriz.java
      └── HUDEmergencias.java
```

---

## 3. Jerarquía de Clases

### 3.1 Árbol de herencia

```
EntidadHospitalaria  (abstracta)
 ├── Persona
 │    ├── Paciente               implements Monitoreable
 │    └── PersonalMedico         (abstracta)
 │         ├── Cirujano
 │         └── Enfermero          implements Enrutable
 └── Sala
      ├── Quirofano
      ├── SalaTriaje
      ├── Farmacia
      └── EstacionAmbulancias
```

### 3.2 Firmas completas

```java
// ── EntidadHospitalaria ──────────────────────────────────────────
public abstract class EntidadHospitalaria {
    protected String id;              // UUID
    protected String nombre;
    protected int[] ubicacionMatriz;  // [fila, columna]

    public EntidadHospitalaria(String nombre, int fila, int col) { ... }
    public String getId() { ... }
    public int[] getUbicacionMatriz() { ... }
    public void setUbicacionMatriz(int fila, int col) { ... }
}

// ── Persona ──────────────────────────────────────────────────────
public abstract class Persona extends EntidadHospitalaria {
    protected int edad;
    public Persona(String nombre, int edad, int fila, int col) { ... }
}

// ── Paciente ─────────────────────────────────────────────────────
public class Paciente extends Persona implements Monitoreable {
    private int nivelGravedad;           // 1–10
    private int tiempoVidaRestante;      // turnos
    private String[] sintomas;
    private SignoVital[] historialSignos; // tamaño 8, buffer circular
    private int cabeza;                  // índice de escritura
    private HistorialClinico historialClinico;
    private Diagnostico diagnostico;

    @Override public SignoVital[] obtenerHistorialSignos() { ... }
    @Override public void registrarSignoVital(SignoVital sv) { ... }
    @Override public boolean detectarParoCardiaco() { ... }
}

// ── PersonalMedico ───────────────────────────────────────────────
public abstract class PersonalMedico extends Persona {
    protected int velocidadAccion;
    protected int energiaActual;        // 0–100
    public abstract void ejecutarAccionTurno(CeldaHospital[][] plano);
    public void restaurarEnergia() { energiaActual = 100; }
}

// ── Cirujano ─────────────────────────────────────────────────────
public class Cirujano extends PersonalMedico {
    private ListaProtocolo protocoloActivo;
    private PilaBandejaQuirurgica bandeja;
    // velocidadAccion = 3
    @Override public void ejecutarAccionTurno(CeldaHospital[][] plano) {
        // avanza pasoActual en protocoloActivo
        // extrae instrumento de bandeja
    }
}

// ── Enfermero ────────────────────────────────────────────────────
public class Enfermero extends PersonalMedico implements Enrutable {
    private Paciente pacienteAsignado;
    // velocidadAccion = 2 (celdas/turno)
    @Override public void ejecutarAccionTurno(CeldaHospital[][] plano) { ... }
    @Override public int[] getPosicionActual() { ... }
    @Override public void moverHacia(int[] destino, CeldaHospital[][] plano) { ... }
    @Override public List<int[]> calcularRuta(int[] o, int[] d, CeldaHospital[][] plano) { ... }
}
```

---

## 4. Diseño de Estructuras de Datos

### 4.1 Vector circular — `SignoVital[8]`

```
Escritura circular:
  cabeza = (cabeza + 1) % 8

Detección de paro (últimas 3 lecturas):
  idx2 = (cabeza - 1 + 8) % 8
  idx1 = (cabeza - 2 + 8) % 8
  idx0 = (cabeza - 3 + 8) % 8
  si historialSignos[idx2].ritmoCardiaco
     < historialSignos[idx1].ritmoCardiaco
     < historialSignos[idx0].ritmoCardiaco
  → return true
  MotorJuego lanza PacienteCriticoException cuando recibe true
```

**Clase `SignoVital`:**
```java
public class SignoVital {
    private int ritmoCardiaco;   // bpm
    private int presion;         // mmHg sistólica
    private int oxigenacion;     // % SpO2
    private int turnoRegistro;
}
```

---

### 4.2 Matriz — `CeldaHospital[15][20]`

```java
public enum TipoCelda { PARED, PASILLO, PUERTA, SALA }

public class CeldaHospital {
    private TipoCelda tipo;
    private Sala sala;           // null si no es SALA
    private boolean ocupada;     // hay personal/paciente en esta celda
}
```

**Layout inicial del piso (referencia, `#` = pared, `.` = pasillo):**
```
####################
#....Q1....T1......#
#..................#
#....F1....E1......#
####################
```
`Q1` = Quirofano, `T1` = SalaTriaje, `F1` = Farmacia, `E1` = EstacionAmbulancias.

---

### 4.3 Listas Enlazadas

#### Nodos base

```java
public class NodoSimple<T> {
    public T dato;
    public NodoSimple<T> siguiente;
}

public class NodoDoble<T> {
    public T dato;
    public NodoDoble<T> anterior;
    public NodoDoble<T> siguiente;
}
```

#### `ListaSimple<T>`
```java
public class ListaSimple<T> {
    private NodoSimple<T> cabeza;
    private int tamanio;

    public void agregarAlFinal(T dato) { ... }
    public void agregarAlInicio(T dato) { ... }
    public T eliminarInicio() { ... }
    public T obtener(int indice) { ... }
    public int getTamanio() { ... }
    public boolean estaVacia() { ... }
}
```

#### `ListaDoble<T>`
```java
public class ListaDoble<T> {
    private NodoDoble<T> cabeza;
    private NodoDoble<T> cola;
    private NodoDoble<T> cursor;
    private int tamanio;

    public void agregarAlFinal(T dato) { ... }
    public boolean navegarAtras() { ... }   // retorna false si ya está en cabeza
    public boolean navegarAdelante() { ... } // retorna false si ya está en cola
    public T getDatoCursor() { ... }
}
```

#### `ListaCircularSimple<T>`
```java
public class ListaCircularSimple<T> {
    private NodoSimple<T> actual;
    private NodoSimple<T> inicio; // para detectar vuelta completa
    private int tamanio;

    public void agregar(T dato) { ... }
    public void eliminar(T dato) { ... }
    public T avanzar() { actual = actual.siguiente; return actual.dato; }
    public boolean completoVuelta() { /* true solo justo después de avanzar() y caer en inicio */ }
}
```

#### `ListaCircularDoble<T>`
```java
public class ListaCircularDoble<T> {
    private NodoDoble<T> foco;
    private int tamanio;

    public void agregarDespuesDeFoco(T dato) { ... }
    public T eliminarFoco() { ... }         // retorna el dato eliminado
    public T ciclarDerecha() { foco = foco.siguiente; return foco.dato; }
    public T ciclarIzquierda() { foco = foco.anterior; return foco.dato; }
    public T getFocoDato() { ... }
    public boolean estaVacia() { return foco == null; }
}
```

---

### 4.4 Pila — `Pila<T>` (LIFO)

```java
public class Pila<T> {
    private NodoSimple<T> tope;
    private int tamanio;

    public void push(T dato) { ... }
    public T pop() { ... }              // lanza EmptyStackException si vacía
    public T peek() { ... }             // lanza EmptyStackException si vacía
    public boolean estaVacia() { ... }
    public int getTamanio() { ... }
}
```

**Instancias en el juego:**
- `PilaBandejaQuirurgica`: `Pila<String>` en cada `Quirofano`.
- `PilaDecisiones`: `Pila<NodoDiagnostico>` en `ArbolDiagnostico`.

---

### 4.5 Cola — `Cola<T>` (FIFO)

```java
public class Cola<T> {
    private NodoSimple<T> frente;
    private NodoSimple<T> fondo;
    private int tamanio;

    public void enqueue(T dato) { ... }
    public T dequeue() { ... }          // lanza NoSuchElementException si vacía
    public T peek() { ... }
    public boolean estaVacia() { ... }
    public int getTamanio() { ... }
}
```

**Nodo especializado para triaje:**
```java
public class NodoTriaje {
    public Paciente paciente;
    public int tiempoEsperaRestante;    // turnos; 0 → escalada de gravedad
}
```
`ColaTriaje` es `Cola<NodoTriaje>`.

---

### 4.6 Árbol Binario — `ArbolDiagnostico`

```java
public class NodoDiagnostico {
    public String pregunta;                 // null en hojas
    public NodoDiagnostico hijoIzq;         // respuesta Sí
    public NodoDiagnostico hijoDer;         // respuesta No
    public String diagnostico;             // solo en hojas
    public Tratamiento tratamientoRequerido; // solo en hojas

    public boolean esHoja() {
        return hijoIzq == null && hijoDer == null;
    }
}

public class ArbolDiagnostico {
    private NodoDiagnostico raiz;
    private NodoDiagnostico nodoActual;
    private Pila<NodoDiagnostico> pilaDecisiones;

    public String getPreguntaActual() { ... }
    public void responderSi() { pilaDecisiones.push(nodoActual); nodoActual = nodoActual.hijoIzq; }
    public void responderNo() { pilaDecisiones.push(nodoActual); nodoActual = nodoActual.hijoDer; }
    // Pila<NodoDiagnostico>. No hay AccionDiagnostico.
    // deshacerPaso() no hace nada si la pila está vacía.
    public boolean diagnosticoCompleto() { return nodoActual.esHoja(); }
    public Diagnostico obtenerDiagnostico() { ... }   // solo si esHoja()
    public void deshacerPaso() { nodoActual = pilaDecisiones.pop(); }
    public void reiniciar() { nodoActual = raiz; /* vaciar pila */ }
}
```

**Árbol predeterminado:**
```
                [¿Temperatura > 39°C?]
               /                       \
            Sí                           No
  [¿Frec. cardíaca > 120?]       [¿Dolor torácico?]
       /           \                 /           \
     Sí            No              Sí             No
  [Sepsis]    [Infección]   [Infarto Agudo]  [Contusión]
```

---

### 4.7 Grafo — `GrafoCiudad`

```java
public class VerticeDistrito {
    private String id;
    private String nombre;
    private boolean esCentroMedico;
}

public class AristaRuta {
    private VerticeDistrito origen;
    private VerticeDistrito destino;
    private int pesoMinutos;
}

public class GrafoCiudad {
    private Map<VerticeDistrito, List<AristaRuta>> adyacencia;

    public void agregarVertice(VerticeDistrito v) { ... }
    public void agregarArista(VerticeDistrito o, VerticeDistrito d, int peso) { ... }

    // Dijkstra — ruta mínima por peso
    public List<VerticeDistrito> rutaMasRapida(VerticeDistrito origen,
                                               VerticeDistrito destino) { ... }

    // BFS — hospital más cercano en saltos
    public VerticeDistrito hospitalMasCercano(VerticeDistrito origen) { ... }
}
```

**Grafo predeterminado.** Cada arista existe en los dos sentidos con el mismo peso. Centros médicos: Hospital Central y Clínica Aliada.

```
Hospital Central ──(5)── Distrito Norte ──(3)── Zona Industrial
Hospital Central ──(20)─ Zona Industrial
Hospital Central ──(8)── Distrito Sur ──(4)── Zona Residencial ──(4)── Clínica Aliada
```

El vértice `Accidente` se crea por emergencia y se enlaza en ambos sentidos con peso 2 a un distrito que no es centro. Desde Zona Industrial, BFS hacia un hospital usa la arista directa (1 salto, 20 min) y Dijkstra usa Norte (8 min).

`hospitalMasCercano` retorna un `VerticeDistrito`, nunca una lista. Ignora el vértice de origen.

---

## 5. Excepciones

```java
public class CyberHospitalException extends RuntimeException {
    public CyberHospitalException(String mensaje) { super(mensaje); }
}

public class PacienteCriticoException extends CyberHospitalException {
    public PacienteCriticoException(Paciente p) {
        super("CRÍTICO: Paciente " + p.getNombre() + " — paro cardíaco inminente.");
    }
}

public class QuirofanoOcupadoException extends CyberHospitalException {
    public QuirofanoOcupadoException(Quirofano q) {
        super("OCUPADO: Quirófano " + q.getId() + " está en uso.");
    }
}

public class ProtocoloIncompletoException extends CyberHospitalException {
    public ProtocoloIncompletoException(String paso) {
        super("PROTOCOLO: Debe completarse el paso '" + paso + "' antes de avanzar.");
    }
}
```

**Colores ANSI para el HUD:**
| Excepción | Color |
|---|---|
| `PacienteCriticoException` | Rojo `\u001B[31m` |
| `QuirofanoOcupadoException` | Amarillo `\u001B[33m` |
| `ProtocoloIncompletoException` | Naranja/magenta `\u001B[35m` |

---

## 6. Interfaces

```java
public interface Monitoreable {
    SignoVital[] obtenerHistorialSignos();
    void registrarSignoVital(SignoVital sv);
    boolean detectarParoCardiaco();
}

public interface Enrutable {
    int[] getPosicionActual();
    void moverHacia(int[] destino, CeldaHospital[][] plano);
    List<int[]> calcularRuta(int[] origen, int[] destino, CeldaHospital[][] plano);
}
```

---

## 7. Bucle de Juego

```java
// MotorJuego.iniciar()
while (!juegoTerminado) {
    // 1. Despacho
    generadorEmergencias.intentarGenerarAccidente(turnoActual);
    // → jugador elige destino → grafoCiudad.rutaMasRapida(...)

    // 2. Recepción
    // → ambulancia llega → colaTriaje.enqueue(new NodoTriaje(paciente, tiempoBase))
    // → paciente.registrarSignoVital(leerSensores())

    // 3. Diagnóstico
    // → jugador responde Sí/No en arbolDiagnostico
    // → arbolDiagnostico.obtenerDiagnostico() → asignar a paciente

    // 4. Traslado
    // → enfermero.ejecutarAccionTurno(planoPiso)
    // → validar celda destino != PARED

    // 5. Cirugía
    // → cirujano.ejecutarAccionTurno(planoPiso)
    // → ListaProtocolo avanza; PilaBandejaQuirurgica.pop()

    // 6. Control global
    // → decrementar tiempoEspera del frente de colaTriaje
    // → gestorTurnos.avanzarTurno()
    // → HUDEmergencias renderiza carruselEmergencias

    // 7. Evaluación
    tasaSupervivencia = calcularTasa();
    if (tasaSupervivencia < UMBRAL_MINIMO) juegoTerminado = true;
}
```

---

## 8. Interfaz de Consola

### Renderizado de la Matriz
```
Símbolos por TipoCelda:
  PARED    →  #
  PASILLO  →  .
  PUERTA   →  +
  SALA     →  nombre de sala abreviado (Q, T, F, E)
  Cirujano →  C
  Enfermero→  N
  Paciente →  P
```

### HUD de Emergencias
```
╔══════════════════════════════╗
║  [◄ Q]  EMERGENCIA 2/4  [E ►]║
║  Paciente: Juan Pérez         ║
║  Gravedad: ████████░░  8/10  ║
║  Espera:   3 turnos           ║
╚══════════════════════════════╝
```

### Colores ANSI en consola
| Elemento | Color |
|---|---|
| Título y bordes | Cian `\u001B[36m` |
| Gravedad alta (≥7) | Rojo |
| Gravedad media (4–6) | Amarillo |
| Gravedad baja (≤3) | Verde |
| Excepciones | Ver sección 5 |

---

## 9. Dependencias entre Componentes

| Componente | Depende de |
|---|---|
| `Paciente` | `SignoVital`, `HistorialClinico`, `Monitoreable` |
| `Cirujano` | `ListaProtocolo`, `PilaBandejaQuirurgica` |
| `Enfermero` | `CeldaHospital[][]`, `Enrutable` |
| `Quirofano` | `PilaBandejaQuirurgica`, `ListaProtocolo` |
| `SalaTriaje` | `Cola<NodoTriaje>` |
| `MotorJuego` | Todo lo anterior + `GrafoCiudad`, `RotacionTurnos`, `CarruselEmergencias` |
| `ArbolDiagnostico` | `NodoDiagnostico`, `Pila<NodoDiagnostico>`, `Tratamiento` |
| `GrafoCiudad` | `VerticeDistrito`, `AristaRuta`, `java.util.PriorityQueue` (interno) |
| `InterfazConsola` | `MotorJuego`, `RenderizadorMatriz`, `HUDEmergencias` |
