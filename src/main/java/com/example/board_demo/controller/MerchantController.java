package com.example.board_demo.controller;

import com.example.board_demo.config.MerchantConfig;
import com.example.board_demo.dto.validation.request.LoginForm;
import com.example.board_demo.dto.validation.request.DishForm;
import com.example.board_demo.entity.Food;
import com.example.board_demo.entity.Order;
import com.example.board_demo.enums.OrderStatus;
import com.example.board_demo.repository.FoodRepository;
import com.example.board_demo.service.DishService;
import com.example.board_demo.service.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/merchant")
public class MerchantController {
    private static final Logger logger = LoggerFactory.getLogger(MerchantController.class);

    private final MerchantConfig merchantConfig;
    private final DishService dishService;
    private final OrderService orderService;
    private final FoodRepository foodRepository;

    @Autowired
    public MerchantController(MerchantConfig merchantConfig, DishService dishService,
                              OrderService orderService, FoodRepository foodRepository) {
        this.merchantConfig = merchantConfig;
        this.dishService = dishService;
        this.orderService = orderService;
        this.foodRepository = foodRepository;
    }

    // ==================== 商家登录 ====================

    @GetMapping("/auth/login")
    public String showLoginPage(Model model) {
        if (!model.containsAttribute("LoginForm")) {
            model.addAttribute("LoginForm", new LoginForm());
        }
        return "Merchant/login";
    }

    @PostMapping("/auth/login")
    public String processLogin(
            @Valid @ModelAttribute("LoginForm") LoginForm loginForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.LoginForm", bindingResult);
            redirectAttributes.addFlashAttribute("LoginForm", loginForm);
            return "redirect:/merchant/auth/login";
        }

        String configuredUsername = merchantConfig.getUsername();
        String configuredPassword = merchantConfig.getPassword();

        if (configuredUsername.equals(loginForm.getAccount())
            && configuredPassword.equals(loginForm.getPassword())) {

            // 创建认证对象
            List<GrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_MERCHANT"));

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    loginForm.getAccount(),
                    null,
                    authorities);

            // 设置安全上下文
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            return "redirect:/merchant/dashboard";
        } else {
            redirectAttributes.addFlashAttribute("error", "账号或密码错误");
            return "redirect:/merchant/auth/login";
        }
    }

    @GetMapping("/auth/logout")
    public String logout() {
        SecurityContextHolder.clearContext();
        return "redirect:/";
    }

    // ==================== 商家Dashboard ====================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Food> foods = dishService.getAllDishes();
        List<Order> pendingOrders = orderService.getPendingOrders();
        List<Order> allOrders = orderService.getMerchantOrders();

        model.addAttribute("foods", foods);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("allOrders", allOrders);
        model.addAttribute("merchantName", merchantConfig.getName());

        return "Merchant/dashboard";
    }

    // ==================== 菜品管理 ====================

    @GetMapping("/food/add")
    public String showAddFoodPage(Model model) {
        if (!model.containsAttribute("DishForm")) {
            model.addAttribute("DishForm", new DishForm());
        }
        model.addAttribute("isEdit", false);
        return "Merchant/food_form";
    }

    @PostMapping("/food/add")
    public String addFood(
            @Valid @ModelAttribute("DishForm") DishForm dishForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.DishForm", bindingResult);
            redirectAttributes.addFlashAttribute("DishForm", dishForm);
            return "redirect:/merchant/food/add";
        }

        try {
            Food food = new Food();
            food.setName(dishForm.getName());
            food.setDescription(dishForm.getDescription());
            food.setPrice(dishForm.getPrice());
            food.setFoodType(dishForm.getFoodType());
            food.setImage(dishForm.getImage());
            food.setAvailable(dishForm.getAvailable() != null ? dishForm.getAvailable() : true);
            foodRepository.save(food);
            redirectAttributes.addFlashAttribute("success", "菜品添加成功！");
        } catch (Exception e) {
            logger.error("添加菜品失败", e);
            redirectAttributes.addFlashAttribute("error", "添加失败：" + e.getMessage());
        }

        return "redirect:/merchant/dashboard";
    }

    @GetMapping("/food/edit/{id}")
    public String showEditFoodPage(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Food food = dishService.getDishById(id);
        if (food == null) {
            redirectAttributes.addFlashAttribute("error", "菜品不存在");
            return "redirect:/merchant/dashboard";
        }

        DishForm dishForm = new DishForm();
        dishForm.setName(food.getName());
        dishForm.setDescription(food.getDescription());
        dishForm.setPrice(food.getPrice());
        dishForm.setFoodType(food.getFoodType());
        dishForm.setImage(food.getImage());
        dishForm.setAvailable(food.getAvailable());

        model.addAttribute("DishForm", dishForm);
        model.addAttribute("food", food);
        model.addAttribute("isEdit", true);

        return "Merchant/food_form";
    }

    @PostMapping("/food/edit/{id}")
    public String editFood(
            @PathVariable Long id,
            @Valid @ModelAttribute("DishForm") DishForm dishForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.DishForm", bindingResult);
            redirectAttributes.addFlashAttribute("DishForm", dishForm);
            return "redirect:/merchant/food/edit/" + id;
        }

        try {
            dishService.updateDish(id, dishForm);
            redirectAttributes.addFlashAttribute("success", "菜品更新成功！");
        } catch (Exception e) {
            logger.error("更新菜品失败", e);
            redirectAttributes.addFlashAttribute("error", "更新失败：" + e.getMessage());
        }

        return "redirect:/merchant/dashboard";
    }

    @GetMapping("/food/delete/{id}")
    public String deleteFood(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            dishService.deleteDish(id);
            redirectAttributes.addFlashAttribute("success", "菜品已删除");
        } catch (Exception e) {
            logger.error("删除菜品失败", e);
            redirectAttributes.addFlashAttribute("error", "删除失败：" + e.getMessage());
        }
        return "redirect:/merchant/dashboard";
    }

    // ==================== 订单管理 ====================

    @GetMapping("/orders")
    public String orders(Model model) {
        List<Order> pendingOrders = orderService.getPendingOrders();
        List<Order> historyOrders = orderService.getHistoryOrders();

        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("historyOrders", historyOrders);

        return "Merchant/orders";
    }

    @GetMapping("/order/detail/{id}")
    public String orderDetail(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            Order order = orderService.getOrderByIdWithCustomer(id);
            model.addAttribute("order", order);
            return "Merchant/order_detail";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "订单不存在");
            return "redirect:/merchant/orders";
        }
    }

    @PostMapping("/order/preparing/{id}")
    public String startPreparing(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, OrderStatus.PREPARING);
            redirectAttributes.addFlashAttribute("success", "已开始制作");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "操作失败：" + e.getMessage());
        }
        return "redirect:/merchant/orders";
    }

    @PostMapping("/order/ready/{id}")
    public String readyForPickup(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, OrderStatus.READY_FOR_PICKUP);
            redirectAttributes.addFlashAttribute("success", "已标记为可取餐/配送");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "操作失败：" + e.getMessage());
        }
        return "redirect:/merchant/orders";
    }

    @PostMapping("/order/complete/{id}")
    public String completeOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, OrderStatus.COMPLETED);
            redirectAttributes.addFlashAttribute("success", "订单已完成");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "操作失败：" + e.getMessage());
        }
        return "redirect:/merchant/orders";
    }

    @PostMapping("/order/cancel/{id}")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            orderService.updateOrderStatus(id, OrderStatus.CANCELLED);
            redirectAttributes.addFlashAttribute("success", "订单已取消");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "操作失败：" + e.getMessage());
        }
        return "redirect:/merchant/orders";
    }
}
