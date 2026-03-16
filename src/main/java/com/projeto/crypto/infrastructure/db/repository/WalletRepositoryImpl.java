package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.OperationType;
import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.infrastructure.db.DbConnection;

import java.math.BigDecimal;
import java.sql.*;
import java.util.*;

public class WalletRepositoryImpl implements WalletRepository {
    @Override
    public Optional<BigDecimal> getBalance(Integer userId, String coinId) {
        String sql = "SELECT balance FROM wallets WHERE user_id = ? AND coin_id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setString(2, coinId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(rs.getBigDecimal("balance"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar saldo", e);
        }

        return Optional.empty();
    }

    @Override
    public void updateBalance(Integer userId, String coinId, BigDecimal amount) {
        String sql = """
                INSERT INTO wallets (user_id, coin_id, balance)
                VALUES (?, ?, ?)
                ON CONFLICT (user_id, coin_id)
                DO UPDATE SET balance = wallets.balance + EXCLUDED.balance
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, coinId);
            stmt.setBigDecimal(3, amount);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar saldo", e);
        }
    }

    @Override
    public void saveTransaction(Transaction transaction) {
        String sql = "INSERT INTO transactions (user_id, coin_id, amount, type, created_at) VALUES (?,?,?,?,?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {


            stmt.setInt(1, transaction.userId());
            stmt.setString(2, transaction.coinId());
            stmt.setBigDecimal(3, transaction.amount());
            stmt.setString(4, transaction.type().toString());
            stmt.setTimestamp(5, Timestamp.valueOf(transaction.createdAt()));
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao registrar a transação", e);
        }
    }

    @Override
    public List<Transaction> getHistory(Integer userId) {
        String sql = "SELECT * FROM transactions WHERE user_id = ? ORDER BY created_at DESC";
        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {


            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                transactions.add(new Transaction(
                        rs.getInt("id"),
                        rs.getInt("user_id"),
                        rs.getString("coin_id"),
                        rs.getBigDecimal("amount"),
                        OperationType.valueOf(rs.getString("type").toUpperCase()),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar histórico", e);
        }

        return transactions;
    }

    @Override
    public Map<String, BigDecimal> findAllBalancesByUser(Integer userId) {
        String sql = "SELECT coin_id, balance FROM wallets WHERE user_id = ?";
        Map<String, BigDecimal> balances = new HashMap<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                balances.put(
                        rs.getString("coin_id"),
                        rs.getBigDecimal("balance")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar saldos do usuário", e);
        }
        return balances;
    }
}

