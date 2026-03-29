package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.request.ForgotPasswordRequest;
import com.projeto.crypto.api.dtos.request.LoginRequest;
import com.projeto.crypto.api.dtos.request.ResetPasswordRequest;
import com.projeto.crypto.core.usecase.services.AuthService;
import io.javalin.http.BadRequestResponse;
import io.javalin.http.Context;

import java.util.Map;

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public void login(Context ctx) {

        LoginRequest loginRequest = ctx.bodyAsClass(LoginRequest.class);

        Map<String, String> authResponse = authService.authenticate(loginRequest.email(), loginRequest.password());

        ctx.json(authResponse);
    }

    public void forgotPassword(Context ctx) {
        ForgotPasswordRequest req = ctx.bodyAsClass(ForgotPasswordRequest.class);

        if (req.email() == null || req.email().isBlank()) {
            throw new BadRequestResponse("O e-mail é obrigatório.");
        }
        authService.sendRecoveryCode(req.email());
        ctx.status(200).json(Map.of("message", "Se o e-mail existir, um código foi enviado."));
    }

    public void resetPassword(Context ctx) {
        ResetPasswordRequest req = ctx.bodyAsClass(ResetPasswordRequest.class);

        if (req.email() == null || req.code() == null || req.newPassword() == null) {
            throw new BadRequestResponse("E-mail, código e nova senha são obrigatórios.");
        }
        if (req.code().length() != 6) {
            throw new BadRequestResponse("O código deve ter exatamente 6 dígitos.");
        }
        authService.resetPassword(req.email(), req.code(), req.newPassword());

        ctx.status(200).json(Map.of("message", "Senha alterada com sucesso!"));
    }
}