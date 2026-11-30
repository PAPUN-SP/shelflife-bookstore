package com.example.bookstore.service;

import com.example.bookstore.dto.BookForm;
import com.example.bookstore.model.Book;
import com.example.bookstore.model.Category;
import com.example.bookstore.repository.BookRepository;
import com.example.bookstore.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookService {

    public static final int PAGE_SIZE = 8;
    public static final int LOW_STOCK_LIMIT = 5;

    private final BookRepository books;
    private final CategoryRepository categories;

    @Transactional(readOnly = true)
    public Page<Book> search(String q, Long categoryId, int page) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("title"));
        String term = q == null ? "" : q.trim();
        return categoryId == null
                ? books.search(term, pageable)
                : books.searchInCategory(term, categoryId, pageable);
    }

    @Transactional(readOnly = true)
    public Book get(Long id) {
        return books.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    @Transactional(readOnly = true)
    public List<Book> all() {
        return books.findAll(Sort.by("title"));
    }

    @Transactional(readOnly = true)
    public List<Book> featured() {
        return books.findTop3ByStockGreaterThanOrderByIdAsc(0);
    }

    @Transactional(readOnly = true)
    public List<Book> lowStock() {
        return books.findTop6ByStockLessThanEqualOrderByStockAscTitleAsc(LOW_STOCK_LIMIT);
    }

    @Transactional(readOnly = true)
    public List<Category> categories() {
        return categories.findAllByOrderByNameAsc();
    }

    public long count() {
        return books.count();
    }

    public Book save(BookForm form) {
        Book book = form.getId() == null ? new Book() : get(form.getId());
        Category category = categories.findById(form.getCategoryId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown category"));

        book.setTitle(form.getTitle().trim());
        book.setAuthor(form.getAuthor().trim());
        book.setDescription(form.getDescription() == null ? null : form.getDescription().trim());
        book.setPrice(form.getPrice());
        book.setStock(form.getStock());
        book.setCategory(category);
        book.setCoverColor(form.getCoverColor());
        return books.save(book);
    }

    public void delete(Long id) {
        books.delete(get(id));
        books.flush(); // surface foreign-key errors here so the controller can handle them
    }
}
