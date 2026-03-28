package com.projeto.crypto.api.controllers;

import com.projeto.crypto.api.dtos.request.WalletOperationRequest;
import com.projeto.crypto.core.domain.valueObjects.WalletSummary;
import com.projeto.crypto.core.usecase.services.WalletService;
import com.projeto.crypto.infrastructure.db.jdbc.NotificationRepository;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import io.javalin.http.Context;

public class WalletController {

    private final WalletService walletService;
    private final CoinGeckoClient geckoClient;
    private final NotificationRepository notificationRepository;

    public WalletController(WalletService walletService, CoinGeckoClient geckoClient, NotificationRepository notificationRepository) {
        this.walletService = walletService;
        this.geckoClient = geckoClient;
        this.notificationRepository = notificationRepository;
    }

    public void getHistory(Context ctx) {
        Integer userId = ctx.attribute("userId");
        ctx.json(walletService.getUserHistory(userId));
    }

    public void deposit(Context ctx) {
        Integer userId = ctx.attribute("userId");
        WalletOperationRequest request = ctx.bodyAsClass(WalletOperationRequest.class);

        // Mantendo currencyCode() conforme o seu record original
        walletService.deposit(userId, request.currencyCode(), request.amount());
        notificationRepository.create(userId, "Depósito de $" + request.amount() + " confirmado com sucesso!");
        ctx.status(201).json("Depósito realizado com sucesso");
    }

    public void withdraw(Context ctx) {
        Integer userId = ctx.attribute("userId");
        WalletOperationRequest request = ctx.bodyAsClass(WalletOperationRequest.class);

        // Mantendo currencyCode() conforme o seu record original
        walletService.withdraw(userId, request.currencyCode(), request.amount());
        notificationRepository.create(userId, "Saque de $" + request.amount() + " confirmado com sucesso!");
        ctx.status(200).json("Saque realizado com sucesso");
    }

    public void getSummary(Context ctx) {
        Integer userId = ctx.attribute("userId");
        WalletSummary summary = walletService.getTotalBalance(userId, this.geckoClient);
        ctx.json(summary);
    }
}