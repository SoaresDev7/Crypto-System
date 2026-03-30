package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.entities.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    void update(User user);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    User findById(Integer id);

    List<User> findAllUsers();

    void updateUserStatus(Integer id, boolean active);

    void saveRecoveryCode(Integer userId, String code);

    void updatePassword(String email, String hashedPassword);

    void markCodeAsUsed(String code, Integer userId);

    Optional<Integer> validateCode(String email, String code);
}
