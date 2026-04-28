package com.example.board_demo.service;

import com.example.board_demo.dto.validation.request.DishForm;
import com.example.board_demo.entity.Food;
import com.example.board_demo.exception.DishNotFoundException;
import com.example.board_demo.repository.FoodRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DishService implements IDishService {
    private final FoodRepository foodRepository;
    public DishService(FoodRepository foodRepository) {
        this.foodRepository = foodRepository;
    }

    public List<Food> getAllDishes() {
        return foodRepository.findAll();
    }

    // 通过id获取菜品
    public Food getDishById(Long id) { // 修改参数类型为 Long
        return foodRepository.findById(id) // 修改调用参数
                .orElseThrow(() -> new DishNotFoundException("Dish not found with id: " + id));
    }


    public void updateDish(Long id, DishForm dishForm) { // 修改参数类型为 Long
        Food dish = getDishById(id); // 调用修改后的方法
        dish.setName(dishForm.getName());
        dish.setPrice(dishForm.getPrice());
        dish.setFoodType(dishForm.getFoodType());
        dish.setDescription(dishForm.getDescription());
        dish.setImage(dishForm.getImage());
        dish.setAvailable(dishForm.getAvailable());
        foodRepository.save(dish);
    }

    public void deleteDish(Long id) { // 修改参数类型为 Long
        foodRepository.deleteById(id); // 修改调用参数
    }

}
