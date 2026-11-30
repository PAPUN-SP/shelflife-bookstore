package com.example.bookstore.web;

import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Puts the signed-in user and cart size on every page so the header can show them. */
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalModelAttributes {

    private final UserRepository users;
    private final CartService cartService;

    @ModelAttribute
    public void addGlobals(Model model, Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return;
        }
        users.findByEmail(auth.getName()).ifPresent(user -> {
            model.addAttribute("currentUser", user);
            model.addAttribute("initials", initials(user.getFullName()));
            model.addAttribute("cartCount", cartService.count(user));
        });
    }

    /** "Soumendra Dibyajyoti" becomes "SD"; a single name gives one letter. */
    private static String initials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "?";
        }
        String[] parts = fullName.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[parts.length - 1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }
}
