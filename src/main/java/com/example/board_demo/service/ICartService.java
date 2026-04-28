package com.example.board_demo.service;

import com.example.board_demo.dto.CartItem;
import com.example.board_demo.entity.Food;

import java.util.List;

/**
 * 购物车服务接口，定义购物车增删改查能力。
 */
public interface ICartService {

    /** 获取购物车条目列表 */
    List<CartItem> getCartItems();

    /** 添加商品到购物车 */
    void addToCart(Food food, int quantity);

    /** 从购物车移除商品 */
    void removeFromCart(Long foodId);

    /** 更新购物车中指定商品数量，数量 <= 0 时自动移除 */
    void updateQuantity(Long foodId, int quantity);

    /** 清空购物车 */
    void clearCart();

    /** 计算购物车总价 */
    double getTotalPrice();
}
