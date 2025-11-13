package com.stockwise.gui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import com.stockwise.db.DatabaseManager;

public class SupplierPanel extends JPanel {
    private JTable table;
    private DefaultTableModel model;

    public SupplierPanel() {
        setLayout(new BorderLayout());
        
        // 1. Setup Table
        model = new DefaultTableModel(new String[]{"ID", "Name", "Contact"}, 0);
        table = new JTable(model);
        loadSuppliers();

        // 2. Create Button Panel (to hold both Add and Delete)
        JPanel buttonPanel = new JPanel();

        JButton addBtn = new JButton("Add Supplier");
        addBtn.addActionListener(e -> addSupplier());
        buttonPanel.add(addBtn);

        // --- NEW DELETE BUTTON ---
        JButton deleteBtn = new JButton("Delete Supplier");
        deleteBtn.addActionListener(e -> deleteSupplier());
        buttonPanel.add(deleteBtn);

        // 3. Add components to main panel
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadSuppliers() {
        model.setRowCount(0);
        try (Connection con = DatabaseManager.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM suppliers")) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("contact")
                });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void addSupplier() {
        String name = JOptionPane.showInputDialog("Supplier Name:");
        if (name == null || name.trim().isEmpty()) return; // Basic validation

        String contact = JOptionPane.showInputDialog("Contact Info:");
        if (contact == null) return;

        try (Connection con = DatabaseManager.getConnection();
             PreparedStatement ps = con.prepareStatement("INSERT INTO suppliers(name,contact) VALUES(?,?)")) {
            ps.setString(1, name);
            ps.setString(2, contact);
            ps.executeUpdate();
            loadSuppliers();
            JOptionPane.showMessageDialog(this, "Supplier Added!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // --- NEW DELETE METHOD ---
    private void deleteSupplier() {
        int selectedRow = table.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a supplier to delete.", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get ID and Name for confirmation
        int id = (int) model.getValueAt(selectedRow, 0);
        String name = (String) model.getValueAt(selectedRow, 1);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete supplier '" + name + "'?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Call the backend method
            DatabaseManager.deleteSupplier(id);
            
            // Refresh the table
            loadSuppliers();
            
            JOptionPane.showMessageDialog(this, "Supplier deleted successfully.");
        }
    }
}