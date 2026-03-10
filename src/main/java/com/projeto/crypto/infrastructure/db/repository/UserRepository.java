package com.projeto.crypto.infrastructure.db.repository;

import com.projeto.crypto.core.domain.User;

import java.util.Optional;

public interface UserRepository {

    User save(User user);

    void update(User user);

    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    User findById(Integer id);
}
