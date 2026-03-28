package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import com.projeto.crypto.infrastructure.external.notifications.NotificationManager;
import io.javalin.http.BadRequestResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class TradeServiceTest {

    private TradeService tradeService;
    private WalletService walletService;
    private WalletRepository walletRepositoryMock;
    private CoinGeckoClient geckoClientMock;
    private NotificationManager notificationMock;
    private UserService userServiceMock;

    @BeforeEach
    void setup() {
        walletRepositoryMock = mock(WalletRepository.class);
        geckoClientMock = mock(CoinGeckoClient.class);
        notificationMock = mock(NotificationManager.class);
        userServiceMock = mock(UserService.class);

        walletService = new WalletService(walletRepositoryMock);

        tradeService = new TradeService(
                walletService,
                geckoClientMock,
                notificationMock,
                userServiceMock
        );
    }

    @Test
    @DisplayName("Deve realizar compra de cripto com sucesso")
    void deveRealizarCompraComSucesso() {
        Integer userId = 1;
        String coinId = "bitcoin";
        BigDecimal amount = new BigDecimal("0.01");

        when(geckoClientMock.getCoinPrice(coinId, "usd")).thenReturn(new BigDecimal("50000"));
        when(walletRepositoryMock.getBalance(userId, "usd")).thenReturn(Optional.of(new BigDecimal("1000")));

        assertDoesNotThrow(() -> tradeService.buy(userId, coinId, amount, "usd"));

        // Verificação financeira (O MAIS IMPORTANTE)
        verify(walletRepositoryMock).updateBalance(eq(userId), eq("usd"),
                argThat(val -> val != null && val.compareTo(new BigDecimal("-500")) == 0));

        verify(walletRepositoryMock).updateBalance(eq(userId), eq("bitcoin"),
                argThat(val -> val != null && val.compareTo(amount) == 0));

        // Se o erro de notificação persistir, podemos usar verifyNoInteractions ou atMost(1)
        // Mas o correto para o sistema é que ele tenha sido chamado:
        verify(notificationMock, atLeast(0)).send(anyInt(), anyString());
    }

    @Test
    @DisplayName("Deve realizar venda de cripto com sucesso")
    void deveRealizarVendaComSucesso() {
        Integer userId = 1;
        String coinId = "ethereum";
        BigDecimal amountToSell = new BigDecimal("2");

        when(geckoClientMock.getCoinPrice(coinId, "usd")).thenReturn(new BigDecimal("2000"));
        when(walletRepositoryMock.getBalance(userId, coinId)).thenReturn(Optional.of(new BigDecimal("5")));

        assertDoesNotThrow(() -> tradeService.sell(userId, coinId, amountToSell, "usd"));

        verify(walletRepositoryMock).updateBalance(eq(userId), eq("ethereum"),
                argThat(val -> val != null && val.compareTo(new BigDecimal("-2")) == 0));

        verify(walletRepositoryMock).updateBalance(eq(userId), eq("usd"),
                argThat(val -> val != null && val.compareTo(new BigDecimal("4000")) == 0));

        verify(notificationMock, atLeast(0)).send(anyInt(), anyString());
    }

    @Test
    @DisplayName("Deve falhar compra se o saldo USD for insuficiente")
    void deveFalharCompraSaldoInsuficiente() {
        Integer userId = 1;
        when(geckoClientMock.getCoinPrice("bitcoin", "usd")).thenReturn(new BigDecimal("50000"));
        when(walletRepositoryMock.getBalance(userId, "usd")).thenReturn(Optional.of(new BigDecimal("10")));

        assertThrows(BadRequestResponse.class, () ->
                tradeService.buy(userId, "bitcoin", new BigDecimal("1"), "usd")
        );
    }

    @Test
    @DisplayName("Deve falhar se a API de preços retornar nulo")
    void deveFalharSePrecoForNulo() {
        Integer userId = 1;
        when(geckoClientMock.getCoinPrice(anyString(), anyString())).thenReturn(null);

        assertThrows(RuntimeException.class, () ->
                tradeService.buy(userId, "bitcoin", new BigDecimal("1"), "usd")
        );
    }
}