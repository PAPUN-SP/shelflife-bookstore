package com.example.bookstore.config;

import com.example.bookstore.model.Book;
import com.example.bookstore.model.Category;
import com.example.bookstore.model.Role;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CategoryRepository;
import com.example.bookstore.repository.UserRepository;
import com.example.bookstore.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/** Seeds an admin, a demo customer, categories and sample books on first start. */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository users;
    private final UserService userService;
    private final CategoryRepository categories;
    private final BookRepository books;

    @Value("${app.admin.email}")
    private String adminEmail;
    @Value("${app.admin.password}")
    private String adminPassword;
    @Value("${app.demo-user.email}")
    private String demoEmail;
    @Value("${app.demo-user.password}")
    private String demoPassword;

    @Override
    @Transactional
    public void run(String... args) {
        if (users.count() == 0) {
            userService.create("Store Admin", adminEmail, adminPassword, Role.ADMIN);
            userService.create("Demo Reader", demoEmail, demoPassword, Role.USER);
        }
        if (books.count() == 0) {
            seedBooks();
        }
    }

    private void seedBooks() {
        Category java = categories.save(new Category("Java"));
        Category backend = categories.save(new Category("Spring & Backend"));
        Category craft = categories.save(new Category("Software Craft"));
        Category data = categories.save(new Category("Databases"));
        Category algo = categories.save(new Category("Algorithms"));

        add("Effective Java", "Joshua Bloch", java, "599", 25, "#172036",
                "Practical rules for writing clear, correct and maintainable Java, from API design to generics and lambdas.");
        add("Core Java Volume I", "Cay S. Horstmann", java, "699", 18, "#0F4C5C",
                "A thorough tour of the language fundamentals, updated for modern Java releases.");
        add("Head First Java", "Kathy Sierra, Bert Bates", java, "549", 30, "#7C2D12",
                "A visual, hands-on introduction to Java that keeps beginners practising instead of just reading.");
        add("Java Concurrency in Practice", "Brian Goetz", java, "649", 12, "#1E3A8A",
                "How threads, locks and executors really behave, and how to build programs that stay correct under load.");
        add("Spring in Action", "Craig Walls", backend, "749", 20, "#14532D",
                "Build web applications with Spring and Spring Boot, from controllers and data access to security.");
        add("Building Microservices", "Sam Newman", backend, "799", 9, "#4C1D95",
                "Design, split and operate systems made of small services without losing your weekends.");
        add("Clean Code", "Robert C. Martin", craft, "499", 40, "#831843",
                "Habits for naming, structuring and testing code so the next reader can follow it.");
        add("The Pragmatic Programmer", "Andrew Hunt, David Thomas", craft, "599", 22, "#3F3F46",
                "Timeless advice on craft, tooling and taking responsibility for the software you ship.");
        add("Refactoring", "Martin Fowler", craft, "699", 4, "#0C4A6E",
                "A catalogue of small, safe changes that improve existing code without changing what it does.");
        add("Designing Data-Intensive Applications", "Martin Kleppmann", data, "899", 15, "#172036",
                "The ideas behind databases, streams and distributed systems, explained through real trade-offs.");
        add("High Performance MySQL", "Silvia Botros, Jeremy Tinley", data, "849", 3, "#064E3B",
                "Indexing, query tuning, replication and scaling advice for running MySQL in production.");
        add("Introduction to Algorithms", "Thomas H. Cormen et al.", algo, "999", 0, "#5B21B6",
                "The standard reference on algorithms and data structures, with proofs and exercises.");
    }

    private void add(String title, String author, Category category, String price, int stock,
                     String color, String description) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setCategory(category);
        b.setPrice(new BigDecimal(price));
        b.setStock(stock);
        b.setCoverColor(color);
        b.setDescription(description);
        books.save(b);
    }
}
