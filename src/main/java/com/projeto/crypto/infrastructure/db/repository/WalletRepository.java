package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.Transaction;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface WalletRepository {

    Optional<BigDecimal> getBalance(Integer userId, String coinId);

    void updateBalance(Integer userId, String coinId, BigDecimal amount);

    void saveTransaction(Integer userId, String coinId, BigDecimal amount, String type);

    List<Transaction> getHistory(Integer userId);

}
