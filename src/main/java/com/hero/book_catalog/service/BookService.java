package com.hero.book_catalog.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.hero.book_catalog.model.Book;
import com.hero.book_catalog.repository.BookRepository;

@Service
public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    public List<Book> findAll() {
        return repository.findAll();
    }

    public Optional<Book> findById(Long id) {
        return repository.findById(id);
    }

    public List<Book> findByAuthor(String author) {
        return repository.findByAuthorIgnoreCase(author);
    }

    public List<Book> searchByTitle(String title) {
        return repository.findByTitleContainingIgnoreCase(title);
    }

    public Book create(Book book) {
        book.setId(null); // ensure it's a new record
        return repository.save(book);
    }

    public Book update(Long id, Book updated) {
        return repository.findById(id).map(existing -> {
            existing.setTitle(updated.getTitle());
            existing.setAuthor(updated.getAuthor());
            existing.setIsbn(updated.getIsbn());
            existing.setPublishedYear(updated.getPublishedYear());

            return repository.save(existing);
        }).orElseThrow(() -> new BookNotFoundException(id));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BookNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
