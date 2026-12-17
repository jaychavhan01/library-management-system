package com.jay.library.controller;

import com.jay.library.dto.IssueBookRequest;
import com.jay.library.dto.TransactionResponse;
import com.jay.library.entity.User;
import com.jay.library.exception.ResourceNotFoundException;
import com.jay.library.repository.UserRepository;
import com.jay.library.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final UserRepository userRepository;

    public TransactionController(TransactionService transactionService, UserRepository userRepository) {
        this.transactionService = transactionService;
        this.userRepository = userRepository;
    }

    @PostMapping("/issue")
    public ResponseEntity<TransactionResponse> issueBook(@Valid @RequestBody IssueBookRequest request,
                                                         Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        Long targetUserId;
        if (isAdmin && request.getUserId() != null) {
            targetUserId = request.getUserId();
        } else {
            User currentUser = userRepository.findByEmail(authentication.getName())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found."));
            targetUserId = currentUser.getId();
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.issueBook(targetUserId, request.getBookId()));
    }

    @PostMapping("/return/{transactionId}")
    public ResponseEntity<TransactionResponse> returnBook(@PathVariable Long transactionId,
                                                          Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return ResponseEntity.ok(
                transactionService.returnBook(transactionId, authentication.getName(), isAdmin)
        );
    }

    @GetMapping("/my")
    public ResponseEntity<List<TransactionResponse>> getMyTransactions(Authentication authentication) {
        return ResponseEntity.ok(transactionService.getMyTransactions(authentication.getName()));
    }
}