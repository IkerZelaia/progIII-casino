package games_blackjack;

import java.awt.BorderLayout;

import javax.swing.table.TableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class VentanaRetosBlackjack extends JDialog {

	private static final long serialVersionUID = 1L;
	private DefaultTableModel modeloTabla;
	
	private JLabel lblRango;
	private JLabel lblPuntos;
	private JLabel lblSiguienteRango;
	private JLabel lblImagenRango;
	private int[] porcentajesFinales = new int[4];
	private volatile boolean animando = false;
	private int puntosTotales;
	
	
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

		
	
		JPanel panelSuperior = new JPanel(new BorderLayout(15, 0));
		panelSuperior.setBackground(new Color(15, 45, 25));
		// juntar dos bordes en uno 
		panelSuperior.setBorder(BorderFactory.createCompoundBorder(
				BorderFactory.createLineBorder(new Color(230, 190, 60), 2),
				BorderFactory.createEmptyBorder(8, 15, 8, 15)
		));

		lblImagenRango = new JLabel();
		lblImagenRango.setPreferredSize(new Dimension(54, 54));
		lblImagenRango.setHorizontalAlignment(SwingConstants.CENTER);
		panelSuperior.add(lblImagenRango, BorderLayout.WEST);

		JPanel panelDatos = new JPanel(new GridLayout(1, 3, 10, 0));
		panelDatos.setOpaque(false);
		lblRango = crearCabecera("Rango: Hierro");
		lblPuntos = crearCabecera("Puntos: 0 pts");
		lblSiguienteRango = crearCabecera("Siguiente: 100 pts");
		panelDatos.add(lblRango);
		panelDatos.add(lblPuntos);
		panelDatos.add(lblSiguienteRango);

		panelSuperior.add(panelDatos, BorderLayout.CENTER);
		add(panelSuperior, BorderLayout.NORTH);
		
		
		
		
		String[] columnas = {"Estado", "Reto", "Progreso", "Puntos"};	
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

		DefaultTableCellRenderer rendererGeneral = new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				JLabel celda = (JLabel) super.getTableCellRendererComponent(
						table, value, isSelected, hasFocus, row, column);

				String estado = (String) table.getValueAt(row, 0);

				if (!isSelected) {
					if (estado.equals("COMPLETADO")) {
						celda.setBackground(new Color(220, 245, 220));
					} else if (row % 2 == 0) {
						celda.setBackground(Color.WHITE);
					} else {
						celda.setBackground(new Color(245, 245, 245));
					}
				}

				celda.setHorizontalAlignment(SwingConstants.CENTER);

				if (column == 0) {
					celda.setFont(new Font("SansSerif", Font.BOLD, 12));
					if (!isSelected) {
						if (estado.equals("COMPLETADO")) {
							celda.setForeground(new Color(0, 140, 0));
						} else {
							celda.setForeground(new Color(200, 120, 0));
						}
					}
				} else if (column == 3) {
					celda.setFont(new Font("SansSerif", Font.BOLD, 13));
					if (!isSelected) {
						if (estado.equals("COMPLETADO")) {
							celda.setForeground(new Color(0, 140, 0));
						} else {
							celda.setForeground(Color.GRAY);
						}
					}
				}

				return celda;
			}
		};

		for (int i = 0; i < tabla.getColumnCount(); i++) {
			tabla.getColumnModel().getColumn(i).setCellRenderer(rendererGeneral);
		}
		
		
		
		tabla.setRowHeight(50);
		tabla.getColumnModel().getColumn(1).setPreferredWidth(240);

		// estilo de la cabecera
		tabla.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				JLabel cabecera = (JLabel) super.getTableCellRendererComponent(
						table, value, isSelected, hasFocus, row, column);
				cabecera.setBackground(new Color(25, 70, 40));
				cabecera.setForeground(new Color(230, 190, 60));
				cabecera.setFont(new Font("SansSerif", Font.BOLD, 13));
				cabecera.setHorizontalAlignment(SwingConstants.CENTER);
				cabecera.setOpaque(true);
				return cabecera;
			}
		});
		
		
		// renderer columna 1
		tabla.getColumnModel().getColumn(1).setCellRenderer(new TableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				JPanel panel = new JPanel(new GridLayout(2, 1));
				panel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

				JLabel lblTitulo = new JLabel((String) value);
				lblTitulo.setFont(new Font("SansSerif", Font.BOLD, 13));

				JLabel lblDescripcion = new JLabel(descripciones[row]);
				lblDescripcion.setFont(new Font("SansSerif", Font.PLAIN, 11));

				String estado = (String) table.getValueAt(row, 0);

				if (isSelected) {
					panel.setBackground(table.getSelectionBackground());
					lblTitulo.setForeground(table.getSelectionForeground());
					lblDescripcion.setForeground(table.getSelectionForeground());
				} else {
					if (estado.equals("COMPLETADO")) {
						panel.setBackground(new Color(220, 245, 220));
					} else if (row % 2 == 0) {
						panel.setBackground(Color.WHITE);
					} else {
						panel.setBackground(new Color(245, 245, 245));
					}
					lblTitulo.setForeground(Color.BLACK);
					lblDescripcion.setForeground(Color.DARK_GRAY);
				}

				panel.add(lblTitulo);
				panel.add(lblDescripcion);
				return panel;
			}
		});
		
		// renderer columna 2: barra de carga
		tabla.getColumnModel().getColumn(2).setCellRenderer(new TableCellRenderer() {
			@Override
			public Component getTableCellRendererComponent(JTable table, Object value,
					boolean isSelected, boolean hasFocus, int row, int column) {
				int porcentaje = (Integer) value;

				JProgressBar barra = new JProgressBar(0, 100);
				barra.setValue(porcentaje);
				barra.setStringPainted(true);
				barra.setString(porcentaje + "%");
				barra.setFont(new Font("SansSerif", Font.BOLD, 12));

				if (porcentaje == 100) {
					barra.setForeground(new Color(40, 160, 70));
				} else {
					barra.setForeground(new Color(220, 175, 45));
				}

				return barra;
				
			}
		});

		JScrollPane scroll = new JScrollPane(tabla);
		add(scroll, BorderLayout.CENTER);

		JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		panelBotones.setOpaque(false);
		JButton btnCerrar = new JButton("Cerrar");
		btnCerrar.addActionListener(e -> dispose());
		panelBotones.add(btnCerrar);
		add(panelBotones, BorderLayout.SOUTH);

		cargarRetos();

		
		// detener hilo si cierra ventana
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				animando = false;
			}
		});
		
	}

	private void cargarRetos() {
		modeloTabla.setRowCount(0);
		puntosTotales = 0;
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

		agregarFilaReto("Primera Victoria", victorias, 1, 100);
		agregarFilaReto("Blackjack EXACTO", victorias21, 2, 200);
		agregarFilaReto("Apostador", victoriasApuestaAlta, 2, 250);
		agregarFilaReto("Racha", mejorRacha, 3, 350);

		actualizarRango();
		actualizarRango();
		animarProgreso();
	}

	private void agregarFilaReto(String titulo, int actual, int objetivo, int puntosReto) {
		int progreso = actual;
		if (progreso > objetivo) {
			progreso = objetivo;
		}
		int porcentaje = (progreso * 100) / objetivo;
		String estado = "EN CURSO";
		if (progreso >= objetivo) {
			estado = "COMPLETADO";
			puntosTotales = puntosTotales + puntosReto;
		}

		int filaActual = modeloTabla.getRowCount();
		porcentajesFinales[filaActual] = porcentaje;

		Object[] fila = {estado, titulo, 0, "+" + puntosReto + " pts"};
		modeloTabla.addRow(fila);
	}
	
	private void animarProgreso() {
		animando = true;

		Thread hiloAnimacion = new Thread(new Runnable() {
			@Override
			public void run() {
				int paso = 0;
				while (animando && paso <= 100) {
					final int porcentajeActual = paso;

					SwingUtilities.invokeLater(new Runnable() {
						@Override
						public void run() {
							for (int i = 0; i < modeloTabla.getRowCount(); i++) {
								int valorBarra = Math.min(porcentajeActual, porcentajesFinales[i]);
								modeloTabla.setValueAt(valorBarra, i, 2);
							}
							int puntosSubiendo = (puntosTotales * porcentajeActual) / 100;
							lblPuntos.setText("Puntos: " + puntosSubiendo + " pts");
						}
					});

					paso = paso + 2;
					try {
						Thread.sleep(15);
					} catch (InterruptedException e) {
						animando = false;
					}
				}
			}
		});

		hiloAnimacion.start();
	}
	
	
	
	private void actualizarRango() {
		String rango = "Hierro";
		String textoSiguiente = "Siguiente: 100 pts (Bronce)";
		String rutaImagen = "imagenes/hierro.png";

		if (puntosTotales >= 900) {
			rango = "Inmortal";
			textoSiguiente = "Rango máximo";
			rutaImagen = "imagenes/inmortal.png";
		} else if (puntosTotales >= 750) {
			rango = "Diamante";
			textoSiguiente = "Siguiente: 900 pts (Inmortal)";
			rutaImagen = "imagenes/diamante.png";
		} else if (puntosTotales >= 600) {
			rango = "Platino";
			textoSiguiente = "Siguiente: 750 pts (Diamante)";
			rutaImagen = "imagenes/platino.png";
		} else if (puntosTotales >= 450) {
			rango = "Oro";
			textoSiguiente = "Siguiente: 600 pts (Platino)";
			rutaImagen = "imagenes/oro.png";
		} else if (puntosTotales >= 250) {
			rango = "Plata";
			textoSiguiente = "Siguiente: 450 pts (Oro)";
			rutaImagen = "imagenes/plata.png";
		} else if (puntosTotales >= 100) {
			rango = "Bronce";
			textoSiguiente = "Siguiente: 250 pts (Plata)";
			rutaImagen = "imagenes/bronce.png";
		}

		lblRango.setText("Rango: " + rango);
		lblPuntos.setText("Puntos: " + puntosTotales + " pts");
		lblSiguienteRango.setText(textoSiguiente);
		lblImagenRango.setIcon(cargarIconoRango(rutaImagen));
	}

	private ImageIcon cargarIconoRango(String ruta) {
		ImageIcon iconoOriginal = new ImageIcon(ruta);
		Image imagenEscalada = iconoOriginal.getImage().getScaledInstance(50, 50, Image.SCALE_SMOOTH);
		return new ImageIcon(imagenEscalada);
	}
	
	
	private JLabel crearCabecera(String texto) {
		JLabel label = new JLabel(texto, SwingConstants.CENTER);
		label.setForeground(new Color(230, 190, 60));
		label.setFont(new Font("SansSerif", Font.BOLD, 14));
		label.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));
		return label;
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