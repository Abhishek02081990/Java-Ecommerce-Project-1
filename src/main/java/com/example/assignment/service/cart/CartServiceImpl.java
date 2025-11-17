package com.example.assignment.service.cart;

import com.example.assignment.entity.Cart;
import com.example.assignment.entity.CartItem;
import com.example.assignment.entity.Product;
import com.example.assignment.entity.User;
import com.example.assignment.exception.InvalidQuantityException;
import com.example.assignment.exception.ProductNotFoundException;
import com.example.assignment.repository.CartItemRepository;
import com.example.assignment.repository.CartRepository;
import com.example.assignment.repository.ProductRepository;
import com.example.assignment.repository.UserRepository;
import com.example.assignment.service.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Override
    public Cart getOrCreateNewEmptyCart() {
        return getOrCreateCart();
    }


    @Override
    public Cart addToCart(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product with ID " + productId + " not found"));

        if (quantity <= 0) throw new InvalidQuantityException("Quantity must be greater than 0");
        if (quantity > product.getStock())
            throw new InvalidQuantityException("Quantity exceeds available stock. Available: " + product.getStock());

        Cart cart = getOrCreateCart();

        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQty = item.getQuantity() + quantity;
            if (newQty > product.getStock())
                throw new InvalidQuantityException("Total quantity in cart exceeds stock. Available: " + product.getStock());
            item.setQuantity(newQty);
            cartItemRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .cart(cart)
                    .product(product)
                    .quantity(quantity)
                    .build();
            cart.getItems().add(newItem);
        }

        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    @Override
    public Cart updateCartItem(Long productId, Integer quantity) {
        User user = userService.getCurrentUser();
        Cart cart = getOrCreateCart();

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        if (quantity <= 0) throw new InvalidQuantityException("Quantity must be greater than 0");
        if (quantity > item.getProduct().getStock())
            throw new InvalidQuantityException("Quantity exceeds stock. Available: " + item.getProduct().getStock());

        item.setQuantity(quantity);
        cartItemRepository.save(item);

        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    @Override
    public Cart removeFromCart(Long productId) {
        Cart cart = getOrCreateCart();

        CartItem item = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);

        cart.getItems().remove(item);
        cartItemRepository.delete(item);

        recalculateTotal(cart);
        return cartRepository.save(cart);
    }

    @Override
    public Cart clearCart() {
        Cart cart = getCart();
        cartRepository.deleteById(cart.getId());
        return cart;
    }

    @Override
    public Cart saveCart(Cart cart) {
        return cartRepository.save(cart);
    }

    // ---------------------- helper methods ----------------------

    private Cart getOrCreateCart() {
        User user = userService.getCurrentUser();
        return cartRepository.findByUserId(user.getId())
                .orElseGet(() -> {
                    Cart newCart = Cart.builder()
                            .user(user)
                            .totalPrice(0.0)
                            .items(new ArrayList<>())
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    @Override
    public Cart getCart() {
        User user = userService.getCurrentUser();
        return cartRepository.findByUserId(user.getId()).orElseThrow(() -> new RuntimeException("No cart availavle"));

    }

    private void recalculateTotal(Cart cart) {
        double total = cart.getItems().stream()
                .mapToDouble(i -> i.getProduct().getPrice() * i.getQuantity())
                .sum();
        cart.setTotalPrice(total);
    }
}
