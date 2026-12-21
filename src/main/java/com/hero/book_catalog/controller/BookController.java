package com.hero.book_catalog.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.hero.book_catalog.model.Book;
import com.hero.book_catalog.service.BookNotFoundException;
import com.hero.book_catalog.service.BookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/books")
public class BookController {

    public final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    // GET /api/books (optionally filter by author or title)
    @GetMapping
    public List<Book> getAll(
        @RequestParam(required = false) String author,
        @RequestParam(required = false) String title
    ) {
        if (author != null) return service.findByAuthor(author);
        if(title != null) return service.searchByTitle(title);
        return service.findAll();
    }

    // GET /api/books/{id}
    @GetMapping("/{id}")
    public Book getOne(@PathVariable Long id) {
        return service.findById(id).orElseThrow(() -> new BookNotFoundException(id));
    }

    // POST /api/books
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // returns 201
    public Book create(@Valid @RequestBody Book book) {
        return service.create(book);
    }

    // PUT /api/books/{id}
    @PutMapping("/{id}")
    public Book update(@PathVariable Long id, @Valid @RequestBody Book book) {
        return service.update(id, book);
    }

    // DELETE /api/books/{id}
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) //returns 204
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // Turn BookNotFoundException into a clean 404 response
    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<String> handleNotFound(BookNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
    }

}
