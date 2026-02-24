package com.projeto.crypto.core.domain;

import java.util.Optional;

public interface UserRepository {

    void save(User user);
    Optional<User> findByUsername(String username);
}
