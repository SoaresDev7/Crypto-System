package com.projeto.crypto.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.projeto.crypto.core.domain.User;
import io.github.cdimascio.dotenv.Dotenv;

import java.util.Date;

public class JwtProvider {

    private final String secret;

    public JwtProvider() {
        Dotenv dotenv = Dotenv.load();
        this.secret = dotenv.get("JWT_SECRET");

        if (this.secret == null || this.secret.isEmpty()) {
            throw new RuntimeException("ERRO FATAL: A variável JWT_SECRET não foi encontrada no arquivo .env!");
        }
    }

    public String generateToken(User user) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        return JWT.create()
                .withIssuer("crypto-system")
                .withSubject(user.getEmail())
                .withClaim("role", user.getRole().name())
                .withExpiresAt(new Date(System.currentTimeMillis() + 86400000))
                .sign(algorithm);
    }
}
