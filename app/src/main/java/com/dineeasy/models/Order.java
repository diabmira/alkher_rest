package com.dineeasy.models;

import com.google.firebase.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private String id;
    private String customerId;
    private String customerName;
    private List<OrderItem> items = new ArrayList<>();
    private double totalPrice;
    private String type;
    private Integer tableNumber;
    private String status;
    private Timestamp createdAt;
    private Timestamp estimatedReadyAt;
    private String waiterId;
    private String notes;

    public Order() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Integer getTableNumber() { return tableNumber; }
    public void setTableNumber(Integer tableNumber) { this.tableNumber = tableNumber; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    public Timestamp getEstimatedReadyAt() { return estimatedReadyAt; }
    public void setEstimatedReadyAt(Timestamp estimatedReadyAt) { this.estimatedReadyAt = estimatedReadyAt; }
    public String getWaiterId() { return waiterId; }
    public void setWaiterId(String waiterId) { this.waiterId = waiterId; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
