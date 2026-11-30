package com.example.bookstore.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterForm {

    @NotBlank(message = "Enter your name")
    @Size(max = 100)
    private String fullName;

    @NotBlank(message = "Enter your email")
    @Email(message = "Enter a valid email address")
    private String email;

    @NotNull(message = "Enter a password")
    @Size(min = 8, max = 72, message = "Use 8 to 72 characters")
    private String password;

    @NotBlank(message = "Re-enter your password")
    private String confirmPassword;
}
