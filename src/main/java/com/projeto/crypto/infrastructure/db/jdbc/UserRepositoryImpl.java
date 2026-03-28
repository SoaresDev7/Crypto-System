package com.projeto.crypto.infrastructure.db.jdbc;

import com.projeto.crypto.core.domain.entities.User;
import com.projeto.crypto.core.domain.enums.Role;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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
            //Lembrar de remodelar esse método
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

    @Override
    public List<User> findAllUsers() {
        String sql = "SELECT id, username, email, role, is_active FROM users ORDER BY id ASC";
        List<User> users = new ArrayList<>();

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                users.add(new User(
                        rs.getLong("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        null,
                        Role.valueOf(rs.getString("role")),
                        rs.getBoolean("is_active"),
                        null
                ));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuários: " + e.getMessage());
        }

        return users;
    }

    @Override
    public void updateUserStatus(Integer id, boolean active) {
        String sql = "UPDATE users SET is_active = ? WHERE id = ?";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, active);
            stmt.setLong(2, id);

            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new RuntimeException("Usuário não encontrado para atualizar status.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar status do usuário: " + e.getMessage(), e);

        }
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

    @Override
    public void saveRecoveryCode(Integer userId, String code) {
        String sql = "INSERT INTO auth_codes (user_id, code, expires_at) VALUES (?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, code);
            stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now().plusMinutes(15)));
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void updatePassword(String email, String hashedPassword) {
        String sql = "UPDATE users SET password_hash = ? WHERE email = ?";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, hashedPassword);
            stmt.setString(2, email);

            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated == 0) {
                throw new RuntimeException("Usuário não encontrado para atualizar a senha.");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar senha no banco: " + e.getMessage(), e);
        }
    }

    @Override
    public void markCodeAsUsed(String code, Integer userId) {

        String sql = "UPDATE auth_codes SET used = TRUE WHERE code = ? AND user_id = ? AND used = FALSE";

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);
            stmt.setInt(2, userId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao invalidar o código de autenticação: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Integer> validateCode(String email, String code) {
        String sql = """
                    SELECT c.user_id 
                    FROM auth_codes c 
                    JOIN users u ON c.user_id = u.id 
                    WHERE u.email = ? 
                      AND c.code = ? 
                      AND c.used = FALSE 
                      AND c.expires_at > NOW() 
                    LIMIT 1
                """;

        try (Connection conn = DbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            stmt.setString(2, code);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getInt("user_id"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao validar código: " + e.getMessage(), e);
        }
        return Optional.empty();
    }
}