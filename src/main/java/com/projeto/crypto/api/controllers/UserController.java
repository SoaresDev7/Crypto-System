package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.request.CreateUserRequest;
import com.projeto.crypto.api.dtos.request.VerifyRequest;
import com.projeto.crypto.core.usecase.services.UserService;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public void register(Context ctx) {
        var req = ctx.bodyAsClass(CreateUserRequest.class);
        userService.execute(req.username(), req.email(), req.password());
        ctx.status(HttpStatus.CREATED).result("Usuário criado com sucesso! Verifique o console para o código de ativação.");
    }

    public void verifyEmail(Context ctx) {
        // Agora lemos o JSON { "email": "...", "code": "..." }
        var req = ctx.bodyAsClass(VerifyRequest.class);

        if (req.email() == null || req.code() == null) {
            ctx.status(HttpStatus.BAD_REQUEST).result("Email e código de verificação são obrigatórios.");
            return;
        }

        try {
            userService.activateUser(req.email(), req.code());
            ctx.status(HttpStatus.OK).result("Sua conta foi ativada com sucesso!");
        } catch (RuntimeException e) {
            // Se o código estiver errado ou expirado, o Service lança a exceção
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        }
    }
}