package com.stockwise.db;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:inventory.db";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initializeDatabase() {
        try (Connection con = getConnection(); Statement st = con.createStatement()) {

            // Products Table
            st.execute("CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, quantity INTEGER, price REAL, supplier_id INTEGER)");

            // Suppliers Table
            st.execute("CREATE TABLE IF NOT EXISTS suppliers (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT, contact TEXT)");

            // Orders Table (Note: Primary key is 'id')
            st.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "product_id INTEGER NOT NULL, " +
                    "quantity INTEGER NOT NULL, " +
                    "date TEXT NOT NULL)");

            System.out.println("Database initialized successfully.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- GENERIC DELETE & RENUMBER METHOD ---
    // This safely shifts IDs down (e.g., 4 becomes 3) after a deletion.
    private static void deleteAndRenumber(String tableName, String idColumn, int idToDelete) {
        String deleteSQL = "DELETE FROM " + tableName + " WHERE " + idColumn + " = ?";
        String shiftSQL = "UPDATE " + tableName + " SET " + idColumn + " = " + idColumn + " - 1 WHERE " + idColumn + " > ?";
        String resetSeqSQL = "UPDATE sqlite_sequence SET seq = (SELECT COALESCE(MAX(" + idColumn + "), 0) FROM " + tableName + ") WHERE name = '" + tableName + "'";

        try (Connection conn = getConnection()) {
            // 1. Delete the row
            try (PreparedStatement ps = conn.prepareStatement(deleteSQL)) {
                ps.setInt(1, idToDelete);
                int rows = ps.executeUpdate();
                if (rows == 0) return; // ID not found, stop here
            }

            // 2. Shift all higher IDs down by 1
            try (PreparedStatement ps = conn.prepareStatement(shiftSQL)) {
                ps.setInt(1, idToDelete);
                ps.executeUpdate();
            }

            // 3. Reset the sequence counter
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(resetSeqSQL);
            }

            System.out.println("Deleted ID " + idToDelete + " from " + tableName + " and renumbered.");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- PUBLIC METHODS ---
    public static void deleteProduct(int id) {
        deleteAndRenumber("products", "id", id);
    }

    public static void deleteSupplier(int id) {
        deleteAndRenumber("suppliers", "id", id);
    }

    public static void deleteOrder(int id) {
        // Note: Orders table uses 'order_id', not 'id'
        deleteAndRenumber("orders", "id", id);
    }
}