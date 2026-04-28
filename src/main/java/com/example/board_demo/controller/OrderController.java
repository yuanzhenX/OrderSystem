package com.example.board_demo.controller;

import com.example.board_demo.dto.CartItem;
import com.example.board_demo.entity.Customer;
import com.example.board_demo.entity.Order;
import com.example.board_demo.enums.OrderType;
import com.example.board_demo.service.AuthService;
import com.example.board_demo.service.CartService;
import com.example.board_demo.service.OrderService;
import com.example.board_demo.util.SessionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;
import java.util.List;


@Controller
@RequestMapping("/order")
public class OrderController {

    private final CartService cartService;
    private final OrderService orderService;
    private final AuthService authService;
    private final SessionContext sessionContext;

    @Autowired
    public OrderController(CartService cartService, OrderService orderService,
                           AuthService authService, SessionContext sessionContext) {
        this.cartService = cartService;
        this.orderService = orderService;
        this.authService = authService;
        this.sessionContext = sessionContext;
    }


    // 结算页面
    @PostMapping("/checkout")
    public String checkout(@RequestParam(value = "deliveryOption") String deliveryOption, HttpSession session, Model model) {
        OrderType type = OrderType.valueOf(deliveryOption);   //获取订单类型
        // 创建订单
        Order order = orderService.createOrder(type);
        session.setAttribute("currentOrder", order);
        // 获取购物车商品
        List<CartItem> cartItems = cartService.getCartItems();
        if (cartItems.isEmpty()) {
            return "redirect:/check_error";
        }

        double totalPrice = cartService.getTotalPrice();
        model.addAttribute("orderType", type);
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("totalPrice", totalPrice);

        return "Customer/order_checkout";
    }


    // 提交订单
    @PostMapping("/submit")
    public String submitOrder(HttpSession session, Model model) {
        // 获取购物车的订单项
        List<CartItem> cartItems = cartService.getCartItems();
        if (cartItems.isEmpty()) {
            return "redirect:/submit_error";
        }

        //获取购物车里菜品的总价
        double totalPrice = cartService.getTotalPrice();

        // 从session获取订单并填充
        Order order = (Order) session.getAttribute("currentOrder");
        Order filled_order = orderService.fillOrder(order, cartItems, totalPrice);

        // 清空购物车
        cartService.clearCart();

        // 将订单信息传递给视图
        model.addAttribute("order", filled_order);

        return "Customer/order_confirmation";
    }


    // 订单确认页面
    @GetMapping("/confirmation")
    public String orderConfirmation(String orderNumber, Model model) {
        // 根据订单号查询订单
        Order order = orderService.getOrderByNumber(orderNumber);

        model.addAttribute("order", order);
        return "Customer/order_confirmation";
    }


    // 订单历史页面
    @GetMapping("/history")
    public String orderHistory(Model model, HttpSession session) {

        // 查询订单历史
        List<Order> orders = orderService.getOrderHistory();
        model.addAttribute("orders", orders);

        // 优先从 SecurityContext 获取，兜底从 Session 获取
        String account = sessionContext.getCurrentAccount();
        Customer customer = (account != null) ? authService.getCustomerByAccount(account) : null;
        if (customer == null) {
            customer = sessionContext.getCustomerFromSession(session);
        }
        model.addAttribute("customer", customer);

        return "Customer/order_history";
    }


    // 订单详情页面
    @GetMapping("/detail/{orderNumber}")
    public String orderDetail(@PathVariable String orderNumber, Model model) {
        Order order = orderService.getOrderByNumber(orderNumber);

        model.addAttribute("order", order);
        return "Customer/order_detail";
    }

}
