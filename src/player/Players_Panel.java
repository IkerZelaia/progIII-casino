package player;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import db.db_manager;
import db.db_player;
import main.Window;

public class Players_Panel extends JPanel {

    private static final Color COLOR_TAPETE = new Color(25, 105, 52);
    private static final Color COLOR_BARRA = new Color(15, 65, 32);
    private static final Color COLOR_DORADO = new Color(212, 175, 55);
    private static final Color COLOR_BURDEOS = new Color(110, 15, 30);
    private static final Color COLOR_BURDEOS_HOVER = new Color(145, 25, 45);
    private static final Color COLOR_ACCION = new Color(0, 100, 0);
    private static final Color COLOR_ACCION_HOVER = new Color(0, 135, 0);

    private Window window;
    private JTable tabla;
    private DefaultTableModel modeloTabla;
    private JLabel lblUsuarioActivo;
    private JTextField txtIngreso;
    private JTextField txtNuevoNombre;
    private List<db_player> listaJugadores;

    public Players_Panel(Window window) {
        this.window = window;
        setLayout(new BorderLayout());
        setBackground(COLOR_TAPETE);
        
        // 1. BARRA SUPERIOR
        
        JPanel panelSuperior = new JPanel(new BorderLayout());
        panelSuperior.setBackground(COLOR_BARRA);
        panelSuperior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_DORADO),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));

        JButton btnVolver = new JButton("Volver al Menu");
        estilizarBoton(btnVolver, COLOR_BURDEOS, COLOR_BURDEOS_HOVER);
        btnVolver.addActionListener(e -> this.window.mostrarMenu());

        JLabel lblTitulo = new JLabel("GESTION DE JUGADORES", SwingConstants.CENTER);
        lblTitulo.setFont(new Font(Font.SERIF, Font.BOLD, 32));
        lblTitulo.setForeground(COLOR_DORADO);

        panelSuperior.add(btnVolver, BorderLayout.WEST);
        panelSuperior.add(lblTitulo, BorderLayout.CENTER);
        panelSuperior.add(Box.createHorizontalStrut(btnVolver.getPreferredSize().width), BorderLayout.EAST);

       
        // 2. PANEL CENTRAL: MARCADOR + JTAB
        
        JPanel panelCentro = new JPanel(new BorderLayout(0, 15));
        panelCentro.setBackground(COLOR_TAPETE);
        panelCentro.setBorder(BorderFactory.createEmptyBorder(20, 70, 20, 70));

        lblUsuarioActivo = new JLabel("", SwingConstants.CENTER);
        lblUsuarioActivo.setFont(new Font(Font.SERIF, Font.BOLD, 22));
        lblUsuarioActivo.setForeground(Color.WHITE);
        lblUsuarioActivo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_DORADO, 2),
                BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        lblUsuarioActivo.setOpaque(true);
        lblUsuarioActivo.setBackground(COLOR_BARRA);

        String[] columnas = {"ID", "Jugador", "Saldo Disponible", "Estado"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(38);
        tabla.setShowGrid(true);
        tabla.setGridColor(new Color(40, 130, 70));
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(COLOR_TAPETE);

        CasinoJugadoresRenderer renderer = new CasinoJugadoresRenderer();
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        JTableHeader header = tabla.getTableHeader();
        header.setBackground(COLOR_BARRA);
        header.setForeground(COLOR_DORADO);
        header.setFont(new Font(Font.SERIF, Font.BOLD, 17));
        header.setPreferredSize(new Dimension(header.getWidth(), 42));
        header.setReorderingAllowed(false);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createLineBorder(COLOR_DORADO, 3));
        scrollPane.getViewport().setBackground(COLOR_TAPETE);

        panelCentro.add(lblUsuarioActivo, BorderLayout.NORTH);
        panelCentro.add(scrollPane, BorderLayout.CENTER);

       
        // 3. PANEL INFERIOR: CAMBIAR, INGRESAR Y CREAR
        
        JPanel panelInferior = new JPanel(new GridLayout(2, 1, 0, 8));
        panelInferior.setBackground(COLOR_BARRA);
        panelInferior.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, COLOR_DORADO),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));

        // Fila 1: Seleccionar usuario e ingresar saldo
        JPanel filaAcciones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 2));
        filaAcciones.setOpaque(false);

        JButton btnCambiarUsuario = new JButton("Usar Jugador Seleccionado");
        estilizarBoton(btnCambiarUsuario, COLOR_ACCION, COLOR_ACCION_HOVER);
        btnCambiarUsuario.addActionListener(e -> cambiarUsuarioSeleccionado());

        JLabel lblCantidad = new JLabel("Cantidad (€):");
        lblCantidad.setFont(new Font(Font.SERIF, Font.BOLD, 17));
        lblCantidad.setForeground(COLOR_DORADO);

        txtIngreso = new JTextField(7);
        txtIngreso.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));
        txtIngreso.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnIngresar = new JButton("Ingresar Dinero");
        estilizarBoton(btnIngresar, COLOR_ACCION, COLOR_ACCION_HOVER);
        btnIngresar.addActionListener(e -> realizarIngreso());

        filaAcciones.add(btnCambiarUsuario);
        filaAcciones.add(Box.createHorizontalStrut(20));
        filaAcciones.add(lblCantidad);
        filaAcciones.add(txtIngreso);
        filaAcciones.add(btnIngresar);

        // Fila 2: Registrar nuevo jugador
        JPanel filaNuevo = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 2));
        filaNuevo.setOpaque(false);

        JLabel lblNuevo = new JLabel("Nuevo jugador:");
        lblNuevo.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        lblNuevo.setForeground(Color.WHITE);

        txtNuevoNombre = new JTextField(14);
        txtNuevoNombre.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));

        JButton btnCrear = new JButton("Crear (500€ regalo)");
        estilizarBoton(btnCrear, COLOR_BURDEOS, COLOR_BURDEOS_HOVER);
        btnCrear.addActionListener(e -> registrarNuevoJugador());

        filaNuevo.add(lblNuevo);
        filaNuevo.add(txtNuevoNombre);
        filaNuevo.add(btnCrear);

        panelInferior.add(filaAcciones);
        panelInferior.add(filaNuevo);

        add(panelSuperior, BorderLayout.NORTH);
        add(panelCentro, BorderLayout.CENTER);
        add(panelInferior, BorderLayout.SOUTH);

        refrescarTabla();
    }

    public void refrescarTabla() {
        modeloTabla.setRowCount(0);
        listaJugadores = db_manager.obtenerJugadores();
        db_player actual = window.getJugadorActual();

        if (actual != null) {
            lblUsuarioActivo.setText("JUGADOR ACTIVO:  " + actual.getNombre().toUpperCase()
                    + "   |   SALDO:  " + actual.getSaldo() + " €");
        }

        for (db_player j : listaJugadores) {
            boolean esActivo = (actual != null && j.getId() == actual.getId());
            modeloTabla.addRow(new Object[] {
                j.getId(),
                j.getNombre(),
                j.getSaldo(),
                esActivo ? "ACTIVO" : "Disponible"
            });
        }
    }

    private void cambiarUsuarioSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Selecciona primero un jugador de la tabla.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        db_player seleccionado = listaJugadores.get(fila);
        window.setJugadorActual(seleccionado);
        refrescarTabla();
    }

    private void realizarIngreso() {
        int fila = tabla.getSelectedRow();
        db_player objetivo;

        // Si hay una fila seleccionada ingresa a ese jugador; si no, al jugador activo
        if (fila != -1) {
            objetivo = listaJugadores.get(fila);
        } else {
            objetivo = window.getJugadorActual();
        }

        if (objetivo == null) return;

        try {
            int cantidad = Integer.parseInt(txtIngreso.getText().trim());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "Introduce una cantidad mayor que 0.",
                        "Cantidad inválida", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // 1. Actualizamos en SQLite
            db_manager.ingresarDinero(objetivo.getId(), cantidad);

            // 2. Si el jugador modificado es el activo, actualizamos también su objeto en memoria
            db_player activo = window.getJugadorActual();
            if (activo != null && activo.getId() == objetivo.getId()) {
                activo.setSaldo(activo.getSaldo() + cantidad);
            }

            txtIngreso.setText("");
            refrescarTabla();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Introduce un número entero válido.",
                    "Error de formato", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void registrarNuevoJugador() {
        String nombre = txtNuevoNombre.getText().trim();
        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Escribe un nombre para el nuevo jugador.",
                    "Campo vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (db_manager.crearJugador(nombre, 500)) {
            txtNuevoNombre.setText("");
            refrescarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "Ese nombre de jugador ya existe.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void estilizarBoton(JButton boton, Color colorFondo, Color colorHover) {
        boton.setFont(new Font(Font.SERIF, Font.BOLD, 16));
        boton.setForeground(Color.WHITE);
        boton.setBackground(colorFondo);
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_DORADO, 2),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)
        ));
        boton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { boton.setBackground(colorHover); }
            @Override
            public void mouseExited(MouseEvent e) { boton.setBackground(colorFondo); }
        });
    }

    // ========================================================
    // RENDERER PERSONALIZADO DE LA TABLA DE JUGADORES
    // ========================================================
    private static class CasinoJugadoresRenderer extends DefaultTableCellRenderer {

        private static final Color FILA_PAR = new Color(20, 88, 43);
        private static final Color FILA_IMPAR = new Color(28, 115, 58);
        private static final Color TEXTO_SALDO = new Color(130, 255, 150);

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

            if (isSelected) {
                setBackground(COLOR_DORADO);
                setForeground(Color.BLACK);
            } else {
                setBackground(row % 2 == 0 ? FILA_PAR : FILA_IMPAR);
                setForeground(Color.WHITE);
            }

            if (column == 2) {
                setHorizontalAlignment(SwingConstants.RIGHT);
                setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
                if (value instanceof Integer) {
                    setText(value + " €");
                    if (!isSelected) setForeground(TEXTO_SALDO);
                }
            } else {
                setHorizontalAlignment(SwingConstants.CENTER);
            }

            if (column == 3 && value != null) {
                setFont(new Font(Font.SERIF, Font.BOLD, 15));
                if ("★ ACTIVO".equals(value.toString()) && !isSelected) {
                    setForeground(COLOR_DORADO);
                }
            }

            return this;
        }
    }
}
