
package com.wallet.transaction;

import com.wallet.transaction.entity.Transaction;
import com.wallet.transaction.repository.TransactionRepository;
import com.wallet.transaction.service.TransactionService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void testCreateTransactionSuccessfully() {

        when(transactionRepository.save(any(Transaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Transaction result = transactionService.createTransaction(
                6L,
                7L,
                new BigDecimal("100")
        );

        assertEquals(6L, result.getSenderId());
        assertEquals(7L, result.getReceiverId());
        assertEquals(new BigDecimal("100"), result.getAmount());
        assertEquals("PENDING", result.getStatus());

        verify(transactionRepository, times(1))
                .save(any(Transaction.class));
    }

    @Test
    void testNegativeAmountRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.createTransaction(
                        6L,
                        7L,
                        new BigDecimal("-100")
                )
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void testZeroAmountRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.createTransaction(
                        6L,
                        7L,
                        BigDecimal.ZERO
                )
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void testSameSenderAndReceiverRejected() {

        assertThrows(
                IllegalArgumentException.class,
                () -> transactionService.createTransaction(
                        6L,
                        6L,
                        new BigDecimal("100")
                )
        );

        verify(transactionRepository, never())
                .save(any(Transaction.class));
    }

    @Test
    void testGetUserTransactionHistory() {

        List<Transaction> transactions = List.of(
                new Transaction(),
                new Transaction()
        );

        when(transactionRepository
                .findBySenderIdOrReceiverIdOrderByCreatedAtDesc(6L, 6L))
                .thenReturn(transactions);

        List<Transaction> result =
                transactionService.getUserTransactionHistory(6L);

        assertEquals(2, result.size());

        verify(transactionRepository, times(1))
                .findBySenderIdOrReceiverIdOrderByCreatedAtDesc(6L, 6L);
    }
}
