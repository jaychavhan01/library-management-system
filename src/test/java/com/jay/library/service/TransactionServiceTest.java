package com.jay.library.service;

import com.jay.library.dto.TransactionResponse;
import com.jay.library.entity.*;
import com.jay.library.exception.BadRequestException;
import com.jay.library.repository.BookRepository;
import com.jay.library.repository.BookTransactionRepository;
import com.jay.library.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private BookTransactionRepository transactionRepository;
    @Mock
    private BookRepository bookRepository;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void issueBook_outOfStock_throwsBadRequest() {
        User user = new User();
        user.setId(1L);
        user.setActive(true);

        Book book = new Book();
        book.setId(10L);
        book.setTitle("Clean Code");
        book.setAvailableCopies(0);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(bookRepository.findById(10L)).thenReturn(Optional.of(book));

        assertThrows(BadRequestException.class, () -> transactionService.issueBook(1L, 10L));
    }

    @Test
    void returnBook_overdue_calculatesFine() {
        User user = new User();
        user.setId(1L);
        user.setFullName("Jay");
        user.setEmail("jay@test.com");

        Book book = new Book();
        book.setId(10L);
        book.setTitle("Clean Code");
        book.setIsbn("978-0132350884");
        book.setAvailableCopies(4);

        BookTransaction tx = new BookTransaction();
        tx.setId(100L);
        tx.setUser(user);
        tx.setBook(book);
        tx.setIssueDate(LocalDate.now().minusDays(17));
        tx.setDueDate(LocalDate.now().minusDays(3)); // 3 days overdue
        tx.setStatus(TransactionStatus.ISSUED);

        when(transactionRepository.findById(100L)).thenReturn(Optional.of(tx));
        when(bookRepository.save(any(Book.class))).thenReturn(book);
        when(transactionRepository.save(any(BookTransaction.class))).thenAnswer(i -> i.getArgument(0));

        TransactionResponse res = transactionService.returnBook(100L, "jay@test.com", false);

        assertEquals(TransactionStatus.RETURNED, res.getStatus());
        assertEquals(new BigDecimal("15.00"), res.getFineAmount()); // 3 days * ₹5
        assertEquals(5, book.getAvailableCopies());
    }
}