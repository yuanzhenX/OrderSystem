package com.example.board_demo.service;

import com.example.board_demo.dto.CartItem;
import com.example.board_demo.entity.Food;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 购物车服务类。
 * 使用 CartItem DTO 存储购物车数据，不直接持有 JPA 托管实体，
 * 避免 Hibernate 一级缓存脏检查副作用。
 */
@Service
public class CartService implements ICartService {

    private static final String CART_SESSION_KEY = "shoppingCart";

    // 获取当前会话
    private HttpSession getSession() {
        ServletRequestAttributes attr = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
        return attr.getRequest().getSession(true);
    }

    // 获取购物车（内部使用 Map<foodId, CartItem>）
    @SuppressWarnings("unchecked")
    private Map<Long, CartItem> getCartMap() {
        Map<Long, CartItem> cart = (Map<Long, CartItem>) getSession().getAttribute(CART_SESSION_KEY);
        if (cart == null) {
            cart = new LinkedHashMap<>();
            getSession().setAttribute(CART_SESSION_KEY, cart);
        }
        return cart;
    }

    /**
     * 获取购物车条目列表（只读快照，不含 JPA 实体）
     */
    public List<CartItem> getCartItems() {
        return new ArrayList<>(getCartMap().values());
    }

    /**
     * 添加商品到购物车（传入 Food 实体仅读取数据，不修改实体本身）
     */
    public void addToCart(Food food, int quantity) {
        if (quantity <= 0) return;
        Map<Long, CartItem> cart = getCartMap();
        if (cart.containsKey(food.getId())) {
            CartItem existing = cart.get(food.getId());
            existing.setQuantity(existing.getQuantity() + quantity);
        } else {
            cart.put(food.getId(), new CartItem(
                    food.getId(),
                    food.getName(),
                    food.getImage(),
                    food.getPrice(),
                    quantity
            ));
        }
    }

    /**
     * 从购物车移除商品
     */
    public void removeFromCart(Long foodId) {
        getCartMap().remove(foodId);
    }

    /**
     * 更新购物车中指定商品的数量，数量 <= 0 时自动移除
     */
    public void updateQuantity(Long foodId, int quantity) {
        Map<Long, CartItem> cart = getCartMap();
        if (!cart.containsKey(foodId)) return;
        if (quantity <= 0) {
            cart.remove(foodId);
        } else {
            cart.get(foodId).setQuantity(quantity);
        }
    }

    /**
     * 清空购物车
     */
    public void clearCart() {
        getSession().removeAttribute(CART_SESSION_KEY);
    }

    /**
     * 计算购物车总价
     */
    public double getTotalPrice() {
        return getCartItems().stream()
                .mapToDouble(CartItem::getSubtotal)
                .sum();
    }
}
