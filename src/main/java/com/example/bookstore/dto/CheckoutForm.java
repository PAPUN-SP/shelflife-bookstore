package com.example.bookstore.dto;

import com.example.bookstore.model.PaymentMethod;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CheckoutForm {

    @NotBlank(message = "Enter a delivery address")
    @Size(max = 500, message = "Keep the address under 500 characters")
    private String address;

    @NotNull(message = "Choose how you want to pay")
    private PaymentMethod paymentMethod = PaymentMethod.COD;
}
