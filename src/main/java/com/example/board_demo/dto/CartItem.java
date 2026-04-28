package com.example.board_demo.dto;

import java.io.Serializable;

/**
 * 购物车条目 DTO，只存 foodId + 数量，避免直接操作 JPA 托管实体导致脏检查副作用。
 */
public class CartItem implements Serializable {

    private Long foodId;
    private String foodName;
    private String foodImage;
    private double unitPrice;
    private int quantity;

    public CartItem() {}

    public CartItem(Long foodId, String foodName, String foodImage, double unitPrice, int quantity) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.foodImage = foodImage;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public Long getFoodId() { return foodId; }
    public void setFoodId(Long foodId) { this.foodId = foodId; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getFoodImage() { return foodImage; }
    public void setFoodImage(String foodImage) { this.foodImage = foodImage; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getSubtotal() { return unitPrice * quantity; }
}
