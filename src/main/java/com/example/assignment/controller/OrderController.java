package com.example.assignment.controller;

import com.example.assignment.dto.order.OrderDTO;
import com.example.assignment.entity.Order;
import com.example.assignment.service.user.UserServiceImpl;
import com.example.assignment.service.order.OrderService;
import com.example.assignment.utils.ApiResponse;
import com.example.assignment.utils.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final OrderMapper orderMapper;
    private final UserServiceImpl userServiceImpl;

    @PostMapping("/checkout")
    public ResponseEntity<ApiResponse<OrderDTO>> checkout(@AuthenticationPrincipal UserDetails userDetails) {

        Order order = orderService.checkout();
        OrderDTO orderDTO = orderMapper.convertToDTO(order);

        return ResponseEntity.ok(new ApiResponse<>(true, "Order placed successfully", orderDTO));
    }


    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderDTO>>> getOrders() {
        List<Order> orders = orderService.getOrdersForCurrentUser();
        List<OrderDTO> orderDTOs = orders.stream()
                .map(orderMapper::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(new ApiResponse<>(true, "Orders retrieved", orderDTOs));
    }


    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OrderDTO>> getOrderById(@PathVariable Long id) {

        Order order = orderService.getOrderById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, "Order retrieved", orderMapper.convertToDTO(order)));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/payment/status")
    public ResponseEntity<ApiResponse<OrderDTO>> updateOrderPaymentStatus(@PathVariable Long id,
                                                                          @RequestParam Order.PaymentStatus status) {
        Order order = orderService.updateOrderPaymentStatus(id, status);
        return ResponseEntity.ok(new ApiResponse<>(true, "Order payment status updated", orderMapper.convertToDTO(order)));
    }
}
