package com.projeto.crypto.infrastructure.security;

import io.javalin.http.BadRequestResponse;

import java.math.BigDecimal;
import java.util.regex.Pattern;

public class ValidationUtils {

    private static final String PWD_REGEX = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    // --- SEGURANÇA E AUTH ---

    public static void validatePassword(String password) {
        if (password == null || !password.matches(PWD_REGEX)) {
            throw new BadRequestResponse("Senha fraca: Mínimo 8 caracteres, com letras maiúsculas, minúsculas e números.");
        }
        if (password.length() > 72) { // Limite do BCrypt
            throw new BadRequestResponse("Senha excessivamente longa.");
        }
    }

    public static void validateEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches() || email.length() > 150) {
            throw new BadRequestResponse("E-mail em formato inválido ou muito longo.");
        }
    }

    public static void validateAuthCode(String code) {
        if (code == null || !code.matches("\\d{6}")) {
            throw new BadRequestResponse("O código de verificação deve conter exatamente 6 dígitos numéricos.");
        }
    }

    // --- USUÁRIO E ADMIN ---

    public static void validateUserName(String name) {
        if (name == null || name.trim().length() < 3 || name.length() > 100) {
            throw new BadRequestResponse("O nome deve ter entre 3 e 100 caracteres.");
        }
        // Proteção simples contra scripts (XSS)
        if (name.contains("<") || name.contains(">")) {
            throw new BadRequestResponse("O nome contém caracteres inválidos.");
        }
    }

    public static void validateId(Integer id) {
        if (id == null || id <= 0) {
            throw new BadRequestResponse("ID inválido fornecido.");
        }
    }

    // --- FINANCEIRO (WALLET E TRADES) ---

    public static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestResponse("O valor da operação deve ser maior que zero.");
        }
        // Impedir números astronômicos que quebrem a lógica (Ex: 1 Trilhão)
        if (amount.compareTo(new BigDecimal("1000000000000")) > 0) {
            throw new BadRequestResponse("Valor excede o limite permitido por transação.");
        }
        // Validar precisão (Cripto costuma usar 8 casas)
        if (amount.scale() > 8) {
            throw new BadRequestResponse("O valor não pode ter mais de 8 casas decimais.");
        }
    }

    public static void validateCoinId(String coinId) {
        if (coinId == null || coinId.trim().isEmpty() || coinId.length() > 20) {
            throw new BadRequestResponse("Identificador de moeda inválido.");
        }
    }

    public static void validateBalance(BigDecimal currentBalance, BigDecimal amountToWithdraw) {
        if (currentBalance.compareTo(amountToWithdraw) < 0) {
            throw new BadRequestResponse("Saldo insuficiente para realizar esta operação.");
        }
    }
}