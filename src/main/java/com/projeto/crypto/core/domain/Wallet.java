package com.projeto.crypto.core.domain;

import com.projeto.crypto.core.exceptions.DomainException;
import java.math.BigDecimal;

public class Wallet {
    private Long id;
    private Long userId;
    private String currencyCode;
    private BigDecimal balance;

    // Construtor para novas carteiras
    public Wallet(Long userId, String currencyCode) {
        this.userId = userId;
        this.currencyCode = currencyCode.toUpperCase();
        this.balance = BigDecimal.ZERO;
    }

    // Construtor completo para o Repositório ler do banco
    public Wallet(Long id, Long userId, String currencyCode, BigDecimal balance) {
        this.id = id;
        this.userId = userId;
        this.currencyCode = currencyCode;
        this.balance = balance;
    }

    public void deposit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("O valor do depósito deve ser positivo.");
        }
        this.balance = this.balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainException("O valor do saque deve ser positivo.");
        }
        // GARANTIA: Saldo nunca pode ser negativo
        if (this.balance.compareTo(amount) < 0) {
            throw new DomainException("Saldo insuficiente na carteira " + currencyCode);
        }
        this.balance = this.balance.subtract(amount);
    }

    // Getters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getCurrencyCode() { return currencyCode; }
    public BigDecimal getBalance() { return balance; }
}