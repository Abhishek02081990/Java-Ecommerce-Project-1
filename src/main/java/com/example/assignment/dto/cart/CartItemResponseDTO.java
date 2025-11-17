package com.example.assignment.dto.cart;

import lombok.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartItemResponseDTO implements Serializable {

    private Long id;

    private Long productId;

    private String productName;

    private Integer quantity;

    private Double price;
}
