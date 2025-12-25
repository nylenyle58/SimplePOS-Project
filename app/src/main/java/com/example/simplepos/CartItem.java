package com.example.simplepos;

public class CartItem {
    private Product product;
    private int quantity;
    private double totalAmount;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.totalAmount = product.getPrice() * quantity;
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalAmount = product.getPrice() * quantity;
    }
}