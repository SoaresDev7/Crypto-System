package com.projeto.crypto.api.controllers;

import com.projeto.crypto.core.usecase.services.WalletService;
import io.javalin.http.Context;

import java.math.BigDecimal;

public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    public void getHistory(Context ctx) {
        Integer userId = ctx.attribute("userId");
        ctx.json(walletService.getUserHistory(userId));
    }

    public void deposit(Context ctx) {
        Integer userId = ctx.attribute("userId");
        String coinId = ctx.queryParam("coinId");
        BigDecimal amount = new BigDecimal(ctx.queryParam("amount"));

        walletService.deposit(userId, coinId, amount);
        ctx.status(204);
    }

    public void withdraw(Context ctx) {
        Integer userId = ctx.attribute("userId");
        String coinId = ctx.queryParam("coinId");
        BigDecimal amount = new BigDecimal(ctx.queryParam("amount"));
        walletService.withdraw(userId, coinId, amount);
        ctx.status(204);
    }
}
