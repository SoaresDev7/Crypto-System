package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.WalletSummary;
import com.projeto.crypto.core.domain.OperationType;
import com.projeto.crypto.core.usecase.services.WalletService;
import com.projeto.crypto.infrastructure.external.CoinGeckoClient;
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

        walletService.deposit(userId, coinId, amount, OperationType.DEPOSIT);
        ctx.status(204);
    }

    public void withdraw(Context ctx) {
        Integer userId = ctx.attribute("userId");
        String coinId = ctx.queryParam("coinId");
        BigDecimal amount = new BigDecimal(ctx.queryParam("amount"));
        walletService.withdraw(userId, coinId, amount, OperationType.WITHDRAW);
        ctx.status(204);
    }

    public void getSummary(Context ctx) {
        Integer userId = ctx.attribute("userId");
        WalletSummary summary = walletService.getTotalBalance(userId, new CoinGeckoClient());
        ctx.json(summary);
    }
}
