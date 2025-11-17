package com.example.assignment.controller;


import com.example.assignment.dto.cart.CartResponseDTO;
import com.example.assignment.entity.Cart;
import com.example.assignment.service.cart.CartServiceImpl;
import com.example.assignment.utils.ApiResponse;
import com.example.assignment.utils.mapper.CartMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartMapper cartMapper;
    private final CartServiceImpl cartServiceImpl;

    public CartController(CartServiceImpl cartServiceImpl, CartMapper cartMapper) {
        this.cartServiceImpl = cartServiceImpl;
        this.cartMapper = cartMapper;
    }

    @PostMapping("/add/{productId}")
    public ResponseEntity<ApiResponse<CartResponseDTO>> addToCart(@PathVariable Long productId,
                                                                  @RequestParam(defaultValue = "1") Integer quantity) {

        Cart cart = cartServiceImpl.addToCart(productId, quantity);
        CartResponseDTO cartResponseDTO = cartMapper.convertToCartResponseDTO(cart);

        return ResponseEntity.ok(new ApiResponse<>(true, "Product added to cart", cartResponseDTO));
    }


    @PutMapping("/update/{productId}")
    public ResponseEntity<ApiResponse<CartResponseDTO>> updateCart(@PathVariable Long productId,
                                                                   @RequestParam Integer quantity) {

        Cart cart = cartServiceImpl.updateCartItem(productId, quantity);
        CartResponseDTO cartRequestDTO = cartMapper.convertToCartResponseDTO(cart);

        return ResponseEntity.ok(new ApiResponse<>(true, "Cart updated", cartRequestDTO));
    }

    @DeleteMapping("/remove/{productId}")
    public ResponseEntity<ApiResponse<CartResponseDTO>> removeFromCart(@PathVariable Long productId) {

        Cart cart = cartServiceImpl.removeFromCart(productId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Product removed from cart", cartMapper.convertToCartResponseDTO(cart)));
    }

    @GetMapping("/cart")
    public ResponseEntity<ApiResponse<CartResponseDTO>> getCart() {
        Cart cart = cartServiceImpl.getOrCreateNewEmptyCart();
        CartResponseDTO cartItemResponseDTO = cartMapper.convertToCartResponseDTO(cart);
        return ResponseEntity.ok(new ApiResponse<>(true, "Your Cart", cartItemResponseDTO));
    }

}
