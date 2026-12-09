package table;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class VentanaRetosBlackjack extends JDialog {

	private static final long serialVersionUID = 1L;
	private DefaultTableModel modeloTabla;
	private String[] descripciones = {
		"Gana tu primera mano en la mesa de Blackjack",
		"Gana 2 partidas sumando exactamente 21 puntos",
		"Gana 2 partidas apostando 100 € o mas",
		"Consigue ganar 3 partidas consecutivas sin perder"
	};

	public VentanaRetosBlackjack() {
		setTitle("Retos y Logros de Blackjack");
		setModal(true);
		setSize(740, 340);
		setLocationRelativeTo(null);
		setLayout(new BorderLayout(10, 10));
		getContentPane().setBackground(new Color(20, 60, 35));

		JPanel panelSuperior = new JPanel(new BorderLayout());
		panelSuperior.setBackground(new Color(15, 45, 25));
		JLabel lblTitulo = new JLabel("DESAFIOS DEL CASINO", SwingConstants.CENTER);
		lblTitulo.setForeground(new Color(230, 190, 60));
		lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 17));
		lblTitulo.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
		panelSuperior.add(lblTitulo, BorderLayout.CENTER);
		add(panelSuperior, BorderLayout.NORTH);

		String[] columnas = {"Estado", "Reto", "Progreso", "Rango"};
		modeloTabla = new DefaultTableModel(columnas, 0) {
			private static final long serialVersionUID = 1L;

			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		JTable tabla = new JTable(modeloTabla);
		tabla.setRowHeight(34);
		tabla.getTableHeader().setReorderingAllowed(false);
		tabla.getColumnModel().getColumn(0).setPreferredWidth(120);
		tabla.getColumnModel().getColumn(1).setPreferredWidth(210);
		tabla.getColumnModel().getColumn(2).setPreferredWidth(210);
		tabla.getColumnModel().getColumn(3).setPreferredWidth(170);

		DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				if (column == 2 && value instanceof Integer) {
					int porcentaje = ((Integer) value).intValue();
					JProgressBar barra = new JProgressBar(0, 100);
					barra.setStringPainted(true);
					barra.setValue(porcentaje);
					barra.setString(porcentaje + "%");
					if (porcentaje == 100) {
						barra.setForeground(new Color(0, 150, 60));
					} else {
						barra.setForeground(new Color(212, 160, 30));
					}
					return barra;
				}

				JLabel celda = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				celda.setOpaque(true);
				celda.setFont(new Font("SansSerif", Font.PLAIN, 13));

				String estadoFila = table.getValueAt(row, 0).toString();
				boolean completado = estadoFila.equals("COMPLETADO");

				if (!isSelected) {
					if (completado) {
						celda.setBackground(new Color(225, 248, 228));
					} else {
						celda.setBackground(Color.WHITE);
					}
					celda.setForeground(Color.BLACK);
				}

				if (row >= 0 && row < descripciones.length) {
					celda.setToolTipText(descripciones[row]);
				}

				if (column == 0) {
					celda.setHorizontalAlignment(SwingConstants.CENTER);
					celda.setFont(new Font("SansSerif", Font.BOLD, 12));
					if (!isSelected) {
						if (completado) {
							celda.setForeground(new Color(0, 140, 0));
						} else {
							celda.setForeground(new Color(180, 110, 0));
						}
					}
				} else if (column == 1) {
					celda.setHorizontalAlignment(SwingConstants.LEFT);
					celda.setFont(new Font("SansSerif", Font.BOLD, 13));
					celda.setText("  " + value.toString());
				} else if (column == 3) {
					celda.setHorizontalAlignment(SwingConstants.CENTER);
					celda.setFont(new Font("SansSerif", Font.BOLD, 12));
				}

				return celda;
			}
		};

		for (int i = 0; i < tabla.getColumnCount(); i++) {
			tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);
		}

		JScrollPane scroll = new JScrollPane(tabla);
		add(scroll, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelBotones.setOpaque(false);
		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.addActionListener(e -> dispose());
		panelBotones.add(btnCerrar);
		add(panelBotones, BorderLayout.SOUTH);

		cargarRetos();
	}

	private void cargarRetos() {
		modeloTabla.setRowCount(0);
		List<PartidaBlackjack> partidas = HistorialBlackjack.getListaPartidas();

		int victorias = 0;
		int victorias21 = 0;
		int victoriasApuestaAlta = 0;

		for (PartidaBlackjack p : partidas) {
			if (p.getResultado().equals("VICTORIA")) {
				victorias++;
				if (p.getPuntosJugador() == 21) {
					victorias21++;
				}
				if (p.getApuesta() >= 100) {
					victoriasApuestaAlta++;
				}
			}
		}

		int mejorRacha = calcularMejorRacha(partidas, 0, 0, 0);

		agregarFilaReto("Primera Victoria", victorias, 1, "Hierro");
		agregarFilaReto("Blackjack Exacto (21)", victorias21, 2, "Bronce");
		agregarFilaReto("Apostador", victoriasApuestaAlta, 2, "Plata");
		agregarFilaReto("Imparable", mejorRacha, 3, "Oro");
	}

	private void agregarFilaReto(String titulo, int actual, int objetivo, String rango) {
		int progreso = actual;
		if (progreso > objetivo) {
			progreso = objetivo;
		}
		int porcentaje = (progreso * 100) / objetivo;
		String estado = "EN CURSO";
		if (progreso >= objetivo) {
			estado = "COMPLETADO";
		}
		Object[] fila = {estado, titulo, Integer.valueOf(porcentaje), rango};
		modeloTabla.addRow(fila);
	}

	private int calcularMejorRacha(List<PartidaBlackjack> partidas, int indice, int rachaActual, int maxRacha) {
		if (indice >= partidas.size()) {
			return maxRacha;
		}
		PartidaBlackjack p = partidas.get(indice);
		if (p.getResultado().equals("VICTORIA")) {
			rachaActual = rachaActual + 1;
			if (rachaActual > maxRacha) {
				maxRacha = rachaActual;
			}
		} else {
			rachaActual = 0;
		}
		return calcularMejorRacha(partidas, indice + 1, rachaActual, maxRacha);
	}
}