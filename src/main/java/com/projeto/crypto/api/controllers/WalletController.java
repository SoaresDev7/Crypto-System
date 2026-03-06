package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.request.WalletOperationRequest;
import com.projeto.crypto.core.usecase.services.WalletService;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;

import java.util.Map;

public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // Retorna o saldo de uma moeda específica
    public void getBalance(Context ctx) {
        Long userId = ctx.attribute("userId"); // Pegamos o ID injetado pelo filtro de segurança
        String currency = ctx.queryParam("currency");

        if (currency == null) {
            ctx.status(HttpStatus.BAD_REQUEST).result("O parâmetro 'currency' é obrigatório.");
            return;
        }

        var balance = walletService.getBalance(userId, currency);
        ctx.json(Map.of("currency", currency, "balance", balance));
    }

    public void deposit(Context ctx) {
        Long userId = ctx.attribute("userId");
        var req = ctx.bodyAsClass(WalletOperationRequest.class);

        walletService.deposit(userId, req.currencyCode(), req.amount());
        ctx.status(HttpStatus.OK).result("Depósito realizado com sucesso!");
    }

    public void withdraw(Context ctx) {
        Long userId = ctx.attribute("userId");
        var req = ctx.bodyAsClass(WalletOperationRequest.class);

        try {
            walletService.withdraw(userId, req.currencyCode(), req.amount());
            ctx.status(HttpStatus.OK).result("Saque realizado com sucesso!");
        } catch (RuntimeException e) {
            ctx.status(HttpStatus.BAD_REQUEST).result(e.getMessage());
        }
    }
}