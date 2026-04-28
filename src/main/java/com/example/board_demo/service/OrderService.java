package com.example.board_demo.service;


import com.example.board_demo.dto.CartItem;
import com.example.board_demo.entity.*;
import com.example.board_demo.enums.OrderStatus;
import com.example.board_demo.enums.OrderType;
import com.example.board_demo.enums.UserRole;
import com.example.board_demo.exception.InvalidOrderStatusException;
import com.example.board_demo.exception.InvalidOrderTypeException;
import com.example.board_demo.exception.OrderNotFoundException;
import com.example.board_demo.exception.UserNotFoundException;
import com.example.board_demo.repository.DeliveryPersonRepository;
import com.example.board_demo.repository.OrderRepository;
import com.example.board_demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;


@Service
public class OrderService implements IOrderService {
    private final OrderRepository orderRepository;
    private final AuthService authService;
    private final UserRepository userRepository;
    private final DeliveryPersonRepository deliveryPersonRepository;

    @Autowired
    public OrderService(OrderRepository orderRepository, AuthService authService,
                        UserRepository userRepository,
                        DeliveryPersonRepository deliveryPersonRepository) {
        this.orderRepository = orderRepository;
        this.authService = authService;
        this.userRepository = userRepository;
        this.deliveryPersonRepository = deliveryPersonRepository;
    }

    //创建订单对象
    public Order createOrder(OrderType orderType) {
        // 获取当前登录用户的account
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String account = auth.getName();
        // 获取完整用户信息
        Customer customer = authService.getCustomerByAccount(account);
        Order order = new Order();   //创建订单对象
        order.setCustomer(customer);
        order.setOrderType(orderType);   //设置订单类型
        return order;
    }

    // 生成唯一订单号
    private String generateOrderNumber() {
        return "ORD" + System.currentTimeMillis() + new Random().nextInt(1000);
    }

    // 补充订单
    public Order fillOrder(Order order, List<CartItem> cartItems, double totalPrice) {
        order.setOrderNumber(generateOrderNumber());   //设置订单的订单号
        order.setCreateTime(new Date());   //设置订单的下单时间
        order.setTotalPrice(totalPrice);   //设置订单总价
        order.setStatus(OrderStatus.PREPARING);   //设置订单状态为"制作中"

        // 转换购物车条目为订单项（不再依赖 Food.quantity 字段，避免副作用）
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            // 仅通过 ID 关联 Food，避免加载整个实体
            Food foodRef = new Food();
            foodRef.setId(cartItem.getFoodId());
            item.setFood(foodRef);
            item.setQuantity(cartItem.getQuantity());
            item.setSubtotal(cartItem.getSubtotal());
            orderItems.add(item);
        }
        order.setOrderItems(orderItems);   //加入订单项

        orderRepository.save(order);

        return order;
    }

    // 获取该用户所有订单信息
    public List<Order> getOrderHistory() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();   //通过SecurityContextHolder获取当前认证的用户信息，提取用户名
        Customer customer = authService.getCustomerByAccount(username);   // 获取当前用户信息
        return orderRepository.findByCustomerId(customer.getId());   //通过用户id找到订单
    }

    // 根据订单号查询订单
    public Order getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    public Order getOrderById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("订单不存在"));
    }


    // 获取商家的所有订单
    public List<Order> getMerchantOrders() {
        List<Order> orders = orderRepository.findAllWithCustomer();
        return orders != null ? orders : Collections.emptyList();
    }

    // 获取商家的待处理订单
    public List<Order> getPendingOrders() {
        List<Order> orders = orderRepository.findByOrderStatusWithCustomer(OrderStatus.PREPARING);
        return orders != null ? orders : Collections.emptyList();
    }

    // 获取商家的历史订单
    public List<Order> getHistoryOrders() {
        List<Order> orders = orderRepository.findByOrderStatusNotWithCustomer(OrderStatus.PREPARING);
        return orders != null ? orders : Collections.emptyList();
    }

    public long countOrdersByMerchantIdAndStatus(OrderStatus status) {
        return orderRepository.countOrderByStatus(status);
    }

    public Order getOrderByIdWithCustomer(Long id) {
        return orderRepository.findByIdWithCustomer(id)
                .orElseThrow(() -> new OrderNotFoundException("订单不存在"));
    }

    // 更新门店自取订单状态
    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus newStatus) {
        Order order = getOrderById(orderId);
        if (!isValidStatusTransition(order.getStatus(), newStatus)) {
            throw new InvalidOrderStatusException("不允许的状态转换: " +
                    order.getStatus() + " -> " + newStatus);
        }
        if (newStatus == OrderStatus.PREPARING && order.getOrderType() == OrderType.PICKUP) {
            order.setStatus(OrderStatus.READY_FOR_PICKUP);
        } else {
            order.setStatus(newStatus);
        }
        orderRepository.save(order);
    }

    // 验证状态转换合法性
    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {
        return switch (current) {
            case PREPARING -> next == OrderStatus.PREPARING || next == OrderStatus.CANCELLED;
            case READY_FOR_PICKUP -> next == OrderStatus.DELIVERING || next == OrderStatus.CANCELLED;
            case DELIVERING -> next == OrderStatus.COMPLETED || next == OrderStatus.CANCELLED;
            default -> false;
        };
    }

    // 分配配送员（修改：参数类型从 String 改为 Long）
    @Transactional
    public void assignDeliveryPerson(Long orderId, Long deliveryPersonId) {
        Order order = getOrderById(orderId);
        if (order.getOrderType() != OrderType.DELIVERY) {
            throw new InvalidOrderTypeException("只有配送到家订单可以分配配送员");
        }
        User deliveryPerson = userRepository.findById(deliveryPersonId)
                .filter(u -> u.getRole() == UserRole.DELIVERY)
                .orElseThrow(() -> new UserNotFoundException("配送员不存在"));
        order.setDeliveryPerson(deliveryPerson);
        order.setStatus(OrderStatus.DELIVERING);
        // 获取当前时间
        LocalDateTime localDateTime = LocalDateTime.now();
        ZoneId zoneId = ZoneId.systemDefault();
        Date date = Date.from(localDateTime.atZone(zoneId).toInstant());
        order.setCreateTime(date);

        //更新配送员的orders_taken字段
        updateDeliveryPersonOrdersTaken(deliveryPersonId);
        orderRepository.save(order);
    }

    /**
     * 通过 JPA @Modifying 查询原子递增配送员接单数，替代原 JdbcTemplate 裸 SQL。
     */
    private void updateDeliveryPersonOrdersTaken(Long deliveryPersonId) {
        int rows = deliveryPersonRepository.incrementOrdersTaken(deliveryPersonId);
        if (rows == 0) {
            throw new IllegalStateException("未找到对应的配送员记录，id: " + deliveryPersonId);
        }
    }

}