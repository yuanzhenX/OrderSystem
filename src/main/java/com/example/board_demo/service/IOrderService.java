package com.example.board_demo.service;

import com.example.board_demo.dto.CartItem;
import com.example.board_demo.entity.Order;
import com.example.board_demo.enums.OrderStatus;
import com.example.board_demo.enums.OrderType;

import java.util.List;

/**
 * 订单服务接口，定义订单全生命周期管理能力。
 */
public interface IOrderService {

    /** 创建空订单对象（绑定当前用户） */
    Order createOrder(OrderType orderType);

    /** 填充订单详情并持久化 */
    Order fillOrder(Order order, List<CartItem> cartItems, double totalPrice);

    /** 获取当前用户的订单历史 */
    List<Order> getOrderHistory();

    /** 根据订单号查询订单 */
    Order getOrderByNumber(String orderNumber);

    /** 根据 ID 查询订单 */
    Order getOrderById(Long orderId);

    /** 获取商家所有订单 */
    List<Order> getMerchantOrders();

    /** 获取商家待处理订单（PREPARING 状态） */
    List<Order> getPendingOrders();

    /** 获取商家历史订单（非 PREPARING 状态） */
    List<Order> getHistoryOrders();

    /** 统计指定状态的订单数 */
    long countOrdersByMerchantIdAndStatus(OrderStatus status);

    /** 根据 ID 关联 Customer 查询订单 */
    Order getOrderByIdWithCustomer(Long id);

    /** 更新订单状态（带状态机校验） */
    void updateOrderStatus(Long orderId, OrderStatus newStatus);

    /** 分配配送员并推进订单状态 */
    void assignDeliveryPerson(Long orderId, Long deliveryPersonId);
}
