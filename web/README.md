# CyberHospital en el navegador

Consulta el [manual de usuario](../MANUAL_USUARIO.md) para ver instrucciones de
inicio, controles y explicación de las fases del juego.

Desde la raíz del proyecto, ejecuta:

```powershell
mvn exec:java
```

Sin argumentos inicia el modo web y abre `http://127.0.0.1:8080/`. El servidor
solo escucha en el equipo local; mantén el proceso abierto mientras juegas.
La página, sus estilos y su JavaScript están juntos en `index.html`.

Para iniciar la versión de consola:

```powershell
mvn exec:java "-Dexec.args=--consola"
```

El endpoint `GET /api/estado` publica el estado de la partida y
`POST /api/accion` recibe las decisiones del navegador. La consola permanece
disponible sin cambiar el motor de juego.

La interfaz muestra las siete fases del turno, el plano hospitalario con
sprites pixel-art, las rutas de ambulancias, las emergencias y los paneles de
diagnóstico y cirugía. Las alertas se muestran en pantalla; el sonido es
opcional y se activa desde el botón superior.

## Aplicación portable para Windows

Ejecuta `.\package-windows.ps1` desde PowerShell. El lanzador se genera en
`target/windows-app/CyberHospital/CyberHospital.exe`; conserva toda la carpeta
`CyberHospital`, incluidos `app` y `runtime`.

JavaFX sigue disponible como interfaz alternativa con `mvn javafx:run`.
