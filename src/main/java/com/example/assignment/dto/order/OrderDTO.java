package com.example.assignment.dto.order;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    private Long id;
    private Long userId;
    private String userName;
    private Double totalAmount;
    private String paymentStatus;
    private String orderStatus;
    private LocalDateTime orderDate;
    private List<OrderItemDTO> items;
}
