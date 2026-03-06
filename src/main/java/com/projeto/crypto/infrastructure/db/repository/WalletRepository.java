package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.core.domain.Wallet;
import java.util.List;
import java.util.Optional;

public interface WalletRepository {
    // Procura a carteira de um utilizador para uma moeda específica (ex: BRL, BTC)
    Optional<Wallet> findByUserIdAndCurrency(Long userId, String currencyCode);

    // Guarda ou atualiza o saldo da carteira
    void saveOrUpdate(Wallet wallet);

    // Regista uma nova transação no histórico
    void saveTransaction(Transaction transaction);

    // (Opcional) Procura todas as carteiras de um utilizador
    List<Wallet> findAllByUserId(Long userId);
}