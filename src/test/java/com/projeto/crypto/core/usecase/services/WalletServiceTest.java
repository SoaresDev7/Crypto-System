package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import io.javalin.http.BadRequestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class WalletServiceTest {

    private WalletService walletService;
    private WalletRepository walletRepositoryMock;
    private CoinGeckoClient geckoMock;

    @BeforeEach
    void setup() {
        walletRepositoryMock = mock(WalletRepository.class);
        geckoMock = mock(CoinGeckoClient.class);
        walletService = new WalletService(walletRepositoryMock);
    }

    @Test
    @DisplayName("Deve impedir depósito de valor zero ou negativo")
    void deveImpedirDepositoInvalido() {
        assertThrows(BadRequestResponse.class, () ->
                walletService.deposit(1, "usd", new BigDecimal("-100"))
        );

        assertThrows(BadRequestResponse.class, () ->
                walletService.deposit(1, "usd", BigDecimal.ZERO)
        );
    }

    @Test
    @DisplayName("Deve impedir saque se o saldo for insuficiente")
    void deveImpedirSaqueSemSaldo() {
        Integer userId = 1;
        when(walletRepositoryMock.getBalance(userId, "usd")).thenReturn(Optional.of(new BigDecimal("10.00")));
        assertThrows(BadRequestResponse.class, () ->
                walletService.withdraw(userId, "usd", new BigDecimal("100.00"))
        );
    }

    @Test
    @DisplayName("Deve impedir compra de cripto se saldo USD for insuficiente")
    void deveImpedirCompraSemSaldo() {
        Integer userId = 1;
        when(geckoMock.getCoinPrice("bitcoin", "usd")).thenReturn(new BigDecimal("50000"));
        when(walletRepositoryMock.getBalance(userId, "usd")).thenReturn(Optional.of(new BigDecimal("100")));

        assertThrows(BadRequestResponse.class, () ->
                walletService.buyCoin(userId, "bitcoin", new BigDecimal("0.1"), geckoMock)
        );
    }
}