package com.example.board_demo.repository;


import com.example.board_demo.entity.User;
import com.example.board_demo.enums.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByAccount(String account);
    Optional<User> findByAccount(String account);

    // 添加根据角色查找用户的方法
    List<User> findByRole(UserRole role);
}