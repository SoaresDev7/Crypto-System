package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import com.projeto.crypto.infrastructure.security.PasswordHasher;
import java.util.Map;

public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;

    public AuthService(UserRepository userRepository, JwtProvider jwtProvider) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
    }

    // Alterado para retornar um Map com Token e Nome
    public Map<String, String> authenticate(String email, String password) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário ou senha estão incorretos!"));

        if (!PasswordHasher.checkPassword(password, user.getPassword())) {
            throw new RuntimeException("Senha incorreta!");
        }

        String token = jwtProvider.generateToken(user);

        // Retornamos os dois dados juntos
        return Map.of(
                "token", token,
                "username", user.getUsername() // Pega o nome real do banco de dados
        );
    }
}