package com.example.board_demo.enums;

public enum UserRole {
    CUSTOMER("顾客"),    //顾客
    MERCHANT("商家"),    //商家
    DELIVERY("外卖员");   //外卖员

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
