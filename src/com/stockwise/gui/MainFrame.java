package com.stockwise.gui;

import javax.swing.*;
import java.awt.*;
import com.stockwise.db.DatabaseManager;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("StockWise - Inventory Management System");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.add("Inventory", new InventoryPanel());
        tabs.add("Suppliers", new SupplierPanel());
        tabs.add("Orders", new OrderPanel());

        add(tabs);
        setVisible(true);
    }

    public static void main(String[] args) {
        DatabaseManager.initializeDatabase();
        SwingUtilities.invokeLater(MainFrame::new);
    }
}
