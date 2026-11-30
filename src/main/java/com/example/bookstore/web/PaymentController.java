package com.example.bookstore.web;

import com.example.bookstore.model.Order;
import com.example.bookstore.model.User;
import com.example.bookstore.service.OrderService;
import com.example.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.UUID;

/**
 * TEST payment page: it marks the order as paid without moving any money.
 * Before taking real orders, replace this with a real gateway (for example Razorpay or Stripe)
 * and confirm payments on the server using the gateway's signature or webhook.
 */
@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private static final List<String> CHANNELS = List.of("UPI", "Card", "Net banking");

    private final OrderService orderService;
    private final UserService userService;

    @GetMapping("/{id}")
    public String page(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                       Model model, RedirectAttributes ra) {
        User user = userService.getByEmail(principal.getUsername());
        Order order = orderService.forUser(id, user);
        if (!order.isAwaitingOnlinePayment()) {
            ra.addFlashAttribute("error", "Order #" + id + " has nothing left to pay.");
            return "redirect:/orders/" + id;
        }
        model.addAttribute("order", order);
        model.addAttribute("channels", CHANNELS);
        return "payment";
    }

    @PostMapping("/{id}/pay")
    public String pay(@PathVariable Long id, @RequestParam(defaultValue = "UPI") String channel,
                      @AuthenticationPrincipal UserDetails principal, RedirectAttributes ra) {
        String code = switch (channel) {
            case "Card" -> "CARD";
            case "Net banking" -> "NETB";
            default -> "UPI";
        };
        String reference = "TEST-" + code + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        try {
            orderService.markPaid(id, userService.getByEmail(principal.getUsername()), reference);
            ra.addFlashAttribute("success", "Payment received. Order #" + id + " is confirmed.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }

    @PostMapping("/{id}/fail")
    public String fail(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal,
                       RedirectAttributes ra) {
        try {
            orderService.markPaymentFailed(id, userService.getByEmail(principal.getUsername()));
            ra.addFlashAttribute("error", "The payment didn't go through. You can try again with Pay now.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/orders/" + id;
    }
}
