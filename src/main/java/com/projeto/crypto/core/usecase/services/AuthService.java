package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import com.projeto.crypto.infrastructure.security.PasswordHasher;

public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    public AuthService(UserRepository userRepository, JwtProvider jwtProvider) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    public String authenticate(String email, String password) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário ou senha estão incorretos!"));

        if (!PasswordHasher.checkPassword(password, user.getPassword())) {
            throw new RuntimeException("Senha incorreta!");
        }

        return jwtProvider.generateToken(user);
    }
}
