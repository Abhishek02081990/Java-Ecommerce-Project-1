package com.example.assignment.order;

import com.example.assignment.entity.*;
import com.example.assignment.exception.InsufficientStockException;
import com.example.assignment.repository.OrderRepository;
import com.example.assignment.service.cart.CartService;
import com.example.assignment.service.order.OrderServiceImpl;
import com.example.assignment.service.product.ProductService;
import com.example.assignment.service.user.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.access.AccessDeniedException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private CartService cartService;
    @Mock private UserService userService;
    @Mock private ProductService productService;

    @InjectMocks private OrderServiceImpl orderService;

    private User user;
    private Product product;
    private CartItem cartItem;
    private Cart cart;
    private Order order;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        user = User.builder()
                .id(1L)
                .name("John")
                .role(User.Role.ADMIN)
                .build();

        product = Product.builder()
                .id(1L)
                .name("Laptop")
                .price(1000.0)
                .stock(5)
                .build();

        cartItem = CartItem.builder()
                .id(1L)
                .product(product)
                .quantity(2)
                .build();

        cart = Cart.builder()
                .id(1L)
                .user(user)
                .items(new ArrayList<>(List.of(cartItem)))
                .totalPrice(2000.0)
                .build();

        order = Order.builder()
                .id(1L)
                .user(user)
                .orderStatus(Order.OrderStatus.QUEUED)
                .paymentStatus(Order.PaymentStatus.WAITING)
                .items(List.of(OrderItem.builder().product(product).quantity(2).build()))
                .build();
    }

    // ---------------------- CHECKOUT TESTS ----------------------

    @Test
    void testCheckoutSuccess() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartService.getOrCreateNewEmptyCart()).thenReturn(cart);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(productService.findById(product.getId())).thenReturn(product);
        Order result = orderService.checkout();

        assertNotNull(result);
        assertEquals(Order.PaymentStatus.WAITING, result.getPaymentStatus());
        assertEquals(Order.OrderStatus.QUEUED, result.getOrderStatus());
        assertEquals(1, result.getItems().size());

        verify(orderRepository, times(1)).save(any(Order.class));
        verify(cartService).saveCart(cart);
        verify(productService, never()).save(any());
    }

    @Test
    void testCheckoutEmptyCartThrowsException() {
        cart.getItems().clear();
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartService.getOrCreateNewEmptyCart()).thenReturn(cart);

        assertThrows(RuntimeException.class, () -> orderService.checkout());
    }

    @Test
    void testCheckoutInsufficientStockThrowsException() {
        cartItem.setQuantity(10); // more than stock
        when(userService.getCurrentUser()).thenReturn(user);
        when(cartService.getOrCreateNewEmptyCart()).thenReturn(cart);
        when(productService.findById(product.getId())).thenReturn(product);
        assertThrows(InsufficientStockException.class, () -> orderService.checkout());
    }

    // ---------------------- ORDER FETCH TESTS ----------------------

    @Test
    void testGetOrdersForCurrentUser() {
        when(userService.getCurrentUser()).thenReturn(user);
        List<Order> orders = List.of(order);
        when(orderRepository.findOrdersByUserId(user.getId())).thenReturn(orders);

        List<Order> result = orderService.getOrdersForCurrentUser();

        assertEquals(1, result.size());
        assertSame(order, result.get(0));
    }

    @Test
    void testGetOrderByIdAllowedForAdmin() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Order result = orderService.getOrderById(1L);

        assertEquals(order, result);
    }

    @Test
    void testGetOrderByIdDeniedForCustomer() {
        User customer = User.builder().id(2L).role(User.Role.CUSTOMER).build();
        Order otherOrder = Order.builder().id(1L).user(user).build();

        when(userService.getCurrentUser()).thenReturn(customer);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(otherOrder));

        assertThrows(AccessDeniedException.class, () -> orderService.getOrderById(1L));
    }

    // ---------------------- PAYMENT STATUS TESTS ----------------------

    @Test
    void testUpdateOrderPaymentStatusSuccess_ReducesStock() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order updated = orderService.updateOrderPaymentStatus(1L, Order.PaymentStatus.SUCCESS);

        assertEquals(Order.PaymentStatus.SUCCESS, updated.getPaymentStatus());
        assertEquals(Order.OrderStatus.PLACED, updated.getOrderStatus());
        verify(productService, times(1)).save(argThat(p -> p.getStock() == 3));
        verify(orderRepository).save(order);
    }

    @Test
    void testUpdateOrderPaymentStatusFailed_NoStockChange() {
        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Order updated = orderService.updateOrderPaymentStatus(1L, Order.PaymentStatus.FAILED);

        assertEquals(Order.PaymentStatus.FAILED, updated.getPaymentStatus());
        assertEquals(Order.OrderStatus.CANCELLED, updated.getOrderStatus());
        verify(productService, never()).save(any()); // ✅ no stock change
        verify(orderRepository).save(order);
    }

    @Test
    void testUpdateOrderPaymentStatusInvalidStatusThrowsException() {
        Order processedOrder = Order.builder()
                .id(1L)
                .orderStatus(Order.OrderStatus.PLACED)
                .build();

        when(userService.getCurrentUser()).thenReturn(user);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(processedOrder));

        assertThrows(RuntimeException.class, () ->
                orderService.updateOrderPaymentStatus(1L, Order.PaymentStatus.SUCCESS));
    }

    @Test
    void testUpdateOrderPaymentStatusAccessDenied() {
        User customer = User.builder().id(2L).role(User.Role.CUSTOMER).build();
        when(userService.getCurrentUser()).thenReturn(customer);
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class, () ->
                orderService.updateOrderPaymentStatus(1L, Order.PaymentStatus.SUCCESS));
    }
}
