package com.example.board_demo.repository;

import com.example.board_demo.entity.Food;
import com.example.board_demo.enums.FoodType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface FoodRepository extends JpaRepository<Food, Long> {

    // 查找所有上架菜品（无分页，用于全量展示）
    List<Food> findByAvailableTrue();

    // 查找指定类型且上架的菜品（无分页，用于全量展示）
    List<Food> findByFoodTypeAndAvailableTrue(FoodType foodType);

    // 按关键词搜索菜品名（模糊、忽略大小写）
    List<Food> findByNameContainingIgnoreCase(String keyword);

    // ─── 分页版本，数据量大时使用 ────────────────────────────

    /** 分页查询所有上架菜品 */
    Page<Food> findByAvailableTrue(Pageable pageable);

    /** 分页查询指定类型且上架的菜品 */
    Page<Food> findByFoodTypeAndAvailableTrue(FoodType foodType, Pageable pageable);
}

