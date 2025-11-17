package com.example.assignment.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private Double totalAmount;

    private LocalDateTime orderDate;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus; // SUCCESS, FAILED

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus; // PLACED, SHIPPED, DELIVERED, CANCELLED

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items;

    public enum PaymentStatus {
        WAITING,
        SUCCESS,
        FAILED
    }

    public enum OrderStatus {
        QUEUED,
        PLACED,
        SHIPPED,
        DELIVERED,
        CANCELLED
    }
}
