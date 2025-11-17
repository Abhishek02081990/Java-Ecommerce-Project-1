package com.example.assignment.service.order;

import com.example.assignment.entity.Order;
import com.example.assignment.entity.User;

import java.util.List;

public interface OrderService {

    Order checkout();

    List<Order> getOrdersForCurrentUser();

    Order getOrderById(Long orderId);

    Order updateOrderPaymentStatus(Long orderId, Order.PaymentStatus status);
}
