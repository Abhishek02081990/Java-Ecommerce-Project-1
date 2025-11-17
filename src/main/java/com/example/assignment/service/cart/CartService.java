package com.example.assignment.service.cart;

import com.example.assignment.entity.Cart;

public interface CartService {

    Cart getOrCreateNewEmptyCart();
    Cart getCart();



    Cart addToCart(Long productId, Integer quantity);

    Cart updateCartItem(Long productId, Integer quantity);

    Cart removeFromCart(Long productId);

    Cart clearCart();

    Cart saveCart(Cart cart);
}
