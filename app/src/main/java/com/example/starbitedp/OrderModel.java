package com.example.starbitedp;

import java.util.List;

public class OrderModel {

    private String orderId;
    private String receiverName, phoneNumber, address;
    private String restaurantName, restaurantPhone, restaurantAddress;
    private List<OrderItem> orderItems; // List of ordered food items
    private String status, deliveryStatus, paymentMethod; // Pending, Accepted, Prepared, Completed

    // Default constructor (required for Firebase)
    public OrderModel() {}

    // Constructor
    public OrderModel(String orderId,String rName, String rNumber, String rAdd, String customerName, String customerPhone, String add, List<OrderItem> items, String status, String dS, String pMode) {
        this.orderId = orderId;
        this.restaurantName = rName;
        this.restaurantPhone = rNumber;
        this.restaurantAddress = rAdd;
        this.receiverName = customerName;
        this.phoneNumber = customerPhone;
        this.address = add;
        this.orderItems = items;
        this.status = status;
        this.deliveryStatus = dS;
        this.paymentMethod = pMode;
    }

    // Getters and Setters
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }

    public String getReceiverName() { return receiverName; }
    public void setReceiverName(String customerName) { this.receiverName = customerName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String customerPhone) { this.phoneNumber = customerPhone; }

    public List<OrderItem> getOrderItems() { return orderItems; }
    public void setOrderItems(List<OrderItem> items) { this.orderItems = items; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public void setRestaurantName(String restaurantName) {
        this.restaurantName = restaurantName;
    }

    public String getRestaurantPhone() {
        return restaurantPhone;
    }

    public void setRestaurantPhone(String restaurantPhone) {
        this.restaurantPhone = restaurantPhone;
    }

    public String getRestaurantAddress() {
        return restaurantAddress;
    }

    public void setRestaurantAddress(String rAddress) {
        this.restaurantAddress = rAddress;
    }

    public String getDeliveryStatus() {
        return deliveryStatus;
    }

    public void setDeliveryStatus(String deliveryStatus) {
        this.deliveryStatus = deliveryStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMode) {
        this.paymentMethod = paymentMode;
    }
}
