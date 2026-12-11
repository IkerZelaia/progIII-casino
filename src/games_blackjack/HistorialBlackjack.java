package games_blackjack;

import java.awt.*;

import java.util.List;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class HistorialBlackjack extends JDialog {

    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	private static ArrayList<PartidaBlackjack> listaPartidas = new ArrayList<>();

    private DefaultTableModel modeloTabla;
    private JLabel lblTotal;
    private JLabel lblVictorias;
    private JLabel lblBalance;
    private JLabel lblRacha;

    public HistorialBlackjack() {
    		setTitle("Historial de Blackjack");
        setModal(true);
        setSize(650, 420);
        setLocationRelativeTo(null); 
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(20, 60, 35));

        JPanel panelStats = new JPanel(new GridLayout(1, 3, 10, 10));
        panelStats.setBackground(new Color(15, 45, 25));

        lblTotal = crearLabel("Partidas: 0");
        lblVictorias = crearLabel("Victorias: 0");
        lblBalance = crearLabel("Balance: 0 €");
        lblRacha = crearLabel("Mejor Racha: 0");

        
        panelStats.add(lblTotal);
        panelStats.add(lblVictorias);
        panelStats.add(lblBalance);
        panelStats.add(lblRacha);
        
        add(panelStats, BorderLayout.NORTH);


        String[] columnas = {"Ronda", "Apuesta", "Tus Puntos", "Crupier", "Resultado", "Ganancia"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
        	
    			private static final long serialVersionUID = 1L;

    			@Override
    			public boolean isCellEditable(int row, int column) {
    				return false;
    			}
    		};
        

        JTable tabla = new JTable(modeloTabla);
        tabla.setRowHeight(25);
        tabla.getTableHeader().setReorderingAllowed(false);
        
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
			private static final long serialVersionUID = 1L;

			@Override
			public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
				JLabel celda = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
				celda.setOpaque(true);
				celda.setHorizontalAlignment(SwingConstants.CENTER);
				celda.setFont(new Font("SansSerif", Font.PLAIN, 13));

				if (!isSelected) {
					celda.setBackground(Color.WHITE);
					celda.setForeground(Color.BLACK);
				}

				if (row >= 0 && row < listaPartidas.size()) {
					PartidaBlackjack partida = listaPartidas.get(row);
					celda.setToolTipText("Ronda " + partida.getRonda() + " - Tus puntos: " + partida.getPuntosJugador() + " | Crupier: " + partida.getPuntosCrupier());
				}

				if (column == 4 && value != null) {
					String resultado = value.toString();
					celda.setFont(new Font("SansSerif", Font.BOLD, 13));
					if (!isSelected) {
						if (resultado.equals("VICTORIA")) {
							celda.setForeground(new Color(0, 140, 0));
						} else if (resultado.equals("DERROTA")) {
							celda.setForeground(new Color(200, 30, 30));
						} else {
							celda.setForeground(new Color(200, 120, 0));
						}
					}
				}

				if (column == 5 && value instanceof Integer) {
					int ganancia = ((Integer) value).intValue();
					celda.setFont(new Font("SansSerif", Font.BOLD, 13));
					if (ganancia > 0) {
						celda.setText("+" + ganancia + " €");
						if (!isSelected) {
							celda.setForeground(new Color(0, 140, 0));
						}
					} else if (ganancia < 0) {
						celda.setText(ganancia + " €");
						if (!isSelected) {
							celda.setForeground(new Color(200, 30, 30));
						}
					} else {
						celda.setText("0 €");
					}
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
        

        
        JButton btnBorrar = new JButton("Borrar historial");
        btnBorrar.addActionListener(e -> {
            listaPartidas.clear();
            cargarDatos();
        });

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());


        
        JButton btnRetos = new JButton("Ver Retos");
		btnRetos.addActionListener(e -> new VentanaRetosBlackjack().setVisible(true));
		panelBotones.add(btnRetos);
		
        panelBotones.add(btnBorrar);
        panelBotones.add(btnCerrar);
        add(panelBotones, BorderLayout.SOUTH);

        cargarDatos();
    }



    private void cargarDatos() {
        modeloTabla.setRowCount(0);
        int victorias = 0;
        int balanceTotal = 0;

        for (PartidaBlackjack p : listaPartidas) {
            if (p.getResultado().equals("VICTORIA")) {
                victorias++;
            }
            balanceTotal += p.getGanancia();

            Object[] fila = {
                p.getRonda(),
                p.getApuesta() + " €",
                p.getPuntosJugador(),
                p.getPuntosCrupier(),
                p.getResultado(),
                p.getGanancia() + " €"
            };
            modeloTabla.addRow(fila);
        }
        
        int mejorRacha = calcularMejorRacha(0, 0, 0);
        lblRacha.setText("Mejor Racha: " + mejorRacha);

        lblTotal.setText("Partidas: " + listaPartidas.size());
        lblVictorias.setText("Victorias: " + victorias);
        lblBalance.setText("Balance: " + balanceTotal + " €");
    }
    
    private int calcularMejorRacha(int indice, int rachaActual, int maxRacha) {
    	if (indice >= listaPartidas.size()) {
    		return maxRacha;
    	}
    	PartidaBlackjack p = listaPartidas.get(indice);
    	if (p.getResultado().equals("VICTORIA")) {
    		rachaActual = rachaActual + 1;
    		if (rachaActual > maxRacha) {
    			maxRacha = rachaActual;
    		}
    	} else {
    		rachaActual = 0;
    	}
    	return calcularMejorRacha(indice + 1, rachaActual, maxRacha);
    }

    
    
    
    private JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setForeground(new Color(230, 190, 60));
        label.setFont(new Font("SansSerif", Font.BOLD, 15));
        label.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        return label;
    }
    
    // guardar partida
    public static void guardarPartida(int apuesta, int puntosJugador, int puntosCrupier, String resultado, int ganancia) {
        int numeroRonda = listaPartidas.size() + 1;
        PartidaBlackjack nueva = new PartidaBlackjack(numeroRonda, apuesta, puntosJugador, puntosCrupier, resultado, ganancia);
        listaPartidas.add(nueva);
    }
    
    public static List<PartidaBlackjack> getListaPartidas() {
		return listaPartidas;
	}
}