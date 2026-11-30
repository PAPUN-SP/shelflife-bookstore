package com.example.bookstore.web;

import com.example.bookstore.model.Book;
import com.example.bookstore.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final BookService bookService;

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "") String q,
                       @RequestParam(required = false) Long category,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        String term = q.trim();
        Page<Book> books = bookService.search(term, category, page);

        // Query-string prefix that keeps search/category when moving between pages.
        UriComponentsBuilder qs = UriComponentsBuilder.newInstance();
        if (!term.isEmpty()) qs.queryParam("q", term);
        if (category != null) qs.queryParam("category", category);
        String built = qs.build().encode().getQuery();

        model.addAttribute("books", books);
        model.addAttribute("categories", bookService.categories());
        model.addAttribute("q", term);
        model.addAttribute("category", category);
        model.addAttribute("filterQuery", built == null ? "" : built + "&");
        model.addAttribute("showHero", term.isEmpty() && category == null && books.getNumber() == 0);
        model.addAttribute("featured", bookService.featured());
        return "index";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("book", bookService.get(id));
        return "book-detail";
    }
}
