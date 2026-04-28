package com.example.board_demo.controller;

import com.example.board_demo.dto.CartItem;
import com.example.board_demo.entity.Customer;
import com.example.board_demo.entity.Food;
import com.example.board_demo.enums.FoodType;
import com.example.board_demo.repository.FoodRepository;
import com.example.board_demo.service.AuthService;
import com.example.board_demo.service.CartService;
import com.example.board_demo.util.SessionContext;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;


// 菜品控制器，处理与菜品相关的HTTP请求
@Controller
@RequestMapping("/food")
public class FoodController {

    //装配需要的组件
    private final FoodRepository foodRepository;
    private final CartService cartService;
    private final AuthService authService;
    private final SessionContext sessionContext;

    @Autowired
    public FoodController(FoodRepository foodRepository, CartService cartService,
                          AuthService authService, SessionContext sessionContext) {
        this.foodRepository = foodRepository;
        this.cartService = cartService;
        this.authService = authService;
        this.sessionContext = sessionContext;
    }


    // 显示所有菜品
    @GetMapping("/list")
    public String listFoods(@RequestParam(value = "type", required = false) FoodType type, Model model, HttpSession session) {
        // 根据 type 参数过滤菜品
        List<Food> foods;
        if (type != null) {
            foods = foodRepository.findByFoodTypeAndAvailableTrue(type);  // 调用按类型查询的方法
        } else {
            foods = foodRepository.findByAvailableTrue();  // 查询所有菜品
        }
        model.addAttribute("foods", foods);

        //传递用户（通过 SessionContext 统一获取账号，减少对 SecurityContextHolder 的直接依赖）
        String account = sessionContext.getCurrentAccount();
        Customer customer = authService.getCustomerByAccount(account);
        model.addAttribute("customer", customer);
        sessionContext.saveCustomerToSession(session, customer);

        // 添加购物车数据
        List<CartItem> cartItems = cartService.getCartItems();
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", cartService.getTotalPrice());
        return "Customer/dashboard";
    }


    // 显示菜品详情
    @GetMapping("/{id}/detail")
    public String showFoodDetail(@PathVariable Long id, Model model) {
        Optional<Food> foodOptional = foodRepository.findById(id);
        if (foodOptional.isPresent()) {
            // 当实体存在时，将其添加到模型中
            model.addAttribute("food", foodOptional.get());
        } else {
            // 当实体不存在时，重定向到菜品列表页面
            return "redirect:/food/list";
        }
        return "Customer/food_detail";
    }


    // 添加菜品到购物车
    @PostMapping("/{id}/addToCart")
    public String addToCart(@PathVariable Long id, @RequestParam(value="quantity", defaultValue = "1") int quantity) {
        Optional<Food> foodOptional = foodRepository.findById(id);

        if (foodOptional.isPresent()) {
            // 存在：添加到购物车
            cartService.addToCart(foodOptional.get(), quantity);
            return "redirect:/food/list";
        }
        return null;
    }


}