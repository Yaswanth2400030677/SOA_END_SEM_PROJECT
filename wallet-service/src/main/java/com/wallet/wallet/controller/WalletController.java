
package com.wallet.wallet.controller;

import com.wallet.wallet.entity.Wallet;
import com.wallet.wallet.service.WalletService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    private Long getAuthenticatedUserId(Jwt jwt) {
        Number userId = jwt.getClaim("userId");

        if (userId == null) {
            throw new IllegalStateException(
                "User ID missing from JWT. Please log in again."
            );
        }

        return userId.longValue();
    }

    @PostMapping("/create")
    public ResponseEntity<Wallet> createWallet(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = getAuthenticatedUserId(jwt);

        return ResponseEntity.ok(
            walletService.createWallet(userId)
        );
    }

    @GetMapping("/me")
    public ResponseEntity<Wallet> getMyWallet(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = getAuthenticatedUserId(jwt);

        return ResponseEntity.ok(
            walletService.getWallet(userId)
        );
    }

    @PostMapping("/add-money")
    public ResponseEntity<Wallet> addMoney(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam BigDecimal amount) {

        Long userId = getAuthenticatedUserId(jwt);

        return ResponseEntity.ok(
            walletService.addMoney(userId, amount)
        );
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transferMoney(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam Long receiverId,
            @RequestParam BigDecimal amount) {

        Long senderId = getAuthenticatedUserId(jwt);

        walletService.transferMoney(
            senderId,
            receiverId,
            amount
        );

        return ResponseEntity.ok(
            "Money transferred successfully"
        );
    }
}
