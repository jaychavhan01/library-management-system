package com.jay.library.service;

import com.jay.library.dto.TransactionResponse;
import com.jay.library.entity.Book;
import com.jay.library.entity.BookTransaction;
import com.jay.library.entity.TransactionStatus;
import com.jay.library.entity.User;
import com.jay.library.exception.BadRequestException;
import com.jay.library.exception.ResourceNotFoundException;
import com.jay.library.repository.BookRepository;
import com.jay.library.repository.BookTransactionRepository;
import com.jay.library.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class TransactionService {

    private static final int LOAN_DAYS = 14;
    private static final BigDecimal FINE_PER_DAY = new BigDecimal("5.00");

    private final BookTransactionRepository transactionRepository;
    private final BookRepository bookRepository;
    private final UserRepository userRepository;

    public TransactionService(BookTransactionRepository transactionRepository,
                              BookRepository bookRepository,
                              UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public TransactionResponse issueBook(Long userId, Long bookId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        if (!user.isActive()) {
            throw new BadRequestException("This member account is deactivated.");
        }

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with ID: " + bookId));

        if (book.getAvailableCopies() <= 0) {
            throw new BadRequestException("No copies of '" + book.getTitle() + "' are currently available.");
        }

        if (transactionRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, TransactionStatus.ISSUED)) {
            throw new BadRequestException("You already have an active issue for this book.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        BookTransaction tx = new BookTransaction();
        tx.setUser(user);
        tx.setBook(book);
        tx.setIssueDate(LocalDate.now());
        tx.setDueDate(LocalDate.now().plusDays(LOAN_DAYS));
        tx.setFineAmount(BigDecimal.ZERO);
        tx.setStatus(TransactionStatus.ISSUED);

        return mapToResponse(transactionRepository.save(tx));
    }

    @Transactional
    public TransactionResponse returnBook(Long transactionId, String requesterEmail, boolean isAdmin) {
        BookTransaction tx = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with ID: " + transactionId));

        if (!isAdmin && !tx.getUser().getEmail().equalsIgnoreCase(requesterEmail)) {
            throw new BadRequestException("You can only return books issued to your own account.");
        }

        if (tx.getStatus() == TransactionStatus.RETURNED) {
            throw new BadRequestException("This book has already been returned.");
        }

        LocalDate today = LocalDate.now();
        tx.setReturnDate(today);
        tx.setStatus(TransactionStatus.RETURNED);

        if (today.isAfter(tx.getDueDate())) {
            long overdueDays = ChronoUnit.DAYS.between(tx.getDueDate(), today);
            tx.setFineAmount(FINE_PER_DAY.multiply(BigDecimal.valueOf(overdueDays)));
        } else {
            tx.setFineAmount(BigDecimal.ZERO);
        }

        Book book = tx.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return mapToResponse(transactionRepository.save(tx));
    }

    public List<TransactionResponse> getMyTransactions(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));
        return transactionRepository.findByUserIdOrderByIssueDateDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public TransactionResponse mapToResponse(BookTransaction tx) {
        return new TransactionResponse(
                tx.getId(),
                tx.getUser().getId(),
                tx.getUser().getFullName(),
                tx.getUser().getEmail(),
                tx.getBook().getId(),
                tx.getBook().getTitle(),
                tx.getBook().getIsbn(),
                tx.getIssueDate(),
                tx.getDueDate(),
                tx.getReturnDate(),
                tx.getFineAmount(),
                tx.getStatus()
        );
    }
}