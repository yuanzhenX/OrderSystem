package com.example.board_demo.repository;

import com.example.board_demo.entity.DeliveryPerson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DeliveryPersonRepository extends JpaRepository<DeliveryPerson, Long> {

    /**
     * 原子递增指定配送员的接单数。
     * 使用 @Modifying + JPQL，替代原 JdbcTemplate 裸 SQL，保持与 JPA 风格一致。
     */
    @Modifying
    @Query("UPDATE DeliveryPerson d SET d.ordersTaken = d.ordersTaken + 1 WHERE d.id = :id")
    int incrementOrdersTaken(@Param("id") Long id);

    /**
     * 通过用户ID查找配送员信息（包含用户信息，EAGER加载）
     */
    @Query("SELECT dp FROM DeliveryPerson dp JOIN FETCH dp.user WHERE dp.user.id = :userId")
    Optional<DeliveryPerson> findByUserIdWithUser(@Param("userId") Long userId);
}
