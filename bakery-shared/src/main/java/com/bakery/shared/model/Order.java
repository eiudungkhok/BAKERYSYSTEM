package com.bakery.shared.model;

public class Order {
    private String orderId;
    private String orderDate;
    private double totalAmount;
    private String customerName;
    private String customerPhone;

    public Order(String orderId, String orderDate, double totalAmount, String customerName, String customerPhone) {
        this.orderId = orderId;
        this.orderDate = orderDate;
        this.totalAmount = totalAmount;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
    }

    public String getOrderId() { return orderId; }
    public String getOrderDate() { return orderDate; }
    public double getTotalAmount() { return totalAmount; }
    public String getCustomerName() { return customerName; }
    public String getCustomerPhone() { return customerPhone; }
}