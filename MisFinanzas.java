import java.sql.*;
import javax.swing.JOptionPane;

public class MisFinanzas {
    // Configuración de la base de datos
    private static final String URL = "jdbc:sqlite:prueba_nueva.db";

    public static void main(String[] args) {
        crearTabla();
        int opcion = 0;
        String[] botones = { "Registrar gastos", "Ver historial", "Total", "Limpiar BD", "Borrar uno", "Salir" };

        while (opcion != 5) {
            opcion = JOptionPane.showOptionDialog(null, "Que deseas hacer hoy?",
                    "Mi gestor de finanzas", javax.swing.JOptionPane.DEFAULT_OPTION,
                    javax.swing.JOptionPane.INFORMATION_MESSAGE, null, botones, botones[0]);

            switch (opcion) {
                case 0:
                    // Registrar gastos
                    String desc = JOptionPane.showInputDialog("¿En qué gastaste?");
                    String montoStr = JOptionPane.showInputDialog("Introduce el monto:");
                    if (desc != null && montoStr != null) {
                        try {
                            double monto = Double.parseDouble(montoStr);
                            guardarMonto(monto, desc);
                            JOptionPane.showMessageDialog(null, "Guardado con exito.");
                        } catch (NumberFormatException e) {
                            JOptionPane.showMessageDialog(null, "Monto inválido. Por favor, introduce un número.");
                        }
                    }
                    break;

                case 1:// Ver historial
                    mostrarHistorialVentana();
                    break;

                case 2: // Total
                    calcularTotalVentana();
                    break;

                case 3: // Limpiar BD
                    int confirmar = JOptionPane.showConfirmDialog(null, "¿Seguro que quieres borrar todo?");
                    if (confirmar == JOptionPane.YES_OPTION) {
                        limpiarBaseDeDatos();
                    }
                    break;

                case 4: // Borrar uno
                    borrarGastoIndividual();
                    break;

                case 5: // Salir
                    JOptionPane.showMessageDialog(null, "¡Hasta luego! Cuida tu dinero.");
                    System.exit(0);
                    break;
            }
        }
    }

    public static void mostrarHistorialVentana() {
        String sql = "SELECT * FROM movimientos";
        StringBuilder historial = new StringBuilder("--- Historial de Gastos ---\n\n");
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String fecha = rs.getString("fecha");
                String desc = rs.getString("descripcion");
                double monto = rs.getDouble("monto");
                
                historial.append(String.format("ID: %d | %s | %s: $%.2f\n",
                        rs.getInt("id"), rs.getString("fecha"), rs.getString("descripcion"), rs.getDouble("monto")));

            }
            JOptionPane.showMessageDialog(null, historial.toString());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al leer: " + e.getMessage());
        }
    }

    public static void calcularTotalVentana() {
        String sql = "SELECT SUM(monto) AS total FROM movimientos";
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                double total = rs.getDouble("total");
                JOptionPane.showMessageDialog(null, "Total acumulado: $" + total);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error al calcular total: " + e.getMessage());
        }
    }

    // --- MÉTODOS DE BASE DE DATOS ---
    public static void crearTabla() {
        String sql = "CREATE TABLE IF NOT EXISTS movimientos (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "monto REAL NOT NULL, " +
                "descripcion TEXT NOT NULL, " +
                "fecha DATETIME DEFAULT CURRENT_TIMESTAMP)";
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.out.println("Error al crear tabla: " + e.getMessage());
        }
    }

    public static void guardarMonto(double monto, String desc) {
        String sql = "INSERT INTO movimientos(monto, descripcion) VALUES(?, ?)";
        try (Connection conn = DriverManager.getConnection(URL);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, monto);
            pstmt.setString(2, desc);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void limpiarBaseDeDatos() {
        String sql = "DELETE FROM movimientos";
        try (Connection conn = DriverManager.getConnection(URL);
                Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            JOptionPane.showMessageDialog(null, "Base de datos limpiada.");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void borrarGastoIndividual() {
        String idStr = JOptionPane.showInputDialog("Introduce el ID del gasto a borrar:");
        if (idStr != null) {
            try {
                int id = Integer.parseInt(idStr);
                String sql = "DELETE FROM movimientos WHERE id = ?";
                try (Connection conn = DriverManager.getConnection(URL);
                        PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    pstmt.setInt(1, id);
                    int affectedRows = pstmt.executeUpdate();
                    if (affectedRows > 0) {
                        JOptionPane.showMessageDialog(null, "Gasto con ID." + id + " eliminado.");
                    } else {
                        JOptionPane.showMessageDialog(null, "No se encontró el ID.");
                    }
                }
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(null, "ID inválido. Por favor, introduce un número.");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error al borrar gasto: " + e.getMessage());
            }
        }
    }
}