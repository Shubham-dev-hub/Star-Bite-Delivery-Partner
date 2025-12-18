package com.example.starbitedp;

public class OrderItem {

    private String foodName;
    private int quantity;

    // Default constructor (required for Firebase)
    public OrderItem() {}

    // Constructor
    public OrderItem(String itemName, int quantity) {
        this.foodName = itemName;
        this.quantity = quantity;
    }

    // Getters and Setters
    public String getFoodName() { return foodName; }
    public void setFoodName(String itemName) { this.foodName = itemName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
