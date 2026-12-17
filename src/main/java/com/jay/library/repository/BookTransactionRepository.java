package com.jay.library.repository;

import com.jay.library.entity.BookTransaction;
import com.jay.library.entity.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BookTransactionRepository extends JpaRepository<BookTransaction, Long> {
    List<BookTransaction> findByUserIdOrderByIssueDateDesc(Long userId);
    List<BookTransaction> findByStatus(TransactionStatus status);
    boolean existsByUserIdAndBookIdAndStatus(Long userId, Long bookId, TransactionStatus status);
}