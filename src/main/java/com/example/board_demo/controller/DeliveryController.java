package com.example.board_demo.controller;

import com.example.board_demo.dto.validation.request.DeliveryRegisterForm;
import com.example.board_demo.dto.validation.request.LoginForm;
import com.example.board_demo.entity.DeliveryPerson;
import com.example.board_demo.entity.Order;
import com.example.board_demo.entity.User;
import com.example.board_demo.enums.DeliveryStatus;
import com.example.board_demo.enums.OrderStatus;
import com.example.board_demo.enums.UserRole;
import com.example.board_demo.repository.CustomerRepository;
import com.example.board_demo.repository.DeliveryPersonRepository;
import com.example.board_demo.repository.OrderRepository;
import com.example.board_demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/delivery")
public class DeliveryController {
    private static final Logger logger = LoggerFactory.getLogger(DeliveryController.class);

    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final DeliveryPersonRepository deliveryPersonRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DeliveryController(UserRepository userRepository,
                              CustomerRepository customerRepository,
                              DeliveryPersonRepository deliveryPersonRepository,
                              OrderRepository orderRepository,
                              PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.deliveryPersonRepository = deliveryPersonRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ========== 认证相关 ==========

    @GetMapping("/auth/login")
    public String showLoginPage(Model model) {
        if (!model.containsAttribute("loginForm")) {
            model.addAttribute("loginForm", new LoginForm());
        }
        return "Delivery/login";
    }

    @PostMapping("/auth/login")
    public String processLogin(
            @Valid @ModelAttribute("loginForm") LoginForm loginForm,
            BindingResult bindingResult,
            HttpServletRequest request,
            RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.loginForm", bindingResult);
            redirectAttributes.addFlashAttribute("loginForm", loginForm);
            return "redirect:/delivery/auth/login";
        }

        try {
            // 查找用户
            Optional<User> userOpt = userRepository.findByAccount(loginForm.getAccount());
            if (userOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "账号或密码错误");
                return "redirect:/delivery/auth/login";
            }

            User user = userOpt.get();

            // 验证角色
            if (user.getRole() != UserRole.DELIVERY) {
                redirectAttributes.addFlashAttribute("error", "该账号不是配送员账号");
                return "redirect:/delivery/auth/login";
            }

            // 验证密码
            if (!passwordEncoder.matches(loginForm.getPassword(), user.getPassword())) {
                redirectAttributes.addFlashAttribute("error", "账号或密码错误");
                return "redirect:/delivery/auth/login";
            }

            // 创建认证对象
            List<GrantedAuthority> authorities = List.of(
                    new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

            Authentication authentication = new UsernamePasswordAuthenticationToken(
                    user.getAccount(),
                    null,
                    authorities);

            // 设置安全上下文
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

            // 保存到会话
            HttpSession session = request.getSession(true);
            session.setAttribute("SPRING_SECURITY_CONTEXT", context);
            session.setAttribute("deliveryUser", user);

            return "redirect:/delivery/dashboard";

        } catch (Exception e) {
            logger.error("配送员登录失败", e);
            redirectAttributes.addFlashAttribute("error", "系统错误，请稍后再试");
            return "redirect:/delivery/auth/login";
        }
    }

    @GetMapping("/auth/register")
    public String showRegisterPage(Model model) {
        if (!model.containsAttribute("registerForm")) {
            model.addAttribute("registerForm", new DeliveryRegisterForm());
        }
        return "Delivery/register";
    }

