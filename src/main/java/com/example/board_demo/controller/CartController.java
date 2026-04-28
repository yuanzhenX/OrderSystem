package com.example.board_demo.controller;


import com.example.board_demo.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;


// 购物车控制器，处理与购物车相关的HTTP请求
@Controller
@RequestMapping("/cart")         //界面路径为http://localhost:8080/cart，由该类控制
public class CartController {

    //装配需要的组件
    private final CartService cartService;
    @Autowired
    public CartController(CartService cartService){
        this.cartService=cartService;
    }


    // 获取购物车数据
    @GetMapping("/data")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCartData() {
        Map<String, Object> response = new HashMap<>();
        response.put("cartItems", cartService.getCartItems());
        response.put("totalPrice", cartService.getTotalPrice());
        return ResponseEntity.ok(response);
    }


    // 更新购物车商品数量
    @PostMapping("/update")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateCart(@RequestParam(value="foodId") Long foodId, @RequestParam(value="quantity") int quantity) {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("Received update request - foodId: " + foodId + ", quantity: " + quantity);
            cartService.updateQuantity(foodId, quantity);
            response.put("success", true);
            response.put("cartItems", cartService.getCartItems());
            response.put("totalPrice", cartService.getTotalPrice());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            System.out.println("Error updating cart: " + e.getMessage());
            e.printStackTrace();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }


    // 从购物车移除商品
    @GetMapping("/remove/{foodId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeFromCart(@PathVariable Long foodId) {
        Map<String, Object> response = new HashMap<>();
        try {
            cartService.removeFromCart(foodId);
            response.put("success", true);
            response.put("cartItems", cartService.getCartItems());
            response.put("totalPrice", cartService.getTotalPrice());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }


    // 清空购物车
    @GetMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/food/list";
    }


}