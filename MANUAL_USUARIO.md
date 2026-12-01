# Manual de usuario — CyberHospital

CyberHospital es un juego de gestión de emergencias hospitalarias. Tu objetivo
es atender a los pacientes y mantener la supervivencia del hospital por encima
del 60 %. La partida termina si han llegado al menos tres pacientes y la tasa
de supervivencia cae por debajo de ese límite.

## Iniciar el juego

### Modo web (recomendado)

Desde la carpeta del proyecto, abre PowerShell y ejecuta:

```powershell
mvn exec:java
```

El juego se abre en `http://127.0.0.1:8080/`. Si el navegador no se abre
automáticamente, escribe esa dirección manualmente. Mantén abierta la ventana
de PowerShell mientras juegas: al cerrarla, se detiene el servidor.

El servidor escucha solo en tu computador. Si el puerto 8080 ya está ocupado,
cierra la instancia anterior antes de iniciar otra.

### Aplicación portable para Windows

Abre `target/windows-app/CyberHospital/CyberHospital.exe`. Conserva la carpeta
completa `CyberHospital`; el ejecutable necesita los archivos de `app` y
`runtime` que están junto a él. El modo web utiliza el mismo puerto local 8080.

### Modo consola

Desde la carpeta del proyecto, ejecuta:

```powershell
mvn exec:java "-Dexec.args=--consola"
```

En consola, escribe la tecla indicada y pulsa Enter. No cierres la consola
mientras la partida esté activa.

## Cómo jugar en el navegador

1. Pulsa **Continuar** para iniciar el turno.
2. Sigue las decisiones que aparezcan en el panel central. El motor espera
   cada respuesta antes de avanzar.
3. Usa el plano del hospital, las emergencias y los paneles de diagnóstico y
   cirugía para revisar el estado.
4. En **Control global**, revisa el hospital y pulsa **Cerrar turno** para
   avanzar. Los turnos no avanzan hasta que confirmes el cierre.

El indicador superior muestra el turno y la jornada. El tracker presenta las
siete fases:

1. **Despacho:** se genera un accidente. Revisa la ruta calculada y confirma
   el despacho o elige esperar. Un accidente que no se despacha puede seguir
   pendiente.
2. **Recepción:** llegan las ambulancias cuyo trayecto terminó y se registran
   signos vitales. No requiere una decisión directa.
3. **Diagnóstico:** si hay pacientes en triaje, decide si atender al siguiente.
   Responde **Sí** o **No** a las preguntas según los síntomas mostrados.
   **Deshacer** revierte una respuesta anterior mientras el diagnóstico siga
   abierto.
4. **Traslado:** el personal traslada al paciente al quirófano o administra
   tratamientos disponibles en farmacia. Es una fase automática.
5. **Cirugía:** el cirujano ejecuta los pasos que permite su energía. Puedes
   continuar o intentar finalizar; si el protocolo aún no está completo, el
   intento falla y reduce su energía.
6. **Control global:** cambia la emergencia en foco y navega el historial
   clínico cuando corresponda. Cierra el turno para continuar.
7. **Evaluación:** se actualiza la supervivencia. Si la partida termina, se
   muestra el resultado final.

Las alertas clínicas pueden pausar el juego para que confirmes que viste la
emergencia. Pulsa **Continuar** para reanudar. El botón **Sonido** activa o
desactiva las alertas sonoras; está apagado inicialmente.

## Controles de consola

| Momento | Teclas |
| --- | --- |
| Iniciar turno o confirmar una pausa | **Enter** |
| Despachar una ambulancia | **Enter** o **S** para despachar; **N** para esperar |
| Decidir si atiendes al siguiente paciente en triaje | **Enter** o **S** para atender; **N** para omitir |
| Responder el diagnóstico | **S** = Sí, **N** = No, **U** = deshacer |
| Cirugía | **Enter** para continuar; **F** para intentar finalizar |
| Control global | **Q/E** para cambiar la emergencia; **A/D** para recorrer su historial; **Enter** para cerrar el turno |

## Qué muestra la interfaz web

- **Resumen del hospital:** supervivencia, pacientes en triaje, ambulancias y
  recursos.
- **Plano del hospital:** salas, pasillos y sprites pixel-art del personal y
  los pacientes. Las posiciones se expresan como fila y columna.
- **Red de emergencias:** distritos, conexiones, rutas propuestas y ambulancias
  en camino, con los turnos estimados restantes.
- **Emergencias activas:** gravedad, vida restante, frecuencia cardíaca y
  posición conocida.
- **Árbol de diagnóstico:** pregunta activa y posibles resultados.
- **Cirugía e instrumentos:** pasos del protocolo, energía del cirujano,
  bandeja y último instrumento utilizado.
- **Actividad reciente y alertas:** mensajes importantes de la partida.

## Consejos

- Atiende a los pacientes de triaje antes de que su espera se agote: la demora
  aumenta su gravedad y puede terminar en fallecimiento.
- Compara con atención las preguntas del árbol con los síntomas del paciente;
  puedes deshacer una respuesta si aún no se ha asignado el diagnóstico.
- Revisa los pasos del protocolo antes de intentar finalizar una cirugía.
- Ten en cuenta la vida restante y la gravedad: la vida disminuye al cerrar
  turnos, y los pacientes de gravedad máxima la pierden más rápido.
- Los tratamientos de farmacia dependen del stock disponible. Si falta un
  medicamento, el paciente puede quedar esperando.

Al cerrar y volver a iniciar el juego se crea una partida nueva; la partida
actual no se guarda automáticamente.
