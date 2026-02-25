package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.App;
import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.infrastructure.db.DbConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public class UserRepositoryImpl implements UserRepository {

    private static final Logger logger = LoggerFactory.getLogger(App.class);

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users (username, email, password_hash, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setString(4, user.getRole().name());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuário no Postgres", e);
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
                User user = new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("password"),
                        Role.valueOf(rs.getString("role"))
                );
                return Optional.of(user);
            }

        } catch (SQLException e) {
            throw new RuntimeException("ERRO AO BUSCAR USUÁRIO", e);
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
                logger.debug("Executando query para o email: {}", email);
                if (rs.next()) {
                    User user = new User(
                            rs.getLong("id"),
                            rs.getString("username"),
                            rs.getString("email"),
                            rs.getString("password_hash"),
                            Role.valueOf(rs.getString("role"))
                    );
                    logger.debug("Usuário encontrado: {}", rs.getString("email"));
                    return Optional.of(user);
                }
            }
        } catch (SQLException e) {
            logger.error("Erro ao buscar usuário por e-mail: {}", email, e);
            throw new RuntimeException("Erro interno no banco de dados");
        }

        return Optional.empty();
    }
}
