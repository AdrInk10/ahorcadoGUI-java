# Juego del Ahorcado (Java Swing)

Implementación clásica del juego del Ahorcado con interfaz gráfica de escritorio desarrollada en **Java Swing**.

## Características

- **Interfaz gráfica interactiva:** Dibujo progresivo de la horca y actualización en tiempo real de las letras descubiertas.
- **Doble modo de juego:** Permite probar letra por letra o arriesgar la palabra completa de una vez.
- **Guardado y carga de partida:** Guarda automáticamente el progreso (palabra secreta, letras acertadas, letras falladas e intentos restantes) en `estado_juego.txt` y permite reanudarlo en cualquier momento mediante el botón **Cargar Partida**.
- **Efectos de sonido:** Retroalimentación sonora al acertar, fallar, ganar o perder mediante `javax.sound.sampled`.
- **Tema claro / oscuro:** Cambio dinámico de colores desde la interfaz.

## Requisitos

- **Java JDK 14** o superior (por el uso de expresiones `switch` modernas).
- Archivos de recursos en la raíz del proyecto:
  - `palabras.txt` (lista de palabras separadas por espacios o saltos de línea).
  - `acertar.wav`, `intento_perdido.wav`, `ganar.wav` y `perder.wav`.

## Ejecución

1. Clona el repositorio:
   ```bash
   git clone https://github.com/AdrInk10/ahorcadoGUI-java.git
   cd ahorcadoGUI-java
   ```
2. Compila y ejecuta desde la raíz del proyecto (donde están palabras.txt y los .wav):
   ```bash
   javac -d bin src/Ahorcado.java
   java -cp bin Ahorcado
   ```
