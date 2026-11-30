package com.example.bookstore.dto;

import com.example.bookstore.model.Book;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
public class BookForm {

    private Long id;

    @NotBlank(message = "Enter a title")
    @Size(max = 200)
    private String title;

    @NotBlank(message = "Enter an author")
    @Size(max = 200)
    private String author;

    @Size(max = 2000, message = "Keep the description under 2000 characters")
    private String description;

    @NotNull(message = "Enter a price")
    @DecimalMin(value = "0.01", message = "Price must be above zero")
    @Digits(integer = 8, fraction = 2, message = "Use at most 2 decimal places")
    private BigDecimal price;

    @NotNull(message = "Enter the stock")
    @Min(value = 0, message = "Stock can't be negative")
    private Integer stock = 10;

    @NotNull(message = "Choose a category")
    private Long categoryId;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Pick a valid colour")
    private String coverColor = "#172036";

    public static BookForm from(Book b) {
        BookForm f = new BookForm();
        f.setId(b.getId());
        f.setTitle(b.getTitle());
        f.setAuthor(b.getAuthor());
        f.setDescription(b.getDescription());
        f.setPrice(b.getPrice());
        f.setStock(b.getStock());
        f.setCategoryId(b.getCategory() != null ? b.getCategory().getId() : null);
        f.setCoverColor(b.getCoverColor());
        return f;
    }
}
