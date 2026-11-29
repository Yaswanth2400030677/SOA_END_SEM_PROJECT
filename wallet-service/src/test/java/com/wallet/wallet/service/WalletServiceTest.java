
package com.wallet.wallet.service;

import com.wallet.wallet.entity.Wallet;
import com.wallet.wallet.repository.WalletRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private RestClient.Builder restClientBuilder;

    @Mock
    private RestClient restClient;

    @InjectMocks
    private WalletService walletService;

    @BeforeEach
    void setUp() {
        when(restClientBuilder.build()).thenReturn(restClient);
    }

    @Test
    void testCreateWalletSuccessfully() {
        Wallet wallet = new Wallet(1L, BigDecimal.ZERO);

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        when(walletRepository.save(any(Wallet.class)))
                .thenReturn(wallet);

        Wallet result = walletService.createWallet(1L);

        assertEquals(1L, result.getUserId());
        assertEquals(BigDecimal.ZERO, result.getBalance());

        verify(walletRepository).save(any(Wallet.class));
    }

    @Test
    void testCreateWalletWithNullUserId() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.createWallet(null));

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void testDuplicateWalletRejected() {
        Wallet existingWallet = new Wallet(1L, BigDecimal.ZERO);

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(existingWallet));

        assertThrows(IllegalStateException.class,
                () -> walletService.createWallet(1L));

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void testGetWalletSuccessfully() {
        Wallet wallet = new Wallet(1L, new BigDecimal("500"));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(wallet));

        Wallet result = walletService.getWallet(1L);

        assertEquals(1L, result.getUserId());
        assertEquals(new BigDecimal("500"), result.getBalance());
    }

    @Test
    void testGetWalletNotFound() {
        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> walletService.getWallet(1L));
    }

    @Test
    void testAddMoneySuccessfully() {
        Wallet wallet = new Wallet(1L, new BigDecimal("500"));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(wallet));

        when(walletRepository.save(any(Wallet.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Wallet result = walletService.addMoney(
                1L, new BigDecimal("300"));

        assertEquals(new BigDecimal("800"), result.getBalance());

        verify(walletRepository).save(wallet);
    }

    @Test
    void testAddZeroAmountRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.addMoney(
                        1L, BigDecimal.ZERO));

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void testAddNegativeAmountRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.addMoney(
                        1L, new BigDecimal("-100")));

        verify(walletRepository, never()).save(any(Wallet.class));
    }

    @Test
    void testTransferToSameUserRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.transferMoney(
                        1L, 1L, new BigDecimal("100")));

        verifyNoInteractions(walletRepository);
        verifyNoInteractions(restClient);
    }

    @Test
    void testTransferWithNullUserIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> walletService.transferMoney(
                        null, 2L, new BigDecimal("100")));

        verifyNoInteractions(walletRepository);
        verifyNoInteractions(restClient);
    }

    @Test
    void testTransferWithInsufficientBalanceRejected() {
        Wallet sender = new Wallet(1L, new BigDecimal("50"));
        Wallet receiver = new Wallet(2L, new BigDecimal("100"));

        when(walletRepository.findByUserId(1L))
                .thenReturn(Optional.of(sender));

        when(walletRepository.findByUserId(2L))
                .thenReturn(Optional.of(receiver));

        assertThrows(IllegalStateException.class,
                () -> walletService.transferMoney(
                        1L, 2L, new BigDecimal("200")));

        assertEquals(new BigDecimal("50"), sender.getBalance());
        assertEquals(new BigDecimal("100"), receiver.getBalance());

        verify(walletRepository, never()).save(any(Wallet.class));
        verifyNoInteractions(restClient);
    }
}
