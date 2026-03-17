package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.api.dtos.CoinBalance;
import com.projeto.crypto.api.dtos.WalletSummary;
import com.projeto.crypto.core.domain.OperationType;
import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
import com.projeto.crypto.infrastructure.external.CoinGeckoClient;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    // --- MÉTODOS DE COMPRA E VENDA ---

    public void buyCoin(Integer userId, String coinId, BigDecimal amountToBuy, CoinGeckoClient gecko) {
        // 1. Obter preço da moeda com proteção de nulidade
        BigDecimal price = gecko.getCoinPrice(coinId, "usd");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Preço da moeda indisponível no momento.");
        }

        BigDecimal totalCost = amountToBuy.multiply(price);

        // 2. Verificar saldo USD (Baseado no seu Repository que retorna Optional)
        BigDecimal usdBalance = walletRepository.getBalance(userId, "usd").orElse(BigDecimal.ZERO);

        if (usdBalance.compareTo(totalCost) < 0) {
            throw new IllegalStateException("Saldo USD insuficiente! Custo: $" + totalCost);
        }

        // 3. Deduzir USD (negativo) e Adicionar a Moeda (positivo)
        walletRepository.updateBalance(userId, "usd", totalCost.negate());
        walletRepository.updateBalance(userId, coinId.toLowerCase(), amountToBuy);

        // 4. Registrar Transação de Compra
        Transaction transaction = new Transaction(null, userId, coinId.toLowerCase(), amountToBuy, OperationType.BUY_ASSET, LocalDateTime.now());
        walletRepository.saveTransaction(transaction);
    }

    public void sellCoin(Integer userId, String coinId, BigDecimal amountToSell, CoinGeckoClient gecko) {
        String normalizedCoin = coinId.toLowerCase();

        // 1. Verificar se o usuário tem a moeda
        BigDecimal coinBalance = walletRepository.getBalance(userId, normalizedCoin).orElse(BigDecimal.ZERO);
        if (coinBalance.compareTo(amountToSell) < 0) {
            throw new IllegalStateException("Saldo insuficiente de " + coinId.toUpperCase());
        }

        // 2. Obter preço e calcular ganho
        BigDecimal price = gecko.getCoinPrice(normalizedCoin, "usd");
        if (price == null) throw new RuntimeException("Preço indisponível.");

        BigDecimal totalReceive = amountToSell.multiply(price);

        // 3. Remover Moeda (negativo) e Adicionar USD (positivo)
        walletRepository.updateBalance(userId, normalizedCoin, amountToSell.negate());
        walletRepository.updateBalance(userId, "usd", totalReceive);

        // 4. Registrar Transação de Venda
        Transaction transaction = new Transaction(null, userId, normalizedCoin, amountToSell.negate(), OperationType.SELL_ASSET, LocalDateTime.now());
        walletRepository.saveTransaction(transaction);
    }

    // --- DEPÓSITO E SAQUE DIRETO ---

    public void deposit(Integer userId, String coinId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do depósito deve ser maior que zero!");
        }

        String normalizedCoinId = coinId.toLowerCase();
        walletRepository.updateBalance(userId, normalizedCoinId, amount);

        registrarTransacaoSimples(userId, normalizedCoinId, amount, OperationType.DEPOSIT);
    }

    public void withdraw(Integer userId, String coinId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("O valor do saque deve ser maior que zero!");
        }

        String normalizedCoinId = coinId.toLowerCase();
        BigDecimal currentBalance = walletRepository.getBalance(userId, normalizedCoinId).orElse(BigDecimal.ZERO);

        if (currentBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente de " + normalizedCoinId.toUpperCase() + "!");
        }

        walletRepository.updateBalance(userId, normalizedCoinId, amount.negate());
        registrarTransacaoSimples(userId, normalizedCoinId, amount.negate(), OperationType.WITHDRAW);
    }

    // --- CONSULTAS ---

    public List<Transaction> getUserHistory(Integer userId) {
        List<Transaction> history = walletRepository.getHistory(userId);
        return history != null ? history : new ArrayList<>();
    }

    public WalletSummary getTotalBalance(Integer userId, CoinGeckoClient gecko) {
        Map<String, BigDecimal> balances = walletRepository.findAllBalancesByUser(userId);
        List<CoinBalance> assets = new ArrayList<>();
        BigDecimal grandTotalUsd = BigDecimal.ZERO;

        if (balances == null) return new WalletSummary(BigDecimal.ZERO, assets);

        for (Map.Entry<String, BigDecimal> entry : balances.entrySet()) {
            String coinId = entry.getKey();
            BigDecimal amount = entry.getValue();
            BigDecimal valueInUsd = BigDecimal.ZERO;

            try {
                if (coinId.equalsIgnoreCase("usd")) {
                    valueInUsd = amount;
                } else {
                    BigDecimal price = gecko.getCoinPrice(coinId, "usd");
                    valueInUsd = (price != null) ? amount.multiply(price) : BigDecimal.ZERO;
                }
            } catch (Exception e) {
                System.err.println("Erro ao converter saldo para USD: " + coinId);
            }

            assets.add(new CoinBalance(coinId, amount, valueInUsd));
            grandTotalUsd = grandTotalUsd.add(valueInUsd);
        }
        return new WalletSummary(grandTotalUsd, assets);
    }

    private void registrarTransacaoSimples(Integer userId, String coinId, BigDecimal amount, OperationType type) {
        Transaction t = new Transaction(null, userId, coinId, amount, type, LocalDateTime.now());
        walletRepository.saveTransaction(t);
    }

    public Map<String, Object> getAdminDashboard(CoinGeckoClient gecko) {
        Map<String, BigDecimal> liquidity = walletRepository.getSystemGlobalLiquidity();
        BigDecimal totalLiquidity = BigDecimal.ZERO;
        Map<String, BigDecimal> detailedLiquidity = new HashMap<>();

        for (Map.Entry<String, BigDecimal> entry : liquidity.entrySet()) {
            BigDecimal price = entry.getKey().equalsIgnoreCase("usd")
                    ? BigDecimal.ONE
                    : gecko.getCoinPrice(entry.getKey(), "usd");

            BigDecimal valueInUsd = entry.getValue().multiply(price != null ? price : BigDecimal.ZERO);
            totalLiquidity = totalLiquidity.add(valueInUsd);
            detailedLiquidity.put(entry.getKey(), valueInUsd);
        }

        return Map.of(
                "totalValueInSystem", totalLiquidity,
                "liquidityByCoin", liquidity,
                "volumeHistory", walletRepository.getGlobalVolumeHistory()
        );
    }
}