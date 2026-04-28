package com.example.board_demo.enums;

public enum FoodType {
    MAIN("主菜"),     //主菜
    DESSERT("点心"),  //点心
    DRINK("饮料");     //饮料

    private final String description;

    FoodType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
