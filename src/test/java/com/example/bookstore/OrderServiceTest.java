package com.example.bookstore;

import com.example.bookstore.model.Book;
import com.example.bookstore.model.Order;
import com.example.bookstore.model.OrderStatus;
import com.example.bookstore.model.PaymentMethod;
import com.example.bookstore.model.PaymentStatus;
import com.example.bookstore.model.User;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.CartService;
import com.example.bookstore.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class OrderServiceTest {

    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserRepository users;
    @Autowired private BookRepository books;

    private User customer() {
        return users.findByEmail("user@shelflife.com").orElseThrow();
    }

    private Book inStockBook() {
        return books.findAll().stream().filter(b -> b.getStock() > 5).findFirst().orElseThrow();
    }

    @Test
    void placingAnOrderReducesStockAndEmptiesCart() {
        User user = customer();
        Book book = inStockBook();
        int before = book.getStock();

        cartService.add(user, book.getId(), 2);
        Order order = orderService.placeOrder(user, "12 Test Street, Hyderabad 500001", PaymentMethod.COD);

        assertThat(order.getTotal()).isEqualByComparingTo(book.getPrice().multiply(BigDecimal.valueOf(2)));
        assertThat(books.findById(book.getId()).orElseThrow().getStock()).isEqualTo(before - 2);
        assertThat(cartService.count(user)).isZero();
    }

    @Test
    void cancellingAnOrderPutsCopiesBack() {
        User user = customer();
        Book book = inStockBook();
        int before = book.getStock();

        cartService.add(user, book.getId(), 3);
        Order order = orderService.placeOrder(user, "12 Test Street, Hyderabad 500001", PaymentMethod.COD);
        orderService.cancelByCustomer(order.getId(), user);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(books.findById(book.getId()).orElseThrow().getStock()).isEqualTo(before);
    }

    @Test
    void outOfStockBooksCannotBeAddedToCart() {
        Book soldOut = books.findAll().stream().filter(b -> b.getStock() == 0).findFirst().orElseThrow();
        assertThatThrownBy(() -> cartService.add(customer(), soldOut.getId(), 1))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void emptyCartCannotBeCheckedOut() {
        assertThatThrownBy(() -> orderService.placeOrder(customer(), "12 Test Street, Hyderabad 500001", PaymentMethod.COD))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void cashOrderBecomesPaidWhenDelivered() {
        User user = customer();
        cartService.add(user, inStockBook().getId(), 1);
        Order order = orderService.placeOrder(user, "12 Test Street, Hyderabad 500001", PaymentMethod.COD);
        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PENDING);

        orderService.updateStatus(order.getId(), OrderStatus.DELIVERED);

        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
    }

    @Test
    void onlineOrderMustBePaidBeforeItShips() {
        User user = customer();
        cartService.add(user, inStockBook().getId(), 1);
        Order order = orderService.placeOrder(user, "12 Test Street, Hyderabad 500001", PaymentMethod.ONLINE);
        assertThat(order.isAwaitingOnlinePayment()).isTrue();

        assertThatThrownBy(() -> orderService.updateStatus(order.getId(), OrderStatus.SHIPPED))
                .isInstanceOf(IllegalStateException.class);

        orderService.markPaymentFailed(order.getId(), user);
        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.FAILED);

        orderService.markPaid(order.getId(), user, "TEST-UPI-ABC123");
        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.PAID);
        assertThat(order.isAwaitingOnlinePayment()).isFalse();

        orderService.updateStatus(order.getId(), OrderStatus.SHIPPED);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.SHIPPED);
    }

    @Test
    void cancellingAPaidOnlineOrderMarksARefund() {
        User user = customer();
        cartService.add(user, inStockBook().getId(), 1);
        Order order = orderService.placeOrder(user, "12 Test Street, Hyderabad 500001", PaymentMethod.ONLINE);
        orderService.markPaid(order.getId(), user, "TEST-CARD-ABC123");

        orderService.cancelByCustomer(order.getId(), user);

        assertThat(order.getPaymentStatus()).isEqualTo(PaymentStatus.REFUND_PENDING);
    }
}
