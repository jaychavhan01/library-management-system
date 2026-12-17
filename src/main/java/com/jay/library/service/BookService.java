package com.jay.library.service;

import com.jay.library.dto.BookRequest;
import com.jay.library.dto.BookResponse;
import com.jay.library.entity.Book;
import com.jay.library.exception.BadRequestException;
import com.jay.library.exception.ResourceNotFoundException;
import com.jay.library.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<BookResponse> searchBooks(String query) {
        if (query == null || query.isBlank()) {
            return getAllBooks();
        }
        String term = query.trim();
        return bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCaseOrCategoryContainingIgnoreCase(term, term, term)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));
        return mapToResponse(book);
    }

    public BookResponse addBook(BookRequest request) {
        String isbn = request.getIsbn().trim();
        if (bookRepository.existsByIsbn(isbn)) {
            throw new BadRequestException("A book with ISBN " + isbn + " already exists.");
        }

        Book book = new Book();
        book.setIsbn(isbn);
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setCategory(request.getCategory().trim());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies());

        return mapToResponse(bookRepository.save(book));
    }

    public BookResponse updateBook(Long id, BookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        String newIsbn = request.getIsbn().trim();
        if (!book.getIsbn().equals(newIsbn) && bookRepository.existsByIsbn(newIsbn)) {
            throw new BadRequestException("Another book with ISBN " + newIsbn + " already exists.");
        }

        int issuedCount = book.getTotalCopies() - book.getAvailableCopies();
        if (request.getTotalCopies() < issuedCount) {
            throw new BadRequestException("Total copies cannot be less than currently issued copies (" + issuedCount + ").");
        }

        book.setIsbn(newIsbn);
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setCategory(request.getCategory().trim());
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies() - issuedCount);

        return mapToResponse(bookRepository.save(book));
    }

    public void deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + id));

        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new BadRequestException("Cannot delete book while copies are currently issued.");
        }

        bookRepository.delete(book);
    }

    private BookResponse mapToResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getTotalCopies(),
                book.getAvailableCopies()
        );
    }
}