    @PostMapping("/auth/register")
    public String processRegister(
            @Valid @ModelAttribute("registerForm") DeliveryRegisterForm registerForm,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {

        // 验证密码确认
        if (!registerForm.getPassword().equals(registerForm.getConfirmPassword())) {
            bindingResult.rejectValue("confirmPassword", "NotMatch", "两次输入的密码不一致");
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.registerForm", bindingResult);
            redirectAttributes.addFlashAttribute("registerForm", registerForm);
            return "redirect:/delivery/auth/register";
        }

        try {
            // 检查账号是否已存在
            if (userRepository.existsByAccount(registerForm.getAccount())) {
                redirectAttributes.addFlashAttribute("error", "账号已存在");
                redirectAttributes.addFlashAttribute("registerForm", registerForm);
                return "redirect:/delivery/auth/register";
            }

            // 创建用户
            User user = new User();
            user.setAccount(registerForm.getAccount());
            user.setUsername(registerForm.getName());
            user.setPassword(passwordEncoder.encode(registerForm.getPassword()));
            user.setPhone(registerForm.getPhone());
            user.setRole(UserRole.DELIVERY);
            user = userRepository.save(user);

            // 创建配送员信息
            DeliveryPerson deliveryPerson = new DeliveryPerson();
            deliveryPerson.setUser(user);
            deliveryPerson.setStatus(DeliveryStatus.OFFLINE);
            deliveryPersonRepository.save(deliveryPerson);

            redirectAttributes.addFlashAttribute("success", "注册成功！请登录");
            return "redirect:/delivery/auth/login";

        } catch (Exception e) {
            logger.error("配送员注册失败", e);
            redirectAttributes.addFlashAttribute("error", "系统错误，请稍后再试");
            redirectAttributes.addFlashAttribute("registerForm", registerForm);
            return "redirect:/delivery/auth/register";
        }
    }

    @GetMapping("/auth/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        return "redirect:/delivery/auth/login";
    }

    // ========== Dashboard ==========

    @GetMapping("/dashboard")
    public String dashboard(Model model, HttpServletRequest request) {
        // 获取当前配送员
        User deliveryUser = (User) request.getSession().getAttribute("deliveryUser");
        if (deliveryUser == null) {
            return "redirect:/delivery/auth/login";
        }

        // 获取配送员信息（使用JOIN FETCH避免懒加载问题）
        DeliveryPerson deliveryPerson = deliveryPersonRepository.findByUserIdWithUser(deliveryUser.getId())
                .orElse(null);

        if (deliveryPerson == null) {
            return "redirect:/delivery/auth/login";
        }

        model.addAttribute("deliveryPerson", deliveryPerson);

        // 查询可抢订单（READY_FOR_PICKUP 状态且是 DELIVERY 类型）
        List<Order> availableOrdersList = orderRepository.findByOrderStatusWithCustomer(OrderStatus.READY_FOR_PICKUP)
                .stream()
                .filter(o -> o.getOrderType() == com.example.board_demo.enums.OrderType.DELIVERY)
                .filter(o -> o.getDeliveryPerson() == null)
                .toList();
        model.addAttribute("availableOrdersList", availableOrdersList);
        model.addAttribute("availableOrders", availableOrdersList.size());

        // 查询我的配送中订单（DELIVERING 状态且是我的订单）
        List<Order> myDeliveryOrders = orderRepository.findAllWithCustomer()
                .stream()
                .filter(o -> o.getStatus() == OrderStatus.DELIVERING)
                .filter(o -> o.getDeliveryPerson() != null && o.getDeliveryPerson().getId().equals(deliveryUser.getId()))
                .toList();
        model.addAttribute("myDeliveryOrders", myDeliveryOrders);
        model.addAttribute("myDeliveryCount", myDeliveryOrders.size());

        // 查询已完成配送订单
        List<Order> completedOrders = orderRepository.findAllWithCustomer()
                .stream()
                .filter(o -> o.getStatus() == OrderStatus.COMPLETED)
                .filter(o -> o.getDeliveryPerson() != null && o.getDeliveryPerson().getId().equals(deliveryUser.getId()))
                .toList();
        model.addAttribute("historyOrders", completedOrders);
        model.addAttribute("completedCount", completedOrders.size());

        return "Delivery/dashboard";
    }

    // ========== 订单详情 ==========

    @GetMapping("/order/detail/{id}")
    public String orderDetail(@PathVariable Long id, Model model, HttpServletRequest request) {
        User deliveryUser = (User) request.getSession().getAttribute("deliveryUser");
        if (deliveryUser == null) {
            return "redirect:/delivery/auth/login";
        }

        Optional<Order> orderOpt = orderRepository.findByIdWithCustomer(id);
        if (orderOpt.isEmpty()) {
            model.addAttribute("error", "订单不存在");
            return "redirect:/delivery/dashboard";
        }

        Order order = orderOpt.get();
        model.addAttribute("order", order);

        return "Delivery/order_detail";
    }

    // ========== 接单 ==========

    @PostMapping("/order/accept/{id}")
    public String acceptOrder(@PathVariable Long id, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        User deliveryUser = (User) request.getSession().getAttribute("deliveryUser");
        if (deliveryUser == null) {
            return "redirect:/delivery/auth/login";
        }

        try {
            // 获取配送员信息
            DeliveryPerson deliveryPerson = deliveryPersonRepository.findById(deliveryUser.getId())
                    .orElse(null);
            if (deliveryPerson == null) {
                redirectAttributes.addFlashAttribute("error", "配送员信息不存在");
                return "redirect:/delivery/dashboard";
            }

            Optional<Order> orderOpt = orderRepository.findById(id);
            if (orderOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "订单不存在");
                return "redirect:/delivery/dashboard";
            }

            Order order = orderOpt.get();

            // 检查订单状态
            if (order.getStatus() != OrderStatus.READY_FOR_PICKUP) {
                redirectAttributes.addFlashAttribute("error", "该订单已被接走或状态不可接单");
                return "redirect:/delivery/dashboard";
            }

            // 检查是否已被接单
            if (order.getDeliveryPerson() != null) {
                redirectAttributes.addFlashAttribute("error", "该订单已被其他配送员接单");
                return "redirect:/delivery/dashboard";
            }

            // 接单
            order.setDeliveryPerson(deliveryUser);
            order.setStatus(OrderStatus.DELIVERING);
            orderRepository.save(order);

            // 更新配送员接单数
            deliveryPersonRepository.incrementOrdersTaken(deliveryPerson.getId());

            redirectAttributes.addFlashAttribute("success", "接单成功！请尽快配送");

        } catch (Exception e) {
            logger.error("接单失败", e);
            redirectAttributes.addFlashAttribute("error", "接单失败，请稍后再试");
        }

        return "redirect:/delivery/dashboard";
    }

