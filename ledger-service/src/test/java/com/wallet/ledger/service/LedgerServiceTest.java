
package com.wallet.ledger.service;

import com.wallet.ledger.entity.LedgerEntry;
import com.wallet.ledger.repository.LedgerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LedgerServiceTest {

    @Mock
    private LedgerRepository ledgerRepository;

    @InjectMocks
    private LedgerService ledgerService;

    @Test
    void testCreateDebitEntrySuccessfully() {
        when(ledgerRepository
                .findByTransactionIdAndUserIdAndEntryType(
                        101L, 1L, "DEBIT"))
                .thenReturn(Optional.empty());

        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LedgerEntry result = ledgerService.createEntry(
                101L, 1L, "DEBIT", new BigDecimal("500"));

        assertEquals(101L, result.getTransactionId());
        assertEquals(1L, result.getUserId());
        assertEquals("DEBIT", result.getEntryType());
        assertEquals(new BigDecimal("500"), result.getAmount());
        assertNotNull(result.getCreatedAt());

        verify(ledgerRepository).save(any(LedgerEntry.class));
    }

    @Test
    void testCreateCreditEntrySuccessfully() {
        when(ledgerRepository
                .findByTransactionIdAndUserIdAndEntryType(
                        101L, 2L, "CREDIT"))
                .thenReturn(Optional.empty());

        when(ledgerRepository.save(any(LedgerEntry.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LedgerEntry result = ledgerService.createEntry(
                101L, 2L, "CREDIT", new BigDecimal("500"));

        assertEquals("CREDIT", result.getEntryType());
        assertEquals(new BigDecimal("500"), result.getAmount());

        verify(ledgerRepository).save(any(LedgerEntry.class));
    }

    @Test
    void testNullTransactionIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ledgerService.createEntry(
                        null, 1L, "DEBIT", new BigDecimal("100")));

        verify(ledgerRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testNullUserIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ledgerService.createEntry(
                        101L, null, "DEBIT", new BigDecimal("100")));

        verify(ledgerRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testZeroAmountRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ledgerService.createEntry(
                        101L, 1L, "DEBIT", BigDecimal.ZERO));

        verify(ledgerRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testNegativeAmountRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ledgerService.createEntry(
                        101L, 1L, "DEBIT", new BigDecimal("-100")));

        verify(ledgerRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testInvalidEntryTypeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> ledgerService.createEntry(
                        101L, 1L, "INVALID", new BigDecimal("100")));

        verify(ledgerRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testDuplicateLedgerEntryRejected() {
        LedgerEntry existingEntry = new LedgerEntry();

        when(ledgerRepository
                .findByTransactionIdAndUserIdAndEntryType(
                        101L, 1L, "DEBIT"))
                .thenReturn(Optional.of(existingEntry));

        assertThrows(IllegalStateException.class,
                () -> ledgerService.createEntry(
                        101L, 1L, "DEBIT", new BigDecimal("100")));

        verify(ledgerRepository, never()).save(any(LedgerEntry.class));
    }

    @Test
    void testGetUserLedgerSuccessfully() {
        List<LedgerEntry> entries = List.of(
                new LedgerEntry(),
                new LedgerEntry());

        when(ledgerRepository.findByUserId(1L))
                .thenReturn(entries);

        List<LedgerEntry> result =
                ledgerService.getUserLedger(1L);

        assertEquals(2, result.size());

        verify(ledgerRepository).findByUserId(1L);
    }

    @Test
    void testGetTransactionLedgerSuccessfully() {
        List<LedgerEntry> entries = List.of(
                new LedgerEntry(),
                new LedgerEntry());

        when(ledgerRepository.findByTransactionId(101L))
                .thenReturn(entries);

        List<LedgerEntry> result =
                ledgerService.getTransactionLedger(101L);

        assertEquals(2, result.size());

        verify(ledgerRepository).findByTransactionId(101L);
    }
}
