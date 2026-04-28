package com.example.board_demo.dto.validation.request;


import com.example.board_demo.enums.FoodType;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class DishForm {
    private Long id; // 添加 ID 字段（使用包装类型 Long，支持 null 值）

    @NotBlank(message = "菜品名称不能为空")
    @Size(max = 100, message = "菜品名称不能超过100个字符")
    private String name;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格必须大于0")
    private Double price;

    @NotNull(message = "分类不能为空")
    private FoodType foodType;

    @Size(max = 500, message = "描述不能超过500个字符")
    private String description;

    private String image;

    @NotNull(message = "上架状态不能为空")
    private Boolean available;


}