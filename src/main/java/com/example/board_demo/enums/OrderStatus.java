package com.example.board_demo.enums;


public enum OrderStatus {
    PREPARING("制作中"),   //自取
    READY_FOR_PICKUP("制作完成"),   //自取
    DELIVERING("配送中"),   //配送
    COMPLETED("已送达"),   //配送
    CANCELLED("已取消");   //配送

    private final String description;

    OrderStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}