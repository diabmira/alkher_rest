package com.dineeasy.models;

public class OrderItem {
    private String dishId;
    private String dishName;
    private String imageUrl;
    private int quantity;
    private double unitPrice;

    public OrderItem() {}

    public OrderItem(String dishId, String dishName, String imageUrl, int quantity, double unitPrice) {
        this.dishId = dishId;
        this.dishName = dishName;
        this.imageUrl = imageUrl;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public String getDishId() { return dishId; }
    public void setDishId(String dishId) { this.dishId = dishId; }
    public String getDishName() { return dishName; }
    public void setDishName(String dishName) { this.dishName = dishName; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
}
