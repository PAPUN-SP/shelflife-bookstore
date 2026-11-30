package com.example.bookstore.repository;

import com.example.bookstore.model.Book;
import com.example.bookstore.model.CartItem;
import com.example.bookstore.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    List<CartItem> findByUserOrderByIdAsc(User user);

    Optional<CartItem> findByUserAndBook(User user, Book book);

    Optional<CartItem> findByIdAndUser(Long id, User user);

    void deleteByUser(User user);

    @Query("select coalesce(sum(c.quantity), 0) from CartItem c where c.user = :user")
    long countCopies(@Param("user") User user);
}
