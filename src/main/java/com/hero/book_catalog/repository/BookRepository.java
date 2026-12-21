package com.hero.book_catalog.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hero.book_catalog.model.Book;
import java.util.List;


public interface 
BookRepository extends JpaRepository<Book, Long> {
    // Spring Data derives the query from the method name
    List<Book> findByAuthorIgnoreCase(String author);

    List<Book> findByTitleContainingIgnoreCase(String title);
}
