package com.example.board_demo.entity;


import com.example.board_demo.enums.DeliveryStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
@Table(name = "delivery_person")
public class DeliveryPerson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @MapsId
    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "online_status")
    @Enumerated(EnumType.STRING)
    private DeliveryStatus status;

    /** 累计接单数，对应 delivery_person.orders_taken 列 */
    @Column(name = "orders_taken", nullable = false, columnDefinition = "INT DEFAULT 0")
    private int ordersTaken = 0;
}

