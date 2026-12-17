package com.jay.library.controller;

import com.jay.library.dto.TransactionResponse;
import com.jay.library.dto.UserResponse;
import com.jay.library.service.AdminService;
import com.jay.library.service.TransactionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final TransactionService transactionService;

    public AdminController(AdminService adminService, TransactionService transactionService) {
        this.adminService = adminService;
        this.transactionService = transactionService;
    }

    @GetMapping("/members")
    public ResponseEntity<List<UserResponse>> getAllMembers() {
        return ResponseEntity.ok(adminService.getAllMembers());
    }

    @PatchMapping("/members/{id}/toggle-status")
    public ResponseEntity<UserResponse> toggleMemberStatus(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.toggleMemberStatus(id));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/stats")
    public ResponseEntity<Object> getStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }
}