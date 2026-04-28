package com.example.board_demo.repository;


import com.example.board_demo.entity.Order;
import com.example.board_demo.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // 根据订单号查询订单
    Order findByOrderNumber(String orderNumber);

    // 根据客户ID查询订单列表（全量）
    List<Order> findByCustomerId(Long customerId);

    // 根据客户ID分页查询订单历史（数据量大时使用）
    Page<Order> findByCustomerId(Long customerId, Pageable pageable);

    long countOrderByStatus(OrderStatus status);

    @Query("SELECT o FROM Order o JOIN FETCH o.customer WHERE o.id = :id")
    Optional<Order> findByIdWithCustomer(@Param("id") Long id);

    @Query("SELECT o FROM Order o JOIN FETCH o.customer")
    List<Order> findAllWithCustomer();

    @Query("SELECT o FROM Order o JOIN FETCH o.customer WHERE o.status = :status")
    List<Order> findByOrderStatusWithCustomer(OrderStatus status);

    @Query("SELECT o FROM Order o JOIN FETCH o.customer WHERE o.status != :status")
    List<Order> findByOrderStatusNotWithCustomer(OrderStatus status);
}
