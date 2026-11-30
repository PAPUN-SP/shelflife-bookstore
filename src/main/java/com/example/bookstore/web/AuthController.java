package com.example.bookstore.web;

import com.example.bookstore.dto.RegisterForm;
import com.example.bookstore.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid RegisterForm registerForm, BindingResult result, RedirectAttributes ra) {
        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("confirmPassword")
                && !registerForm.getPassword().equals(registerForm.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords don't match");
        }
        if (!result.hasFieldErrors("email") && userService.emailTaken(registerForm.getEmail())) {
            result.rejectValue("email", "taken", "An account with this email already exists");
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.register(registerForm);
        ra.addFlashAttribute("success", "Account created. Log in to start shopping.");
        return "redirect:/login";
    }
}
