package com.example.bookstore.service;

import com.example.bookstore.model.*;
import com.example.bookstore.repository.CartItemRepository;
import com.example.bookstore.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orders;
    private final CartItemRepository cart;

    /** Turns the user's cart into an order, reduces stock, and empties the cart. */
    public Order placeOrder(User user, String address, PaymentMethod method) {
        List<CartItem> items = cart.findByUserOrderByIdAsc(user);
        if (items.isEmpty()) {
            throw new IllegalStateException("Your cart is empty.");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(address.trim());
        order.setPaymentMethod(method == null ? PaymentMethod.COD : method);
        order.setPaymentStatus(PaymentStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : items) {
            Book book = ci.getBook();
            if (ci.getQuantity() > book.getStock()) {
                throw new IllegalStateException(book.getStock() == 0
                        ? "\"" + book.getTitle() + "\" just went out of stock. Remove it from your cart to continue."
                        : "Only " + book.getStock() + " copies of \"" + book.getTitle() + "\" are left. Lower the quantity to continue.");
            }
            book.setStock(book.getStock() - ci.getQuantity());

            OrderItem line = new OrderItem();
            line.setBook(book);
            line.setBookTitle(book.getTitle());
            line.setUnitPrice(book.getPrice());
            line.setQuantity(ci.getQuantity());
            order.addItem(line);

            total = total.add(line.getSubtotal());
        }
        order.setTotal(total);
        orders.save(order);
        cart.deleteByUser(user);
        return order;
    }

    @Transactional(readOnly = true)
    public List<Order> forUser(User user) {
        return orders.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public Order forUser(Long id, User user) {
        return orders.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    @Transactional(readOnly = true)
    public List<Order> all() {
        return orders.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Order> recent() {
        return orders.findTop5ByOrderByCreatedAtDesc();
    }

    public long count() {
        return orders.count();
    }

    public BigDecimal revenue() {
        BigDecimal sum = orders.sumRevenue();
        return sum == null ? BigDecimal.ZERO : sum;
    }

    /** Customers can cancel only while the order is still PLACED. */
    public void cancelByCustomer(Long id, User user) {
        Order order = forUser(id, user);
        if (order.getStatus() != OrderStatus.PLACED) {
            throw new IllegalStateException("This order has already been shipped and can't be cancelled.");
        }
        changeStatus(order, OrderStatus.CANCELLED);
    }

    public void updateStatus(Long id, OrderStatus status) {
        Order order = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        changeStatus(order, status);
    }

    /** Records a successful online payment for the customer's own order. */
    public void markPaid(Long id, User user, String reference) {
        Order order = forUser(id, user);
        if (!order.isAwaitingOnlinePayment()) {
            throw new IllegalStateException("This order doesn't need a payment right now.");
        }
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setPaymentReference(reference);
        order.setPaidAt(LocalDateTime.now());
    }

    public void markPaymentFailed(Long id, User user) {
        Order order = forUser(id, user);
        if (!order.isAwaitingOnlinePayment()) {
            throw new IllegalStateException("This order doesn't need a payment right now.");
        }
        order.setPaymentStatus(PaymentStatus.FAILED);
    }

    private void changeStatus(Order order, OrderStatus status) {
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Cancelled orders can't be changed.");
        }
        boolean unpaidOnline = order.getPaymentMethod() == PaymentMethod.ONLINE
                && order.getPaymentStatus() != PaymentStatus.PAID;
        if (unpaidOnline && (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED)) {
            throw new IllegalStateException("Order #" + order.getId()
                    + " is an online order that hasn't been paid yet, so it can't be shipped.");
        }
        if (status == OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                Book book = item.getBook();
                book.setStock(book.getStock() + item.getQuantity()); // put copies back on the shelf
            }
            if (order.getPaymentStatus() == PaymentStatus.PAID) {
                order.setPaymentStatus(PaymentStatus.REFUND_PENDING);
            }
        }
        if (status == OrderStatus.DELIVERED && order.getPaymentMethod() == PaymentMethod.COD) {
            order.setPaymentStatus(PaymentStatus.PAID); // cash collected on delivery
            order.setPaidAt(LocalDateTime.now());
        }
        order.setStatus(status);
    }
}
