package com.example.board_demo.entity;

import com.example.board_demo.enums.OrderStatus;
import com.example.board_demo.enums.OrderType;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id; // 订单ID

    private String orderNumber; // 订单号
    private Date createTime; // 下单时间
    private double totalPrice; // 总价
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> orderItems; // 订单商品项
    @Enumerated(EnumType.STRING)
    private OrderStatus status; // 订单状态
    @Enumerated(EnumType.STRING)
    private OrderType orderType;   //订单类型

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "customer_id", referencedColumnName = "user_id")
    private Customer customer;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "delivery_person_id")
    private User deliveryPerson;

}

