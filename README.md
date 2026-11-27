# EstructurasTimer

Plugin para **Paper 26.3**. Cada cierto tiempo genera una estructura aleatoria en la posición de cada jugador,
con un menú de ventanas de inventario y un temporizador visible en pantalla.

## Uso

`/estructuras` (alias `/est`) abre el menú. Solo OP (permiso `estructuras.admin`).

Ventana principal: iniciar/pausar el cronómetro, activar/desactivar el spawneo, modo de dimensión,
teletransporte, ubicación del temporizador (esquina derecha, barra superior, barra de acción u oculto),
generar ahora, reiniciar, intervalo (15/30/60/120 s) y la ventana de **estructuras y probabilidades**
(clic izquierdo +1, clic derecho -1, Shift + clic activa o desactiva).

Comandos: `/estructuras iniciar | pausar | reanudar | spawneo on|off | ahora | reiniciar | intervalo <s> | estado | recargar`.

Los ajustes se guardan en `plugins/EstructurasTimer/config.yml`.

## Compilar

Necesitas JDK 25: `gradle build`. El `.jar` queda en `build/libs/`.
O sube el contenido de esta carpeta a GitHub; el flujo `.github/workflows/build.yml` lo compila.
