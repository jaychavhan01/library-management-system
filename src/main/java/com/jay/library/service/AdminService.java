package com.jay.library.service;

import com.jay.library.dto.UserResponse;
import com.jay.library.entity.Role;
import com.jay.library.entity.TransactionStatus;
import com.jay.library.entity.User;
import com.jay.library.exception.ResourceNotFoundException;
import com.jay.library.repository.BookRepository;
import com.jay.library.repository.BookTransactionRepository;
import com.jay.library.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final BookTransactionRepository transactionRepository;

    public AdminService(UserRepository userRepository,
                        BookRepository bookRepository,
                        BookTransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.bookRepository = bookRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<UserResponse> getAllMembers() {
        return userRepository.findByRole(Role.MEMBER)
                .stream()
                .map(u -> new UserResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.isActive()))
                .toList();
    }

    public UserResponse toggleMemberStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with ID: " + userId));
        user.setActive(!user.isActive());
        User saved = userRepository.save(user);
        return new UserResponse(saved.getId(), saved.getFullName(), saved.getEmail(), saved.getRole(), saved.isActive());
    }

    public Map<String, Long> getDashboardStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("totalBooks", bookRepository.count());
        stats.put("totalMembers", (long) userRepository.findByRole(Role.MEMBER).size());
        stats.put("activeIssues", (long) transactionRepository.findByStatus(TransactionStatus.ISSUED).size());
        return stats;
    }
}