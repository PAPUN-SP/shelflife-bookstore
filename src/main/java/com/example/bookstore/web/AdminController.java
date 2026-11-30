package com.example.bookstore.web;

import com.example.bookstore.dto.BookForm;
import com.example.bookstore.model.OrderStatus;
import com.example.bookstore.service.BookService;
import com.example.bookstore.service.OrderService;
import com.example.bookstore.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Everything under /admin requires the ADMIN role (see SecurityConfig). */
@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final BookService bookService;
    private final OrderService orderService;
    private final UserService userService;

    // ---- dashboard ----
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("bookCount", bookService.count());
        model.addAttribute("userCount", userService.count());
        model.addAttribute("orderCount", orderService.count());
        model.addAttribute("revenue", orderService.revenue());
        model.addAttribute("lowStock", bookService.lowStock());
        model.addAttribute("recentOrders", orderService.recent());
        return "admin/dashboard";
    }

    // ---- books ----
    @GetMapping("/books")
    public String books(Model model) {
        model.addAttribute("books", bookService.all());
        return "admin/books";
    }

    @GetMapping("/books/new")
    public String newBook(Model model) {
        model.addAttribute("bookForm", new BookForm());
        model.addAttribute("categories", bookService.categories());
        return "admin/book-form";
    }

    @GetMapping("/books/{id}/edit")
    public String editBook(@PathVariable Long id, Model model) {
        model.addAttribute("bookForm", BookForm.from(bookService.get(id)));
        model.addAttribute("categories", bookService.categories());
        return "admin/book-form";
    }

    @PostMapping("/books")
    public String saveBook(@Valid BookForm bookForm, BindingResult result, Model model, RedirectAttributes ra) {
        if (result.hasErrors()) {
            model.addAttribute("categories", bookService.categories());
            return "admin/book-form";
        }
        boolean isNew = bookForm.getId() == null;
        bookService.save(bookForm);
        ra.addFlashAttribute("success", isNew ? "Book added." : "Book updated.");
        return "redirect:/admin/books";
    }

    @PostMapping("/books/{id}/delete")
    public String deleteBook(@PathVariable Long id, RedirectAttributes ra) {
        try {
            bookService.delete(id);
            ra.addFlashAttribute("success", "Book deleted.");
        } catch (DataIntegrityViolationException e) {
            ra.addFlashAttribute("error",
                    "This book is part of existing orders or carts, so it can't be deleted. Set its stock to 0 instead.");
        }
        return "redirect:/admin/books";
    }

    // ---- orders ----
    @GetMapping("/orders")
    public String orders(Model model) {
        model.addAttribute("orders", orderService.all());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable Long id, @RequestParam OrderStatus status, RedirectAttributes ra) {
        try {
            orderService.updateStatus(id, status);
            ra.addFlashAttribute("success", "Order #" + id + " is now " + status.name().toLowerCase() + ".");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/orders";
    }

    // ---- users ----
    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                             RedirectAttributes ra) {
        try {
            userService.toggleEnabled(id, principal.getUsername());
            ra.addFlashAttribute("success", "Account updated.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
