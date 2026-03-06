package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.List;

public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    public void deposit(Integer userId, String coinId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) throw new IllegalArgumentException("Valor deve ser positivo!");

        walletRepository.updateBalance(userId, coinId, amount);
        walletRepository.saveTransaction(userId, coinId, amount, "DEPOSIT");
    }

    public void withdraw(Integer userId, String coinId, BigDecimal amount) {
        BigDecimal currentBalance = walletRepository.getBalance(userId, coinId).orElse(BigDecimal.ZERO);

        if (currentBalance.compareTo(amount) < 0) {
            throw new IllegalStateException("Saldo insuficiente para a operação!");
        }

        walletRepository.updateBalance(userId, coinId, amount.negate());
        walletRepository.saveTransaction(userId, coinId, amount.negate(), "WITHDRAW");
    }

    public List<Transaction> getUserHistory(Integer userId) {
        return walletRepository.getHistory(userId);
    }
}
