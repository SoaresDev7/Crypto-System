package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.entities.Transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface WalletRepository {

    Optional<BigDecimal> getBalance(Integer userId, String coinId);

    void updateBalance(Integer userId, String coinId, BigDecimal amount);

    void saveTransaction(Transaction transaction);

    List<Transaction> getHistory(Integer userId);

    Map<String, BigDecimal> findAllBalancesByUser(Integer userId);

    Map<String, BigDecimal> getSystemGlobalLiquidity();

    Map<LocalDate, BigDecimal> getGlobalVolumeHistory();


}
