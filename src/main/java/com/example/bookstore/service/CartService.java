package com.example.bookstore.service;

import com.example.bookstore.model.Book;
import com.example.bookstore.model.CartItem;
import com.example.bookstore.model.User;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CartItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {

    private final CartItemRepository cart;
    private final BookRepository books;

    @Transactional(readOnly = true)
    public List<CartItem> items(User user) {
        return cart.findByUserOrderByIdAsc(user);
    }

    @Transactional(readOnly = true)
    public long count(User user) {
        return cart.countCopies(user);
    }

    public BigDecimal total(List<CartItem> items) {
        return items.stream().map(CartItem::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void add(User user, Long bookId, int quantity) {
        Book book = books.findById(bookId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
        if (book.getStock() <= 0) {
            throw new IllegalStateException("\"" + book.getTitle() + "\" is out of stock.");
        }
        CartItem item = cart.findByUserAndBook(user, book).orElseGet(() -> {
            CartItem created = new CartItem();
            created.setUser(user);
            created.setBook(book);
            created.setQuantity(0);
            return created;
        });
        item.setQuantity(Math.min(item.getQuantity() + Math.max(quantity, 1), book.getStock()));
        cart.save(item);
    }

    public void updateQuantity(User user, Long itemId, int quantity) {
        CartItem item = cart.findByIdAndUser(itemId, user)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart item not found"));
        if (quantity <= 0) {
            cart.delete(item);
        } else {
            item.setQuantity(Math.min(quantity, Math.max(item.getBook().getStock(), 1)));
        }
    }

    public void remove(User user, Long itemId) {
        cart.findByIdAndUser(itemId, user).ifPresent(cart::delete);
    }
}
