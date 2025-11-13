package com.stockwise.model;

public class Product {
    private int id;
    private String name;
    private int quantity;
    private double price;
    private int supplierId;

    public Product(int id, String name, int quantity, double price, int supplierId) {
        this.id = id;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.supplierId = supplierId;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public int getSupplierId() { return supplierId; }
}
