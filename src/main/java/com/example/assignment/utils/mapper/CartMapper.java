package com.example.assignment.utils.mapper;





import com.example.assignment.dto.cart.CartItemRequestDTO;
import com.example.assignment.dto.cart.CartItemResponseDTO;
import com.example.assignment.dto.cart.CartRequestDTO;
import com.example.assignment.dto.cart.CartResponseDTO;
import com.example.assignment.entity.Cart;
import com.example.assignment.entity.CartItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CartMapper {


    public CartRequestDTO convertToCartRequestDTO(Cart cart) {
        List<CartItemRequestDTO> items = cart.getItems().stream()
                .map(this::convertToCartItemRequestDTO)
                .toList();

        return CartRequestDTO.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .userName(cart.getUser().getName())
                .totalPrice(cart.getTotalPrice())
                .items(items)
                .build();
    }

    public CartResponseDTO convertToCartResponseDTO(Cart cart) {
        List<CartItemResponseDTO> items = cart.getItems().stream()
                .map(this::convertToCartItemResponseDTO)
                .toList();

        return CartResponseDTO.builder()
                .id(cart.getId())
                .userId(cart.getUser().getId())
                .userName(cart.getUser().getName())
                .totalPrice(cart.getTotalPrice())
                .items(items)
                .build();
    }


    public CartItemRequestDTO convertToCartItemRequestDTO(CartItem item) {
        return CartItemRequestDTO.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .price(item.getProduct().getPrice())
                .build();
    }

    public CartItemResponseDTO convertToCartItemResponseDTO(CartItem item) {
        return CartItemResponseDTO.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .price(item.getProduct().getPrice())
                .build();
    }
}
