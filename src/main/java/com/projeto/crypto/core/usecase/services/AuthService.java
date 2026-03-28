package com.projeto.crypto.core.usecase.services;

import com.projeto.crypto.core.domain.entities.User;
import com.projeto.crypto.infrastructure.db.repository.UserRepository;
import com.projeto.crypto.infrastructure.external.notifications.EmailService;
import com.projeto.crypto.infrastructure.security.JwtProvider;
import com.projeto.crypto.infrastructure.security.PasswordHasher;
import com.projeto.crypto.infrastructure.security.ValidationUtils;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.NotFoundResponse;

import java.util.Map;
import java.util.Random;

public class AuthService {

    private final UserRepository userRepository;
    private final JwtProvider jwtProvider;
    private final EmailService emailService;


    public AuthService(UserRepository userRepository, JwtProvider jwtProvider, EmailService emailService) {
        this.userRepository = userRepository;
        this.jwtProvider = jwtProvider;
        this.emailService = emailService;
    }

    // Alterado para retornar um Map com Token e Nome
    public Map<String, String> authenticate(String email, String password) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuário ou senha estão incorretos!"));

        // NOVA VALIDAÇÃO: Bloqueia o login se a conta não estiver ativa
        if (!user.isActive()) {
            throw new RuntimeException("Esta conta ainda não foi ativada.");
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

    public void resetPassword(String email, String code, String newPassword) {
        ValidationUtils.validateEmail(email);
        ValidationUtils.validateAuthCode(code);
        ValidationUtils.validatePassword(newPassword);

        Integer userId = userRepository.validateCode(email, code)
                .orElseThrow(() -> new BadRequestResponse("Código inválido, expirado ou já utilizado."));

        String hashed = PasswordHasher.hashPassword(newPassword);
        userRepository.updatePassword(email, hashed);
        userRepository.markCodeAsUsed(code, userId);
    }

    public void sendRecoveryCode(String email) {
        ValidationUtils.validateEmail(email); // Blindagem contra email inválido

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundResponse("E-mail não encontrado."));

        String code = String.format("%06d", new Random().nextInt(999999));
        Integer userId = Math.toIntExact(user.getId());
        userRepository.saveRecoveryCode(userId, code);
        emailService.sendVerificationCode(email, "Seu código de recuperação é: " + code);
    }
}