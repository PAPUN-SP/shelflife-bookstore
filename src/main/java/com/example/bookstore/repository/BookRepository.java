package com.example.bookstore.repository;

import com.example.bookstore.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    @Query("""
           select b from Book b
           where lower(b.title) like lower(concat('%', :q, '%'))
              or lower(b.author) like lower(concat('%', :q, '%'))
           """)
    Page<Book> search(@Param("q") String q, Pageable pageable);

    @Query("""
           select b from Book b
           where b.category.id = :categoryId
             and (lower(b.title) like lower(concat('%', :q, '%'))
               or lower(b.author) like lower(concat('%', :q, '%')))
           """)
    Page<Book> searchInCategory(@Param("q") String q, @Param("categoryId") Long categoryId, Pageable pageable);

    List<Book> findTop3ByStockGreaterThanOrderByIdAsc(int stock);

    List<Book> findTop6ByStockLessThanEqualOrderByStockAscTitleAsc(int stock);
}
