package com.example.bookstore.web;

import com.example.bookstore.model.CartItem;
import com.example.bookstore.model.User;
import com.example.bookstore.service.CartService;
import com.example.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    @GetMapping
    public String view(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.getByEmail(principal.getUsername());
        List<CartItem> items = cartService.items(user);
        model.addAttribute("items", items);
        model.addAttribute("total", cartService.total(items));
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam Long bookId,
                      @RequestParam(defaultValue = "1") int quantity,
                      @AuthenticationPrincipal UserDetails principal,
                      RedirectAttributes ra) {
        try {
            cartService.add(userService.getByEmail(principal.getUsername()), bookId, quantity);
            ra.addFlashAttribute("success", "Added to your cart.");
        } catch (IllegalStateException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long itemId,
                         @RequestParam int quantity,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes ra) {
        cartService.updateQuantity(userService.getByEmail(principal.getUsername()), itemId, quantity);
        ra.addFlashAttribute("success", "Cart updated.");
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam Long itemId,
                         @AuthenticationPrincipal UserDetails principal,
                         RedirectAttributes ra) {
        cartService.remove(userService.getByEmail(principal.getUsername()), itemId);
        ra.addFlashAttribute("success", "Removed from your cart.");
        return "redirect:/cart";
    }
}
