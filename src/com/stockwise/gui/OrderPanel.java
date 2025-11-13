package com.stockwise.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import com.stockwise.db.DatabaseManager;

public class OrderPanel extends JPanel {

    private JTable orderTable;
    private DefaultTableModel tableModel;

    public OrderPanel() {
        setLayout(new BorderLayout());

        // 1. Setup Table
        String[] columnNames = {"Order ID", "Product ID", "Quantity", "Date"};
        tableModel = new DefaultTableModel(columnNames, 0);
        orderTable = new JTable(tableModel);
        orderTable.setFillsViewportHeight(true);

        // 2. Setup Buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton btnAdd = new JButton("Add Order");
        btnAdd.addActionListener(e -> addOrder());
        topPanel.add(btnAdd);

        JButton btnDelete = new JButton("Delete Order");
        btnDelete.addActionListener(e -> deleteOrder());
        topPanel.add(btnDelete);

        // 3. Add components to main panel
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(orderTable), BorderLayout.CENTER);

        // 4. Load data
        loadOrdersFromDatabase();
    }

    private void loadOrdersFromDatabase() {
        tableModel.setRowCount(0); // Clear table
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM orders ORDER BY id ASC")) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"), // IMPORTANT: Matches DB column name
                        rs.getInt("product_id"),
                        rs.getInt("quantity"),
                        rs.getString("date")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addOrder() {
        try {
            String pIdStr = JOptionPane.showInputDialog("Enter Product ID:");
            if (pIdStr == null) return;
            int productId = Integer.parseInt(pIdStr);

            String qtyStr = JOptionPane.showInputDialog("Enter Quantity:");
            if (qtyStr == null) return;
            int qty = Integer.parseInt(qtyStr);

            String date = LocalDate.now().toString();

            try (Connection con = DatabaseManager.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO orders(product_id, quantity, date) VALUES (?, ?, ?)")) {

                ps.setInt(1, productId);
                ps.setInt(2, qty);
                ps.setString(3, date);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Order Added Successfully!");
                loadOrdersFromDatabase(); // Refresh table
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers.", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    private void deleteOrder() {
        int selectedRow = orderTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an order to delete.");
            return;
        }

        // Get Order ID from the first column (Column 0)
        int orderId = (int) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Order ID " + orderId + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Call the Manager to Delete AND Renumber
            DatabaseManager.deleteOrder(orderId);

            // Refresh Table immediately
            loadOrdersFromDatabase();
            
            JOptionPane.showMessageDialog(this, "Order deleted and IDs reset successfully!");
        }
    }
}