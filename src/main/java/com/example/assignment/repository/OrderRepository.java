package com.example.assignment.repository;

import com.example.assignment.entity.Order;
import com.example.assignment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUser(User user);

    Order findOrderByUserId(Long id);
    List<Order> findOrdersByUserId(Long id);
}
