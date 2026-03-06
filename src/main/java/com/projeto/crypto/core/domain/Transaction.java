package com.projeto.crypto.core.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private Long id;
    private Long userId;
    private TransactionType type;
    private String currencyCode;
    private BigDecimal amount;
    private BigDecimal priceAtTime;
    private LocalDateTime createdAt;

    public Transaction(Long userId, TransactionType type, String currencyCode, BigDecimal amount, BigDecimal priceAtTime) {
        this.userId = userId;
        this.type = type;
        this.currencyCode = currencyCode;
        this.amount = amount;
        this.priceAtTime = priceAtTime;
        this.createdAt = LocalDateTime.now();
    }

    // Getters para o Repositório
    public Long getUserId() { return userId; }
    public TransactionType getType() { return type; }
    public String getCurrencyCode() { return currencyCode; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getPriceAtTime() { return priceAtTime; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}