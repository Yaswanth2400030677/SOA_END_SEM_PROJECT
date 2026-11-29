
package com.wallet.transaction.service;

import com.wallet.transaction.entity.Transaction;
import java.util.List;
import com.wallet.transaction.repository.TransactionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    // Create a new transaction with PENDING status
    @Transactional
    public Transaction createTransaction(
            Long senderId,
            Long receiverId,
            BigDecimal amount) {

        validateTransaction(senderId, receiverId, amount);

        Transaction transaction = new Transaction();
        transaction.setSenderId(senderId);
        transaction.setReceiverId(receiverId);
        transaction.setAmount(amount);
        transaction.setStatus("PENDING");
        transaction.setCreatedAt(LocalDateTime.now());

        return transactionRepository.save(transaction);
    }

    // Retrieve a transaction using its ID
    public Transaction getTransaction(Long transactionId) {

        if (transactionId == null) {
            throw new IllegalArgumentException(
                    "Transaction ID is required"
            );
        }

        return transactionRepository.findById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found: " + transactionId
                        )
                );
    }
    

    // View all transactions of a particular user
    public List<Transaction> getUserTransactionHistory(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "User ID is required"
            );
        }

        return transactionRepository
                .findBySenderIdOrReceiverIdOrderByCreatedAtDesc(
                        userId,
                        userId
                );
    }


    // Update a transaction's status
    @Transactional
    public Transaction updateTransactionStatus(
            Long transactionId,
            String status) {

        if (status == null ||
                (!status.equals("COMPLETED")
                        && !status.equals("FAILED"))) {

            throw new IllegalArgumentException(
                    "Status must be COMPLETED or FAILED"
            );
        }

        Transaction transaction = getTransaction(transactionId);

        if (!"PENDING".equals(transaction.getStatus())) {
            throw new IllegalStateException(
                    "Only PENDING transactions can be updated"
            );
        }

        transaction.setStatus(status);

        return transactionRepository.save(transaction);
    }

    // Validate transaction details
    private void validateTransaction(
            Long senderId,
            Long receiverId,
            BigDecimal amount) {

        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException(
                    "Sender ID and receiver ID are required"
            );
        }

        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same"
            );
        }

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Amount must be greater than zero"
            );
        }
    }
}