    // ========== 完成配送 ==========

    @PostMapping("/order/complete/{id}")
    public String completeOrder(@PathVariable Long id, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        User deliveryUser = (User) request.getSession().getAttribute("deliveryUser");
        if (deliveryUser == null) {
            return "redirect:/delivery/auth/login";
        }

        try {
            Optional<Order> orderOpt = orderRepository.findById(id);
            if (orderOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "订单不存在");
                return "redirect:/delivery/dashboard";
            }

            Order order = orderOpt.get();

            // 检查是否是自己的订单
            if (order.getDeliveryPerson() == null || !order.getDeliveryPerson().getId().equals(deliveryUser.getId())) {
                redirectAttributes.addFlashAttribute("error", "这不是您的配送订单");
                return "redirect:/delivery/dashboard";
            }

            // 检查订单状态
            if (order.getStatus() != OrderStatus.DELIVERING) {
                redirectAttributes.addFlashAttribute("error", "订单状态不正确，无法完成");
                return "redirect:/delivery/dashboard";
            }

            // 完成配送
            order.setStatus(OrderStatus.COMPLETED);
            orderRepository.save(order);

            redirectAttributes.addFlashAttribute("success", "配送完成！干得漂亮！");

        } catch (Exception e) {
            logger.error("完成配送失败", e);
            redirectAttributes.addFlashAttribute("error", "操作失败，请稍后再试");
        }

        return "redirect:/delivery/dashboard";
    }
}
