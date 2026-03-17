package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.request.LoginRequest;
import com.projeto.crypto.core.usecase.services.AuthService;
import io.javalin.http.Context;

import java.util.Map;

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    public void login(Context ctx) {

        // 1. Pega os dados do corpo da requisição (JSON)
        LoginRequest loginRequest = ctx.bodyAsClass(LoginRequest.class);

        // 2. Chama o serviço que faz tudo de uma vez (Autentica, gera token e busca nome)
        Map<String, String> authResponse = authService.authenticate(loginRequest.email(), loginRequest.password());

        // 3. Envia o Map (contendo "token" e "username") direto para o frontend
        ctx.json(authResponse);
    }
}