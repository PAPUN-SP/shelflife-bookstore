package com.example.bookstore.repository;

import com.example.bookstore.model.Order;
import com.example.bookstore.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserOrderByCreatedAtDesc(User user);

    List<Order> findAllByOrderByCreatedAtDesc();

    List<Order> findTop5ByOrderByCreatedAtDesc();

    Optional<Order> findByIdAndUser(Long id, User user);

    @Query("select sum(o.total) from Order o where o.status <> com.example.bookstore.model.OrderStatus.CANCELLED")
    BigDecimal sumRevenue();
}
