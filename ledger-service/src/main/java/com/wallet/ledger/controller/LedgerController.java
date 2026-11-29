package com.wallet.ledger.controller;

import com.wallet.ledger.entity.LedgerEntry;
import com.wallet.ledger.service.LedgerService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/ledger")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @PostMapping("/entry")
    public ResponseEntity<LedgerEntry> createEntry(
            @RequestParam Long transactionId,
            @RequestParam Long userId,
            @RequestParam String entryType,
            @RequestParam BigDecimal amount) {

        return ResponseEntity.ok(
                ledgerService.createEntry(
                        transactionId,
                        userId,
                        entryType,
                        amount
                )
        );
    }

    @GetMapping("/{userId}")
    public ResponseEntity<List<LedgerEntry>> getLedger(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                ledgerService.getUserLedger(userId)
        );
    }

    @GetMapping("/transaction/{transactionId}")
    public ResponseEntity<List<LedgerEntry>> getTransactionLedger(
            @PathVariable Long transactionId) {

        return ResponseEntity.ok(
                ledgerService.getTransactionLedger(transactionId)
        );
    }
}