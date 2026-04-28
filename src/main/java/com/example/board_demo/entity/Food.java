package com.example.board_demo.entity;

import com.example.board_demo.enums.FoodType;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

// 菜品实体类，实现Serializable接口以便在Session中存储
@Entity
@Getter
@Setter
@Table(name = "food")
public class Food{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;         // 菜品ID
    private String name;     // 菜品名称
    private String image;    // 菜品图片URL
    private String description; // 菜品描述
    private double price;    // 菜品价格
    private int quantity;   //数量
    @Column(name="type")
    @Enumerated(EnumType.STRING)
    private FoodType foodType;   //菜品类别

    @Column(nullable = false)
    private Boolean available = true;   //上架状态


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Food food = (Food) o;
        return id.equals(food.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}