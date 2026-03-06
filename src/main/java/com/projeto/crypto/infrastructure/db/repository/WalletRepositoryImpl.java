package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.core.domain.Wallet;
import com.projeto.crypto.core.domain.TransactionType;
import com.projeto.crypto.infrastructure.db.DbConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class WalletRepositoryImpl implements WalletRepository {
    private static final Logger logger = LoggerFactory.getLogger(WalletRepositoryImpl.class);

    @Override
    public Optional<Wallet> findByUserIdAndCurrency(Long userId, String currencyCode) {
        String sql = "SELECT * FROM wallets WHERE user_id = ? AND currency_code = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            stmt.setString(2, currencyCode.toUpperCase());

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Wallet(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getString("currency_code"),
                            rs.getBigDecimal("balance")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar carteira: user={}, currency={}", userId, currencyCode, e);
        }
        return Optional.empty();
    }

    @Override
    public void saveOrUpdate(Wallet wallet) {
        // Upsert: Tenta inserir, se já existir o par (user, currency), atualiza o saldo
        String sql = """
            INSERT INTO wallets (user_id, currency_code, balance) 
            VALUES (?, ?, ?)
            ON CONFLICT (user_id, currency_code) 
            DO UPDATE SET balance = EXCLUDED.balance, updated_at = CURRENT_TIMESTAMP
        """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, wallet.getUserId());
            stmt.setString(2, wallet.getCurrencyCode());
            stmt.setBigDecimal(3, wallet.getBalance());

            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Erro ao salvar/atualizar carteira para o utilizador {}", wallet.getUserId(), e);
            throw new RuntimeException("Erro ao processar saldo no banco de dados");
        }
    }

    @Override
    public void saveTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (user_id, type, currency_code, amount, price_at_time) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, transaction.getUserId());
            stmt.setString(2, transaction.getType().name());
            stmt.setString(3, transaction.getCurrencyCode());
            stmt.setBigDecimal(4, transaction.getAmount());
            stmt.setBigDecimal(5, transaction.getPriceAtTime());

            stmt.executeUpdate();
        } catch (SQLException e) {
            logger.error("Erro ao registar transação para o utilizador {}", transaction.getUserId(), e);
            throw new RuntimeException("Erro ao salvar histórico de transação");
        }
    }

    @Override
    public List<Wallet> findAllByUserId(Long userId) {
        List<Wallet> wallets = new ArrayList<>();
        String sql = "SELECT * FROM wallets WHERE user_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    wallets.add(new Wallet(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getString("currency_code"),
                            rs.getBigDecimal("balance")
                    ));
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao listar carteiras do utilizador {}", userId, e);
        }
        return wallets;
    }
}