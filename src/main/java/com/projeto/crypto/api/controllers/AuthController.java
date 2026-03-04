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
        LoginRequest loginRequest = ctx.bodyAsClass(LoginRequest.class);
        String token = authService.authenticate(loginRequest.email(), loginRequest.password());

        ctx.json(Map.of("token", token));
    }

}
