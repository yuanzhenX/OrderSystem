package com.example.board_demo.repository;


import com.example.board_demo.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    @Modifying
    @Query("UPDATE Customer c SET c.address = :address WHERE c.user.id = :userId")
    void updateCustomerAddress(@Param("userId") Long userId, @Param("address") String address);}