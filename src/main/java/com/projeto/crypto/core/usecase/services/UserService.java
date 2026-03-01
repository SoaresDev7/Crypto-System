package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.Role;
import com.projeto.crypto.core.domain.User;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.security.PasswordHasher;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void execute(String username, String email, String password) {

        String hash = PasswordHasher.hashPassword(password);

        User newUser = new User(null, username, email, hash, Role.USER);
        userRepository.save(newUser);
    }
}
