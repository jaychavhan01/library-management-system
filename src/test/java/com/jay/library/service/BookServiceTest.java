package com.jay.library.service;

import com.jay.library.dto.BookRequest;
import com.jay.library.dto.BookResponse;
import com.jay.library.entity.Book;
import com.jay.library.exception.BadRequestException;
import com.jay.library.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void addBook_success() {
        BookRequest req = new BookRequest();
        req.setIsbn("978-0134685991");
        req.setTitle("Effective Java");
        req.setAuthor("Joshua Bloch");
        req.setCategory("Programming");
        req.setTotalCopies(5);

        Book saved = new Book();
        saved.setId(1L);
        saved.setIsbn(req.getIsbn());
        saved.setTitle(req.getTitle());
        saved.setAuthor(req.getAuthor());
        saved.setCategory(req.getCategory());
        saved.setTotalCopies(5);
        saved.setAvailableCopies(5);

        when(bookRepository.existsByIsbn(req.getIsbn())).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenReturn(saved);

        BookResponse res = bookService.addBook(req);

        assertEquals("Effective Java", res.getTitle());
        assertEquals(5, res.getAvailableCopies());
        verify(bookRepository, times(1)).save(any(Book.class));
    }

    @Test
    void addBook_duplicateIsbn_throwsBadRequest() {
        BookRequest req = new BookRequest();
        req.setIsbn("978-0134685991");
        req.setTitle("Effective Java");
        req.setAuthor("Joshua Bloch");
        req.setCategory("Programming");
        req.setTotalCopies(3);

        when(bookRepository.existsByIsbn(req.getIsbn())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> bookService.addBook(req));
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    void deleteBook_whenCopiesIssued_throwsBadRequest() {
        Book book = new Book();
        book.setId(1L);
        book.setTotalCopies(5);
        book.setAvailableCopies(3); // 2 copies currently issued

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BadRequestException.class, () -> bookService.deleteBook(1L));
        verify(bookRepository, never()).delete(any(Book.class));
    }
}