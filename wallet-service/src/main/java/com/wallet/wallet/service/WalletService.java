
package com.wallet.wallet.service;

import com.wallet.wallet.entity.Wallet;
import com.wallet.wallet.repository.WalletRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final WalletRepository walletRepository;
    private final RestClient restClient;

    public WalletService(
            WalletRepository walletRepository,
            RestClient.Builder restClientBuilder) {

        this.walletRepository = walletRepository;
        this.restClient = restClientBuilder.build();
    }

    public Wallet createWallet(Long userId) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (walletRepository.findByUserId(userId).isPresent()) {
            throw new IllegalStateException(
                    "Wallet already exists for this user");
        }

        Wallet wallet = new Wallet(userId, BigDecimal.ZERO);
        return walletRepository.save(wallet);
    }

    public Wallet getWallet(Long userId) {

        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Wallet not found for user: " + userId));
    }

    @Transactional
    public Wallet addMoney(Long userId, BigDecimal amount) {

        validateAmount(amount);

        Wallet wallet = getWallet(userId);
        wallet.setBalance(wallet.getBalance().add(amount));

        return walletRepository.save(wallet);
    }

    @Transactional
    public void transferMoney(
            Long senderId,
            Long receiverId,
            BigDecimal amount) {

        // 1. Validate the request
        if (senderId == null || receiverId == null) {
            throw new IllegalArgumentException(
                    "Sender ID and receiver ID are required");
        }

        if (senderId.equals(receiverId)) {
            throw new IllegalArgumentException(
                    "Sender and receiver cannot be the same");
        }

        validateAmount(amount);

        Wallet sender = getWallet(senderId);
        Wallet receiver = getWallet(receiverId);

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }

        // 2. Create a PENDING transaction in Transaction Service
        TransactionResponse transaction = restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("localhost")
                        .port(8083)
                        .path("/transactions/create")
                        .queryParam("senderId", senderId)
                        .queryParam("receiverId", receiverId)
                        .queryParam("amount", amount)
                        .build())
                .retrieve()
                .body(TransactionResponse.class);

        if (transaction == null || transaction.id() == null) {
            throw new IllegalStateException(
                    "Transaction Service did not return a transaction ID");
        }

        Long transactionId = transaction.id();

        // 3. Update wallet balances
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        walletRepository.save(sender);
        walletRepository.save(receiver);

        // 4. Record the sender's DEBIT in Ledger Service
        createLedgerEntry(
                transactionId, senderId, "DEBIT", amount);

        // 5. Record the receiver's CREDIT in Ledger Service
        createLedgerEntry(
                transactionId, receiverId, "CREDIT", amount);

        // 6. Mark COMPLETED only after both ledger calls succeed
        restClient.put()
                .uri(uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("localhost")
                        .port(8083)
                        .path("/transactions/{id}/status")
                        .queryParam("status", "COMPLETED")
                        .build(transactionId))
                .retrieve()
                .toBodilessEntity();
    }

    private void createLedgerEntry(
            Long transactionId,
            Long userId,
            String entryType,
            BigDecimal amount) {

        restClient.post()
                .uri(uriBuilder -> uriBuilder
                        .scheme("http")
                        .host("localhost")
                        .port(8084)
                        .path("/ledger/entry")
                        .queryParam("transactionId", transactionId)
                        .queryParam("userId", userId)
                        .queryParam("entryType", entryType)
                        .queryParam("amount", amount)
                        .build())
                .retrieve()
                .toBodilessEntity();
    }

    private void validateAmount(BigDecimal amount) {

        if (amount == null ||
                amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }
    }

    private record TransactionResponse(Long id) {
    }
}
