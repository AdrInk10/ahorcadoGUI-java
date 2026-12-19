package texto;

import java.awt.Color;
import java.awt.Container;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Juego clásico del Ahorcado con interfaz gráfica en Java Swing,
 * efectos de sonido, modo claro/oscuro y guardado de estado en texto plano.
 */
public class Ahorcado extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final int MAX_INTENTOS = 6;

	private final String[][] muneco = new String[6][6];
	private int numIntentos;
	private String palabraSecreta;
	private String[] letrasAcertadas;
	private final List<String> letrasFalladas = new ArrayList<>();
	private final List<String> bancoPalabras = new ArrayList<>();

	private JTextArea graficos;
	private JTextArea info;
	private JTextField letraText;
	private boolean modoOscuro = true;

	public Ahorcado() throws IOException {
		super("Ahorcado");
		cargarPalabras("palabras.txt");
		inicializarInterfaz();
		iniciarPartida();
	}

	private void cargarPalabras(String rutaArchivo) throws IOException {
		try (BufferedReader in = new BufferedReader(new FileReader(rutaArchivo))) {
			String linea;
			while ((linea = in.readLine()) != null) {
				for (String palabra : linea.trim().split("\\s+")) {
					if (!palabra.isEmpty()) {
						bancoPalabras.add(palabra.toLowerCase());
					}
				}
			}
		}
		if (bancoPalabras.isEmpty()) {
			throw new IOException("El archivo de palabras está vacío.");
		}
	}

	private void inicializarInterfaz() {
		setSize(420, 420);
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		setLocationRelativeTo(null);

		Container cont = getContentPane();
		cont.setLayout(new GridBagLayout());

		graficos = new JTextArea();
		graficos.setEditable(false);
		graficos.setFont(new Font("Monospaced", Font.PLAIN, 16));
		GridBagConstraints gbcGraphics = new GridBagConstraints();
		gbcGraphics.gridx = 0;
		gbcGraphics.gridy = 0;
		gbcGraphics.weightx = 1;
		gbcGraphics.weighty = 1;
		gbcGraphics.gridwidth = 2;
		gbcGraphics.fill = GridBagConstraints.BOTH;
		cont.add(graficos, gbcGraphics);

		info = new JTextArea();
		info.setEditable(false);
		GridBagConstraints gbcInfo = new GridBagConstraints();
		gbcInfo.gridx = 0;
		gbcInfo.gridy = 1;
		gbcInfo.gridwidth = 2;
		gbcInfo.fill = GridBagConstraints.HORIZONTAL;
		cont.add(info, gbcInfo);

		letraText = new JTextField();
		GridBagConstraints gbcLetra = new GridBagConstraints();
		gbcLetra.gridx = 0;
		gbcLetra.gridy = 2;
		gbcLetra.gridwidth = 2;
		gbcLetra.fill = GridBagConstraints.HORIZONTAL;
		cont.add(letraText, gbcLetra);

		JButton reiniciar = new JButton("Reiniciar");
		JButton cargar = new JButton("Cargar Partida");
		JButton cambiarTema = new JButton("Cambiar Tema");
		JPanel botones = new JPanel();
		botones.add(reiniciar);
		botones.add(cargar);
		botones.add(cambiarTema);

		GridBagConstraints gbcB = new GridBagConstraints();
		gbcB.gridx = 0;
		gbcB.gridy = 3;
		gbcB.gridwidth = 2;
		gbcB.anchor = GridBagConstraints.EAST;
		cont.add(botones, gbcB);

		aplicarTema();

		reiniciar.addActionListener(e -> iniciarPartida());
		cargar.addActionListener(e -> cargarEstado());
		cambiarTema.addActionListener(e -> {
			modoOscuro = !modoOscuro;
			aplicarTema();
		});
		letraText.addActionListener(e -> procesarEntrada());
	}

	private void iniciarPartida() {
		numIntentos = MAX_INTENTOS;
		letrasFalladas.clear();
		reiniciarMuneco();

		palabraSecreta = bancoPalabras.get(new Random().nextInt(bancoPalabras.size()));
		letrasAcertadas = new String[palabraSecreta.length()];
		Arrays.fill(letrasAcertadas, "_");

		info.setText("Introduce una letra o intenta adivinar la palabra:\n");
		letraText.setText("");
		letraText.setEnabled(true);
		letraText.requestFocusInWindow();

		repintar();
	}

	private void procesarEntrada() {
		if (numIntentos <= 0) {
			return;
		}

		String entrada = letraText.getText().trim().toLowerCase();
		letraText.setText("");
		info.setText("");

		if (entrada.isEmpty()) {
			info.append("No puedes dejar el campo en blanco.\n");
			return;
		}

		// Intento con la palabra completa
		if (entrada.length() > 1) {
			if (entrada.equals(palabraSecreta)) {
				for (int i = 0; i < palabraSecreta.length(); i++) {
					letrasAcertadas[i] = String.valueOf(palabraSecreta.charAt(i));
				}
				repintar();
				finalizarPartida(true);
			} else {
				info.append("'" + entrada + "' no es la palabra secreta.\n");
				registrarFallo();
				actualizarResumenYComprobarFin();
			}
			return;
		}

		// Intento con una sola letra
		char letra = entrada.charAt(0);
		String letraStr = String.valueOf(letra);
		boolean acierto = false;
		boolean yaUsada = false;

		for (int i = 0; i < palabraSecreta.length(); i++) {
			if (palabraSecreta.charAt(i) == letra) {
				if (letrasAcertadas[i].equals("_")) {
					letrasAcertadas[i] = letraStr;
					acierto = true;
				} else {
					yaUsada = true;
				}
			}
		}

		if (acierto) {
			reproducirSonido("acertar.wav");
			info.append("La letra es correcta.\n");
		} else if (yaUsada || letrasFalladas.contains(letraStr)) {
			info.append("Esa letra ya la habías probado.\n");
		} else {
			info.append("La letra es incorrecta.\n");
			letrasFalladas.add(letraStr);
			registrarFallo();
		}

		repintar();
		actualizarResumenYComprobarFin();
	}

	private void registrarFallo() {
		numIntentos--;
		if (numIntentos > 0) {
			reproducirSonido("intento_perdido.wav");
		}
		actualizarMuneco();
		repintar();
	}

	private void actualizarResumenYComprobarFin() {
		info.append("Letras falladas: " + String.join(" ", letrasFalladas) + "\n");
		info.append("Intentos restantes: " + numIntentos + "\n");
		guardarEstado();
		boolean ganada = !Arrays.asList(letrasAcertadas).contains("_");
		if (ganada) {
			finalizarPartida(true);
		} else if (numIntentos <= 0) {
			finalizarPartida(false);
		}
	}

	private void finalizarPartida(boolean victoria) {
		letraText.setEnabled(false);
		if (victoria) {
			reproducirSonido("ganar.wav");
			info.append("\n¡HAS GANADO! La palabra era: " + palabraSecreta + "\n");
		} else {
			reproducirSonido("perder.wav");
			info.append("\nHAS PERDIDO. La palabra era: " + palabraSecreta + "\n");
		}
	}

	private void reiniciarMuneco() {
		String[][] plantilla = { { " ", "+", "-", "-", "+", " " }, { " ", "|", " ", " ", " ", " " },
				{ " ", "|", " ", " ", " ", " " }, { " ", "|", " ", " ", " ", " " }, { " ", "|", " ", " ", " ", " " },
				{ "_", "|", "_", " ", " ", " " } };
		for (int f = 0; f < muneco.length; f++) {
			System.arraycopy(plantilla[f], 0, muneco[f], 0, muneco[f].length);
		}
	}

	private void actualizarMuneco() {
		switch (numIntentos) {
		case 5 -> muneco[1][4] = "O";
		case 4 -> muneco[2][4] = "|";
		case 3 -> muneco[2][3] = "/";
		case 2 -> muneco[2][5] = "\\";
		case 1 -> muneco[3][3] = "/";
		case 0 -> muneco[3][5] = "\\";
		}
	}

	private void repintar() {
		StringBuilder sb = new StringBuilder();
		for (String[] fila : muneco) {
			for (String celda : fila) {
				sb.append(celda);
			}
			sb.append("\n");
		}
		sb.append("\n").append(String.join(" ", letrasAcertadas)).append("\n");
		graficos.setText(sb.toString());
	}

	private void aplicarTema() {
		Color fondo = modoOscuro ? Color.BLACK : Color.WHITE;
		Color texto = modoOscuro ? Color.WHITE : Color.BLACK;
		graficos.setBackground(fondo);
		graficos.setForeground(texto);
		info.setBackground(fondo);
		info.setForeground(texto);
	}

	private void guardarEstado() {
		try (BufferedWriter out = new BufferedWriter(new FileWriter("estado_juego.txt"))) {
			out.write("Palabra secreta: " + palabraSecreta);
			out.newLine();
			out.write("Letras adivinadas: " + String.join(" ", letrasAcertadas));
			out.newLine();
			out.write("Letras falladas: " + String.join(" ", letrasFalladas));
			out.newLine();
			out.write("Intentos restantes: " + numIntentos);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void cargarEstado() {
		File archivo = new File("estado_juego.txt");
		if (!archivo.exists()) {
			info.setText("No existe ninguna partida guardada.\n");
			return;
		}

		try (BufferedReader in = new BufferedReader(new FileReader(archivo))) {
			String lineaPalabra = in.readLine();
			String lineaAdivinadas = in.readLine();
			String lineaFalladas = in.readLine();
			String lineaIntentos = in.readLine();

			if (lineaPalabra == null || lineaAdivinadas == null || lineaFalladas == null || lineaIntentos == null) {
				info.setText("El archivo de guardado está incompleto o dañado.\n");
				return;
			}

			palabraSecreta = lineaPalabra.substring("Palabra secreta: ".length()).trim();
			letrasAcertadas = lineaAdivinadas.substring("Letras adivinadas: ".length()).trim().split(" ");

			letrasFalladas.clear();
			String falladasStr = lineaFalladas.substring("Letras falladas: ".length()).trim();
			if (!falladasStr.isEmpty()) {
				letrasFalladas.addAll(Arrays.asList(falladasStr.split(" ")));
			}

			numIntentos = Integer.parseInt(lineaIntentos.substring("Intentos restantes: ".length()).trim());

			reiniciarMuneco();
			int intentosActuales = numIntentos;
			for (int i = MAX_INTENTOS - 1; i >= intentosActuales; i--) {
				numIntentos = i;
				actualizarMuneco();
			}
			numIntentos = intentosActuales;

			repintar();
			info.setText("Partida cargada correctamente.\n");
			info.append("Letras falladas: " + String.join(" ", letrasFalladas) + "\n");
			info.append("Intentos restantes: " + numIntentos + "\n");

			boolean partidaTerminada = numIntentos <= 0 || !Arrays.asList(letrasAcertadas).contains("_");
			letraText.setEnabled(!partidaTerminada);
			if (!partidaTerminada) {
				letraText.requestFocusInWindow();
			}
		} catch (IOException | NumberFormatException e) {
			info.setText("Error al leer la partida guardada.\n");
		}
	}
	// Convierte el audio a PCM 16-bit para evitar errores de compatibilidad en Java Sound
	private void reproducirSonido(String nombreArchivo) {
		new Thread(() -> {
			File archivo = new File(nombreArchivo);
			if (!archivo.exists()) {
				System.err.println("Archivo de audio no encontrado: " + nombreArchivo);
				return;
			}
			try {
				AudioInputStream audio = AudioSystem.getAudioInputStream(archivo);
				AudioFormat base = audio.getFormat();
				AudioFormat formato16Bits = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, base.getSampleRate(), 16,
						base.getChannels(), base.getChannels() * 2, base.getSampleRate(), false);
				AudioInputStream audio16Bits = AudioSystem.getAudioInputStream(formato16Bits, audio);
				Clip clip = AudioSystem.getClip();
				clip.addLineListener(event -> {
					if (event.getType() == LineEvent.Type.STOP) {
						clip.close();
						try {
							audio16Bits.close();
							audio.close();
						} catch (IOException ignored) {
						}
					}
				});
				clip.open(audio16Bits);
				clip.start();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
				e.printStackTrace();
			}
		}).start();
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> {
			try {
				new Ahorcado().setVisible(true);
			} catch (IOException e) {
				System.err.println("Error al iniciar el juego: " + e.getMessage());
			}
		});
	}
}