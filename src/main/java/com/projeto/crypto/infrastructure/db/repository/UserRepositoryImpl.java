package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.infrastructure.db.DbConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {

    private static final Logger logger = LoggerFactory.getLogger(UserRepositoryImpl.class);


    @Override
    public User save(User user) {
        String sql = "INSERT INTO users (username, email, password_hash, role, is_active, verification_code) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword()); // passwordHash
            stmt.setString(4, user.getRole().name());
            stmt.setBoolean(5, user.isActive());
            stmt.setString(6, user.getVerificationCode());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Falha ao criar usuário, nenhuma linha afetada.");
            }

            // Recupera o ID gerado pelo Postgres
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    Long id = generatedKeys.getLong(1);
                    // Retorna um novo objeto User usando o construtor completo com o ID
                    return new User(id, user.getUsername(), user.getEmail(), user.getPassword(),
                            user.getRole(), user.isActive(), user.getVerificationCode());
                } else {
                    throw new SQLException("Falha ao criar usuário, nenhum ID obtido.");
                }
            }

        } catch (SQLException e) {
            logger.error("Erro ao salvar usuário no Postgres", e);
            throw new RuntimeException("Erro interno no banco de dados");
        }
    }

    @Override
    public void update(User user) {
        String sql = "UPDATE users SET is_active = ?, verification_code = ? WHERE id = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, user.isActive());
            stmt.setString(2, user.getVerificationCode());
            stmt.setLong(3, user.getId());

            stmt.executeUpdate();
            logger.info("Usuário {} atualizado com sucesso (Ativo: {})", user.getEmail(), user.isActive());

        } catch (SQLException e) {
            logger.error("Erro ao atualizar usuário id: {}", user.getId(), e);
            throw new RuntimeException("Erro ao atualizar dados do usuário");
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return Optional.of(mapResultSetToUser(rs));
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERRO AO BUSCAR USUÁRIO POR USERNAME", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToUser(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar usuário por e-mail: {}", email, e);
            throw new RuntimeException("Erro interno no banco de dados");
        }
        return Optional.empty();
    }

    @Override
    public User findById(Integer id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password_hash"),
                        Role.valueOf(rs.getString("role")),
                        rs.getBoolean("is_active"),
                        rs.getString("verification_code")
                );
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuário por ID", e);
        }
        return null;

    }

    // Helper method para evitar duplicação de mapeamento
    private User mapResultSetToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("password_hash"), // Nome correto da coluna no V1
                Role.valueOf(rs.getString("role")),
                rs.getBoolean("is_active"),    // Nova coluna Issue 4
                rs.getString("verification_code") // Nova coluna Issue 4
        );
    }
}