package com.example.assignment.service.order;

import com.example.assignment.entity.*;
import com.example.assignment.exception.InsufficientStockException;
import com.example.assignment.repository.OrderRepository;
import com.example.assignment.service.email.EmailService;
import com.example.assignment.service.product.ProductService;
import com.example.assignment.service.user.UserService;
import com.example.assignment.service.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserService userService;
    private final ProductService productService;
    private final EmailService emailService;

    @Override
    public Order checkout() {
        User user = userService.getCurrentUser();
        Cart cart = cartService.getOrCreateNewEmptyCart();

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }


        for (CartItem item : cart.getItems()) {
            int currentProductQuantity = productService.findById(item.getProduct().getId()).getStock();
            if (item.getQuantity() > currentProductQuantity) {
                throw new InsufficientStockException("Insufficient stock for product: " + item.getProduct().getName());
            }
        }


        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .paymentStatus(Order.PaymentStatus.WAITING)
                .orderStatus(Order.OrderStatus.QUEUED)
                .totalAmount(cart.getTotalPrice())
                .build();


        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.getItems()) {
            Product product = cartItem.getProduct();

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantity(cartItem.getQuantity())
                    .price(product.getPrice())
                    .build();

            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        orderRepository.save(order);


        cart.getItems().clear();
        cart.setTotalPrice(0.0);
        cartService.saveCart(cart);

        return order;
    }


    @Override
    public List<Order> getOrdersForCurrentUser() {
        User user = userService.getCurrentUser();
        return orderRepository.findOrdersByUserId(user.getId());
    }

    @Override
    public Order getOrderById(Long orderId) {
        User user = userService.getCurrentUser();
        Order order = orderRepository.findById(orderId).orElseThrow(() -> new IllegalArgumentException("Order not found with id " + orderId));


        if (!user.getRole().name().equals("ADMIN") && !order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("You are not allowed to access this order");
        }

        return order;
    }


    @Override
    public Order updateOrderPaymentStatus(Long orderId, Order.PaymentStatus newPaymentStatus) {
        User user = userService.getCurrentUser();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!user.getRole().equals(User.Role.ADMIN) && !order.getUser().getId().equals(user.getId())) {
            throw new AccessDeniedException("Access denied to update this order");
        }

        if (order.getOrderStatus() != Order.OrderStatus.QUEUED) {
            throw new RuntimeException("Order already processed");
        }


        if (newPaymentStatus == Order.PaymentStatus.SUCCESS) {
            order.setPaymentStatus(Order.PaymentStatus.SUCCESS);
            order.setOrderStatus(Order.OrderStatus.PLACED);

            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                int newStock = product.getStock() - item.getQuantity();
                product.setStock(newStock);
                productService.save(product);
            }


            sendOrderStatusEmail(order, "Your order has been placed successfully!");

        } else if (newPaymentStatus == Order.PaymentStatus.FAILED) {
            order.setPaymentStatus(Order.PaymentStatus.FAILED);
            order.setOrderStatus(Order.OrderStatus.CANCELLED);


            sendOrderStatusEmail(order, "Your order payment failed and has been cancelled.");
        } else {
            throw new RuntimeException("Invalid payment status");
        }

        return orderRepository.save(order);
    }

    private void sendOrderStatusEmail(Order order, String message) {
        String subject = "Order Update - Order #" + order.getId();
        String body = "Hi " + order.getUser().getName() + ",\n\n" + message +
                "\n\nOrder Status: " + order.getOrderStatus() +
                "\nPayment Status: " + order.getPaymentStatus() +
                "\n\nThank you for shopping with us!";
        emailService.sendEmail(order.getUser().getEmail(), subject, body);
    }



}
