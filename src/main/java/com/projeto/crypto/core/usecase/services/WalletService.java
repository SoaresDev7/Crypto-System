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
import java.util.List;
import java.util.Map;

public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public void deposit(Integer userId, String coinId, BigDecimal amount, OperationType type) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor deve ser positivo!");

        walletRepository.updateBalance(userId, coinId, amount);
        Transaction transaction = new Transaction(null, userId, coinId, amount, type.DEPOSIT, LocalDateTime.now());
        walletRepository.saveTransaction(transaction);
    }

    public void withdraw(Integer userId, String coinId, BigDecimal amount, OperationType type) {
        BigDecimal currentBalance = walletRepository.getBalance(userId, coinId).orElse(BigDecimal.ZERO);

        if (currentBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente para a operação!");
        }

        walletRepository.updateBalance(userId, coinId, amount.negate());
        Transaction transaction = new Transaction(null, userId, coinId, amount.negate(), type.WITHDRAW, LocalDateTime.now());
        walletRepository.saveTransaction(transaction);
    }

    public List<Transaction> getUserHistory(Integer userId) {
        return walletRepository.getHistory(userId);
    }

    public WalletSummary getTotalBalance(Integer userId, CoinGeckoClient gecko) {
        Map<String, BigDecimal> balances = walletRepository.findAllBalancesByUser(userId);

        List<CoinBalance> assets = new ArrayList<>();
        BigDecimal grandBalance = BigDecimal.ZERO;

        for (var entry : balances.entrySet()) {
            String coinId = entry.getKey();
            BigDecimal amount = entry.getValue();
            BigDecimal valueInUsd;

            if (coinId.equalsIgnoreCase("usd")) {
                valueInUsd = amount;
            } else {
                BigDecimal price = gecko.getCoinPrice(coinId, "usd");
                valueInUsd = amount.multiply(price);
            }

            assets.add(new CoinBalance(coinId, amount, valueInUsd));
            grandBalance = grandBalance.add(valueInUsd);
        }

        return new WalletSummary(grandBalance, assets);
    }
}
