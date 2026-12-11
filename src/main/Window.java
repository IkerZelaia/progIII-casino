package main;

import java.awt.Dimension;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;

import db.db_manager;
import db.db_player;
import games_blackjack.TableBlackjack;
import games_horse.TableHorseRace;
import games_poker.TablePoker;
import games_slots.SlotMachine;
import menu.MainMenu;
import player.Players_Panel;

public class Window extends JFrame {

	private db_player jugadorActual;

	public Window() {
		// 1. Inicializar BD y cargar jugador activo DENTRO del constructor
		db_manager.inicializarBD();
		List<db_player> jugadores = db_manager.obtenerJugadores();
		if (!jugadores.isEmpty()) {
			this.jugadorActual = jugadores.get(0);
		}

		this.setTitle("Casino");
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		this.setSize(new Dimension(960, 600));
		this.setLocationRelativeTo(null);

		mostrarMenu();

		this.setVisible(true);
	}

	public void mostrarMenu() {
		MainMenu menu = new MainMenu();

		cargar(menu, 50);

		menu.anadirJuego("Poker", this::mostrarPoker);
		menu.anadirJuego("Slots", this::mostrarSlots);
		menu.anadirJuego("Blackjack", this::mostrarBlackjack);
		menu.anadirJuego("Caballos", this::mostrarCaballos);

		String textoPerfil = (jugadorActual != null)
				? jugadorActual.getNombre() + "  |  " + jugadorActual.getSaldo() + " €"
				: "Jugadores";
		menu.configurarBotonJugadores(textoPerfil, this::mostrarJugadores);
	}

	public void mostrarPoker() {
		cargar(new TablePoker(8, this), 80);
	}

	public void mostrarSlots() {
		cargar(new SlotMachine(this), 30);
	}

	public void mostrarBlackjack() {
		cargar(new TableBlackjack(this), 10);
	}

	public void mostrarCaballos() {
		cargar(new TableHorseRace(this), 30);
	}

	public void mostrarJugadores() {
		cargar(new Players_Panel(this), 20);
	}

	public void cargar(JPanel destino, int tiempo) {
		cambiarPanel(new DownloadScreen(this, destino, tiempo));
	}

	public void cambiarPanel(JPanel panel) {
		this.setContentPane(panel);
		this.revalidate();
		this.repaint();
	}

	// 2. Getters y Setters para compartir el jugador en todo el casino
	public db_player getJugadorActual() {
		return jugadorActual;
	}

	public void setJugadorActual(db_player jugadorActual) {
		this.jugadorActual = jugadorActual;
	}
	public int getSaldoActual() {
		if (jugadorActual != null) {
			return jugadorActual.getSaldo();
		}
		return 1000; // por si no hay conexion con bd
	}

	public void actualizarSaldoActual(int nuevoSaldo) {
		if (nuevoSaldo < 0) {
			nuevoSaldo = 0;
		}
		if (jugadorActual != null) {
			jugadorActual.setSaldo(nuevoSaldo);
			db_manager.actualizarSaldo(jugadorActual.getId(), nuevoSaldo);
		}
	}
}
