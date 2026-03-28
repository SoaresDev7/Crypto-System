package com.projeto.crypto.infrastructure.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.projeto.crypto.core.domain.entities.User;
import com.projeto.crypto.core.domain.enums.Role;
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
                .withSubject(user.getId().toString())
                .withClaim("role", user.getRole().name())
                .withExpiresAt(new Date(System.currentTimeMillis() + 86400000))
                .sign(algorithm);
    }

    public Role getRoleFromToken(String token) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        var verifier = com.auth0.jwt.JWT.require(algorithm)
                .withIssuer("crypto-system")
                .build();

        DecodedJWT decodedJWT = verifier.verify(token);
        String roleName = decodedJWT.getClaim("role").asString();
        return Role.valueOf(roleName); // Converte a String do token de volta para o Enum Role
    }

    public Integer getUserIdFromToken(String token) {
        Algorithm algorithm = Algorithm.HMAC256(secret);
        var verifier = com.auth0.jwt.JWT.require(algorithm)
                .withIssuer("crypto-system")
                .build();

        DecodedJWT decodedJWT = verifier.verify(token);
        return Integer.parseInt(decodedJWT.getSubject());
    }
}
