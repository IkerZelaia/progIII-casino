package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class db_manager {
	
	

    private static final String URL = "jdbc:sqlite:res/db/casino_db.db";

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL);
    }
    
    

    public static void inicializarBD() {
        String sqlTabla = "CREATE TABLE IF NOT EXISTS jugadores ("
                        + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                        + "nombre TEXT NOT NULL UNIQUE, "
                        + "saldo INTEGER NOT NULL"
                        + ");";

        try (Connection conn = conectar(); Statement stmt = conn.createStatement()) {
            stmt.execute(sqlTabla);

            // Si no hay jugadores registrados, creamos dos por defecto
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) AS total FROM jugadores");
            boolean c = rs.next() && rs.getInt("total") == 0;
            rs.close();
            if (c) {
                crearJugador("Jugador 1", 1000);
                crearJugador("Jugador VIP", 2500);
            }
            
        } catch (SQLException e) {
            System.err.println("Error al inicializar BD: " + e.getMessage());
        }
    }

    public static boolean crearJugador(String nombre, int saldoInicial) {
        String sql = "INSERT INTO jugadores (nombre, saldo) VALUES (?, ?)";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nombre.trim());
            pstmt.setInt(2, saldoInicial);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al crear jugador (puede que ya exista): " + e.getMessage());
            return false;
        }
    }

    
    
    public static List<db_player> obtenerJugadores() {
        List<db_player> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, saldo FROM jugadores ORDER BY id ASC";

        try (Connection conn = conectar();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                lista.add(new db_player(
                    rs.getInt("id"),
                    rs.getString("nombre"),
                    rs.getInt("saldo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener jugadores: " + e.getMessage());
        }
        return lista;
    }
    
    
    

    // Suma dinero al saldo existente en la base de datos
    public static void ingresarDinero(int idJugador, int cantidad) {
    	
        String sql = "UPDATE jugadores SET saldo = saldo + ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
        	
            pstmt.setInt(1, cantidad);
            pstmt.setInt(2, idJugador);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al ingresar dinero: " + e.getMessage());
        }
    }
    
    

    // Sobrescribe el saldo exacto
    public static void actualizarSaldo(int idJugador, int nuevoSaldo) {
    	
        String sql = "UPDATE jugadores SET saldo = ? WHERE id = ?";
        try (Connection conn = conectar(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, nuevoSaldo);
            pstmt.setInt(2, idJugador);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo: " + e.getMessage());
        }
    }
}