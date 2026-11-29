
package com.wallet.transaction.controller;

import com.wallet.transaction.entity.Transaction;
import com.wallet.transaction.service.TransactionService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.math.BigDecimal;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Create a new transaction
    @PostMapping("/create")
    public ResponseEntity<Transaction> createTransaction(
            @RequestParam Long senderId,
            @RequestParam Long receiverId,
            @RequestParam BigDecimal amount) {

        return ResponseEntity.ok(
                transactionService.createTransaction(
                        senderId,
                        receiverId,
                        amount
                )
        );
    }

    // View only the authenticated user's transaction history
    @GetMapping("/my/history")
    public ResponseEntity<?> getMyTransactionHistory(
            @AuthenticationPrincipal Jwt jwt) {

        Number userIdClaim = jwt.getClaim("userId");

        if (userIdClaim == null) {
            return ResponseEntity.badRequest()
                    .body("User ID not found in JWT");
        }

        Long userId = userIdClaim.longValue();

        return ResponseEntity.ok(
                transactionService.getUserTransactionHistory(userId)
        );
    }

    // Retrieve a transaction using its ID
    @GetMapping("/{transactionId}")
    public ResponseEntity<Transaction> getTransaction(
            @PathVariable Long transactionId) {

        return ResponseEntity.ok(
                transactionService.getTransaction(transactionId)
        );
    }

    // Update transaction status
    @PutMapping("/{transactionId}/status")
    public ResponseEntity<Transaction> updateTransactionStatus(
            @PathVariable Long transactionId,
            @RequestParam String status) {

        return ResponseEntity.ok(
                transactionService.updateTransactionStatus(
                        transactionId,
                        status
                )
        );
    }
}
