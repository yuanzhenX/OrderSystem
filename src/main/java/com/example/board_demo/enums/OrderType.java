package com.example.board_demo.enums;

public enum OrderType {
    PICKUP("门店自取"),
    DELIVERY("配送到家");

    private final String description;

    OrderType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
