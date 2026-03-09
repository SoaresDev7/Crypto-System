package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.OperationType;
import com.projeto.crypto.infrastructure.external.CoinGeckoClient;

import java.math.BigDecimal;

public class TradeService {

    private final WalletService walletService;
    private final CoinGeckoClient coinGeckoClient;

    private static final BigDecimal TRANSACTION_RATE = new BigDecimal("0.02");

    public TradeService(WalletService walletService, CoinGeckoClient coinGeckoClient) {
        this.walletService = walletService;
        this.coinGeckoClient = coinGeckoClient;
    }

    public void buy(Integer userId, String coinId, BigDecimal amount, String baseCurrency) {
        BigDecimal currentPrice = coinGeckoClient.getCoinPrice(coinId, baseCurrency);

        BigDecimal grossCost = currentPrice.multiply(amount);
        BigDecimal rate = grossCost.multiply(TRANSACTION_RATE);
        BigDecimal totalCost = grossCost.add(rate);


        walletService.withdraw(userId, baseCurrency, totalCost, OperationType.BUY_ORDER);
        walletService.deposit(userId, coinId, amount, OperationType.BUY_ASSET);

        System.out.println("COMPRA: Pagou " + totalCost + " (Taxa: " + rate + ") por " + amount + " " + coinId);
    }

    public void sell(Integer userId, String coinId, BigDecimal amount, String baseCurrency) {
        BigDecimal currentPrice = coinGeckoClient.getCoinPrice(coinId, baseCurrency);
        BigDecimal grossReceive = currentPrice.multiply(amount);
        BigDecimal rate = grossReceive.multiply(TRANSACTION_RATE);
        BigDecimal netToReceive = grossReceive.subtract(rate);


        walletService.withdraw(userId, coinId, amount, OperationType.SELL_ASSET);
        walletService.deposit(userId, baseCurrency, netToReceive, OperationType.SELL_PROCEEDS);

        System.out.println("VENDA: Vendeu " + amount + " por " + netToReceive + " (Taxa retida: " + rate + ")");
    }
}
