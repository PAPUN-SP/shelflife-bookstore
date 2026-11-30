package com.example.bookstore.web;

import com.example.bookstore.dto.CheckoutForm;
import com.example.bookstore.model.CartItem;
import com.example.bookstore.model.Order;
import com.example.bookstore.model.PaymentMethod;
import com.example.bookstore.model.User;
import com.example.bookstore.service.CartService;
import com.example.bookstore.service.OrderService;
import com.example.bookstore.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final UserService userService;

    @GetMapping("/checkout")
    public String checkout(@AuthenticationPrincipal UserDetails principal, Model model, RedirectAttributes ra) {
        List<CartItem> items = cartService.items(userService.getByEmail(principal.getUsername()));
        if (items.isEmpty()) {
            ra.addFlashAttribute("error", "Your cart is empty.");
            return "redirect:/cart";
        }
        fillCheckoutModel(model, items);
        model.addAttribute("checkoutForm", new CheckoutForm());
        return "checkout";
    }

    @PostMapping("/checkout")
    public String placeOrder(@Valid CheckoutForm checkoutForm, BindingResult result,
                             @AuthenticationPrincipal UserDetails principal,
                             Model model, RedirectAttributes ra) {
        User user = userService.getByEmail(principal.getUsername());
        if (result.hasErrors()) {
            fillCheckoutModel(model, cartService.items(user));
            return "checkout";
        }
        try {
            Order order = orderService.placeOrder(user, checkoutForm.getAddress(), checkoutForm.getPaymentMethod());
            if (order.getPaymentMethod() == PaymentMethod.ONLINE) {
                ra.addFlashAttribute("success", "Order #" + order.getId() + " created. Complete the payment to confirm it.");
                return "redirect:/payment/" + order.getId();
            }
            ra.addFlashAttribute("success", "Order #" + order.getId() + " placed. You'll pay when it arrives.");
            return "redirect:/orders/" + order.getId();
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }
    }

    @GetMapping("/orders")
    public String orders(@AuthenticationPrincipal UserDetails principal, Model model) {
        model.addAttribute("orders", orderService.forUser(userService.getByEmail(principal.getUsername())));
        return "orders";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal, Model model) {
        model.addAttribute("order", orderService.forUser(id, userService.getByEmail(principal.getUsername())));
        return "order-detail";
    }

    @PostMapping("/orders/{id}/cancel")
    public String cancel(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes ra) {
        try {
            orderService.cancelByCustomer(id, userService.getByEmail(principal.getUsername()));
            ra.addFlashAttribute("success", "Order #" + id + " cancelled.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    private void fillCheckoutModel(Model model, List<CartItem> items) {
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.total(items));
    }
}
