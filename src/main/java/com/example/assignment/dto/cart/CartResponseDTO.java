package com.example.assignment.dto.cart;


import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CartResponseDTO {

    private Long id;
    private Long userId;
    private String userName;
    private Double totalPrice;
    private List<CartItemResponseDTO> items;
}
