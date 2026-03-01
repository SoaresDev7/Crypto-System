package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.request.CreateUserRequest;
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
        ctx.status(HttpStatus.CREATED).result("Usuário criado com sucesso!");
    }
}
