package menu;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class MainMenu extends JPanel {

	private static final Color DORADO = new Color(212, 175, 55);
	private static final Color VERDE_OSCURO = new Color(15, 65, 32);
	private static final Color VERDE_HOVER = new Color(25, 105, 52);
	private static final int NUM_CASILLAS = 4;
	private static final Color COLOR_ESLOGAN = new Color(40, 40, 40);

	private final BotonJuego[] casillas = new BotonJuego[NUM_CASILLAS];
	private int siguienteLibre = 0;
	private JButton btnJugadores;

	public MainMenu() {
		super(new BorderLayout());
		setBackground(Color.WHITE);

		JPanel barraEsquina = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 15));
		barraEsquina.setOpaque(false);

		btnJugadores = new JButton("Jugadores");
		btnJugadores.setFont(new Font(Font.SERIF, Font.BOLD, 14));
		btnJugadores.setForeground(DORADO);
		btnJugadores.setBackground(VERDE_OSCURO);
		btnJugadores.setFocusPainted(false);
		btnJugadores.setOpaque(true);
		btnJugadores.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		btnJugadores.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(DORADO, 2),
				BorderFactory.createEmptyBorder(6, 14, 6, 14)
		));
		btnJugadores.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseEntered(MouseEvent e) { btnJugadores.setBackground(VERDE_HOVER); }
			@Override
			public void mouseExited(MouseEvent e) { btnJugadores.setBackground(VERDE_OSCURO); }
		});
		barraEsquina.add(btnJugadores);

		JPanel cabecera = new JPanel(new GridLayout(3, 1));
		cabecera.setOpaque(false);
		cabecera.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

		JLabel palos = new JLabel("\u2660  \u2665  \u2663  \u2666", SwingConstants.CENTER);
		palos.setFont(new Font(Font.SERIF, Font.PLAIN, 36));
		palos.setForeground(DORADO);

		JLabel titulo = new JLabel("CASINO DEUSTO", SwingConstants.CENTER);
		titulo.setFont(new Font(Font.SERIF, Font.BOLD, 68));
		titulo.setForeground(DORADO);

		JLabel eslogan = new JLabel("Donde la suerte saca matr\u00edcula de honor", SwingConstants.CENTER);
		eslogan.setFont(new Font(Font.SERIF, Font.ITALIC, 24));
		eslogan.setForeground(COLOR_ESLOGAN);

		cabecera.add(palos);
		cabecera.add(titulo);
		cabecera.add(eslogan);

		JPanel panelNorte = new JPanel(new BorderLayout());
		panelNorte.setOpaque(false);
		panelNorte.add(barraEsquina, BorderLayout.NORTH);
		panelNorte.add(cabecera, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new GridLayout(1, NUM_CASILLAS, 10, 0));
		panelBotones.setOpaque(false);
		panelBotones.setPreferredSize(new Dimension(880, 110));

		for (int i = 0; i < NUM_CASILLAS; i++) {
			casillas[i] = new BotonJuego("Pr\u00f3ximamente");
			casillas[i].setEnabled(false);
			panelBotones.add(casillas[i]);
		}

		JPanel centro = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 50));
		centro.setOpaque(false);
		centro.add(panelBotones);

		add(panelNorte, BorderLayout.NORTH);
		add(centro, BorderLayout.CENTER);
	}

	public void anadirJuego(String nombre, Runnable accion) {
		if (siguienteLibre >= NUM_CASILLAS) {
			throw new IllegalStateException("No quedan casillas libres en el menu");
		}

		BotonJuego casilla = casillas[siguienteLibre];
		casilla.setText(nombre);
		casilla.setEnabled(true);
		casilla.addActionListener(e -> accion.run());

		siguienteLibre++;
	}

	public void configurarBotonJugadores(String texto, Runnable accion) {
		btnJugadores.setText(texto);
		btnJugadores.addActionListener(e -> accion.run());
	}
}