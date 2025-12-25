package com.example.simplepos;

public class Sale {
    private int id;
    private String productName;
    private int quantity;
    private double totalAmount;
    private String timestamp;

    public Sale(int id, String productName, int quantity, double totalAmount, String timestamp) {
        this.id = id;
        this.productName = productName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.timestamp = timestamp;
    }

    public int getId() {
        return id;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getTimestamp() {
        return timestamp;
    }
}