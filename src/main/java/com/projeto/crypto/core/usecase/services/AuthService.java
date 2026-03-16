package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.db.repository.WalletRepository;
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

        // NOVA VALIDAÇÃO: Bloqueia o login se a conta não estiver ativa
        if (!user.isActive()) {
            throw new RuntimeException("Esta conta ainda não foi ativada. Por favor, insira o código enviado para o seu e-mail!");
        }

        if (!PasswordHasher.checkPassword(password, user.getPassword())) {
            throw new RuntimeException("Senha incorreta!");
        }

        String token = jwtProvider.generateToken(user);

        // Mantemos o retorno exatamente como estava para não quebrar o Controller ou o Frontend
        return Map.of(
                "token", token,
                "username", user.getUsername()
        );
    }
}