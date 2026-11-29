
package com.wallet.ledger.repository;

import com.wallet.ledger.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LedgerRepository
        extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findByUserId(Long userId);

    List<LedgerEntry> findByTransactionId(Long transactionId);

    Optional<LedgerEntry> findByTransactionIdAndUserIdAndEntryType(
            Long transactionId,
            Long userId,
            String entryType
    );
}
