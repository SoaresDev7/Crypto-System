package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.core.domain.TransactionType;
import com.projeto.crypto.core.domain.Wallet;
import com.projeto.crypto.core.exceptions.DomainException;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.List;

public class WalletService {

    private final WalletRepository walletRepository;

    public WalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    // Retorna todas as carteiras de um utilizador (BRL, BTC, etc)
    public List<Wallet> listUserWallets(Long userId) {
        return walletRepository.findAllByUserId(userId);
    }

    // Realiza um depósito
    public void deposit(Long userId, String currencyCode, BigDecimal amount) {
        // 1. Procura a carteira existente ou cria uma nova se não existir (Upsert)
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, currencyCode)
                .orElse(new Wallet(userId, currencyCode));

        // 2. Aplica a regra de negócio de depósito (valida se valor > 0)
        wallet.deposit(amount);

        // 3. Persiste o novo saldo
        walletRepository.saveOrUpdate(wallet);

        // 4. Regista a transação no histórico
        // Nota: priceAtTime pode ser null para depósitos diretos em BRL ou fixado
        Transaction transaction = new Transaction(userId, TransactionType.DEPOSIT, currencyCode, amount, null);
        walletRepository.saveTransaction(transaction);
    }

    // Realiza um saque
    public void withdraw(Long userId, String currencyCode, BigDecimal amount) {
        // 1. Procura a carteira (Deve existir para poder sacar)
        Wallet wallet = walletRepository.findByUserIdAndCurrency(userId, currencyCode)
                .orElseThrow(() -> new DomainException("Carteira não encontrada para a moeda: " + currencyCode));

        // 2. Aplica a regra de negócio de saque (valida se valor > 0 e se há saldo)
        wallet.withdraw(amount);

        // 3. Atualiza o saldo no banco de dados
        walletRepository.saveOrUpdate(wallet);

        // 4. Regista a transação no histórico
        Transaction transaction = new Transaction(userId, TransactionType.WITHDRAW, currencyCode, amount, null);
        walletRepository.saveTransaction(transaction);
    }

    // Consulta o saldo de uma moeda específica
    public BigDecimal getBalance(Long userId, String currencyCode) {
        return walletRepository.findByUserIdAndCurrency(userId, currencyCode)
                .map(Wallet::getBalance)
                .orElse(BigDecimal.ZERO);
    }
}