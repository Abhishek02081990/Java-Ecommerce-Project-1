package com.example.assignment.cart;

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
import com.example.assignment.service.cart.CartServiceImpl;
import com.example.assignment.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private CartServiceImpl cartService;

    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .build();

        product = Product.builder()
                .id(101L)
                .name("Laptop")
                .price(1000.0)
                .stock(10)
                .build();

        cart = Cart.builder()
                .id(1L)
                .user(user)
                .totalPrice(0.0)
                .items(new ArrayList<>())
                .build();
    }

    // ---------- TESTS -------------

    @Test
    void testGetOrCreateNewEmptyCart_CreatesNewIfMissing() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart result = cartService.getOrCreateNewEmptyCart();

        assertThat(result).isNotNull();
        assertThat(result.getUser().getId()).isEqualTo(1L);
        verify(cartRepository).save(any(Cart.class));
    }

    @Test
    void testAddToCart_NewItemSuccess() {
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(userService.getCurrentUser()).thenReturn(user);

        Cart result = cartService.addToCart(product.getId(), 2);

        assertThat(result).isNotNull();
        assertThat(result.getItems()).hasSize(1);
        assertThat(result.getTotalPrice()).isEqualTo(2000.0);
        verify(cartRepository, atLeastOnce()).save(cart);
    }

    @Test
    void testAddToCart_ProductNotFound() {
        when(productRepository.findById(product.getId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addToCart(product.getId(), 2))
                .isInstanceOf(ProductNotFoundException.class)
                .hasMessageContaining("not found");
    }

    @Test
    void testAddToCart_QuantityExceedsStock() {
        when(productRepository.findById(product.getId())).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> cartService.addToCart(product.getId(), 50))
                .isInstanceOf(InvalidQuantityException.class)
                .hasMessageContaining("exceeds");
    }

    @Test
    void testUpdateCartItem_Success() {
        CartItem cartItem = CartItem.builder()
                .id(1L)
                .cart(cart)
                .product(product)
                .quantity(2)
                .build();

        cart.getItems().add(cartItem);

        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId()))
                .thenReturn(cartItem);
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart result = cartService.updateCartItem(product.getId(), 3);

        assertThat(result).isNotNull();
        assertThat(cartItem.getQuantity()).isEqualTo(3);
        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void testUpdateCartItem_QuantityExceedsStock() {
        CartItem cartItem = CartItem.builder()
                .id(1L)
                .cart(cart)
                .product(product)
                .quantity(2)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId()))
                .thenReturn(cartItem);

        assertThatThrownBy(() -> cartService.updateCartItem(product.getId(), 20))
                .isInstanceOf(InvalidQuantityException.class)
                .hasMessageContaining("exceeds");
    }

    @Test
    void testRemoveFromCart_Success() {
        CartItem cartItem = CartItem.builder()
                .id(1L)
                .cart(cart)
                .product(product)
                .quantity(2)
                .build();
        cart.getItems().add(cartItem);
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId()))
                .thenReturn(cartItem);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart result = cartService.removeFromCart(product.getId());

        assertThat(result).isNotNull();
        assertThat(result.getItems()).isEmpty();
        verify(cartItemRepository).delete(cartItem);
    }

    @Test
    void testClearCart() {
        CartItem cartItem = CartItem.builder()
                .id(1L)
                .cart(cart)
                .product(product)
                .quantity(2)
                .build();
        cart.getItems().add(cartItem);
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartRepository.findByUserId(user.getId())).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(cart.getId(), product.getId()))
                .thenReturn(cartItem);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);

        Cart oldCart = cartService.clearCart();

        assertThat(oldCart).isNotNull();
        assertThat(oldCart.getItems()).contains(cartItem);
    }

}
