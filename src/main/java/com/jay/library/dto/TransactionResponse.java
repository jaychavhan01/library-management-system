package com.jay.library.dto;

import com.jay.library.entity.TransactionStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public class TransactionResponse {
    private Long id;
    private Long userId;
    private String memberName;
    private String memberEmail;
    private Long bookId;
    private String bookTitle;
    private String bookIsbn;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private BigDecimal fineAmount;
    private TransactionStatus status;

    public TransactionResponse(Long id, Long userId, String memberName, String memberEmail,
                               Long bookId, String bookTitle, String bookIsbn,
                               LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                               BigDecimal fineAmount, TransactionStatus status) {
        this.id = id;
        this.userId = userId;
        this.memberName = memberName;
        this.memberEmail = memberEmail;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.bookIsbn = bookIsbn;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
        this.status = status;
    }

    // Getters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getMemberName() { return memberName; }
    public String getMemberEmail() { return memberEmail; }
    public Long getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public String getBookIsbn() { return bookIsbn; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public BigDecimal getFineAmount() { return fineAmount; }
    public TransactionStatus getStatus() { return status; }
}