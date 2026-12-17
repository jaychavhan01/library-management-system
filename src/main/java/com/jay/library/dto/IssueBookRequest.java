package com.jay.library.dto;

import jakarta.validation.constraints.NotNull;

public class IssueBookRequest {

    @NotNull(message = "Book ID is required")
    private Long bookId;

    // Optional: used if Admin issues a book on behalf of a member
    private Long userId;

    public Long getBookId() { return bookId; }
    public void setBookId(Long bookId) { this.bookId = bookId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
}