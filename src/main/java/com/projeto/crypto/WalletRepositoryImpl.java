package com.projeto.crypto;

import com.projeto.crypto.core.domain.Transaction;
import com.projeto.crypto.infrastructure.db.DbConnection;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
    public void saveTransaction(Integer userId, String coinId, BigDecimal amount, String type) {
        String sql = "INSERT INTO transactions (user_id, coin_id, amount, type) VALUES (?,?,?,?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {


            stmt.setInt(1, userId);
            stmt.setString(2, coinId);
            stmt.setBigDecimal(3, amount);
            stmt.setString(4, type);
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
                        rs.getString("type"),
                        rs.getTimestamp("created_at").toLocalDateTime()
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar histórico", e);
        }

        return transactions;
    }
}

