package com.example.board_demo.service;

import com.example.board_demo.dto.validation.request.DishForm;
import com.example.board_demo.entity.Food;

import java.util.List;

/**
 * 菜品服务接口，定义菜品管理能力。
 */
public interface IDishService {

    /** 获取所有菜品 */
    List<Food> getAllDishes();

    /** 根据 ID 获取菜品，不存在时抛出 DishNotFoundException */
    Food getDishById(Long id);

    /** 更新菜品信息 */
    void updateDish(Long id, DishForm dishForm);

    /** 删除菜品 */
    void deleteDish(Long id);
}
