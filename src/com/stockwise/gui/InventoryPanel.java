package com.stockwise.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.stockwise.db.DatabaseManager;

public class InventoryPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public InventoryPanel() {
        setLayout(new BorderLayout());
        model = new DefaultTableModel(new String[]{"ID", "Name", "Qty", "Price"}, 0);
        table = new JTable(model);
        loadProducts();

        // 1. Create a panel to hold the buttons
        JPanel buttonPanel = new JPanel();
        
        // 2. Create the "Add Product" button
        JButton addBtn = new JButton("Add Product");
        addBtn.addActionListener(e -> addProduct());
        buttonPanel.add(addBtn);

        // 3. Create the "Delete Product" button
        JButton deleteBtn = new JButton("Delete Product");
        deleteBtn.addActionListener(e -> deleteProduct());
        buttonPanel.add(deleteBtn);

        // 4. Add the table and button panel
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadProducts() {
        model.setRowCount(0);
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM products")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("quantity"),
                        rs.getDouble("price")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addProduct() {
        String name = JOptionPane.showInputDialog("Product Name:");
        if (name == null) return; // Handle cancel

        try {
            String qtyStr = JOptionPane.showInputDialog("Quantity:");
            if (qtyStr == null) return;
            int qty = Integer.parseInt(qtyStr);

            String priceStr = JOptionPane.showInputDialog("Price:");
            if (priceStr == null) return;
            double price = Double.parseDouble(priceStr);

            try (Connection con = DatabaseManager.getConnection();
                 PreparedStatement ps = con.prepareStatement("INSERT INTO products(name,quantity,price) VALUES(?,?,?)")) {
                ps.setString(1, name);
                ps.setInt(2, qty);
                ps.setDouble(3, price);
                ps.executeUpdate();
                loadProducts();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number format.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void deleteProduct() {
        // 1. Get the selected row
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a product to delete.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // 2. Get ID and Name
        int productId = (int) model.getValueAt(selectedRow, 0);
        String productName = (String) model.getValueAt(selectedRow, 1);

        // 3. Confirm
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete '" + productName + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // 4. CALL THE NEW DB MANAGER METHOD
            // This handles the deletion AND the ID reset
            DatabaseManager.deleteProduct(productId);

            // 5. Refresh the table to see the changes
            loadProducts();
            
            JOptionPane.showMessageDialog(this, "Product deleted successfully.");
        }
    }
}