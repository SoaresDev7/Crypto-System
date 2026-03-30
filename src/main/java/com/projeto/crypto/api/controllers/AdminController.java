package com.projeto.crypto.api.controllers;

import com.projeto.crypto.core.usecase.services.UserService;
import com.projeto.crypto.core.usecase.services.WalletService;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import io.javalin.http.Context;

import java.util.Map;

public class AdminController {

    private final UserService userService;
    private final WalletService walletService;
    private final CoinGeckoClient geckoClient;

    public AdminController(UserService userService, WalletService walletService, CoinGeckoClient geckoClient) {
        this.userService = userService;
        this.walletService = walletService;
        this.geckoClient = geckoClient;
    }

    public void listUsers(Context ctx) {
        ctx.json(userService.findAll());
    }

    public void toggleStatus(Context ctx) {
        Integer id = Integer.parseInt(ctx.pathParam("id"));
        Integer adminId = ctx.attribute("userId");
        Map<String, Boolean> body = ctx.bodyAsClass(Map.class);

        userService.setUserStatus(id, adminId, body.get("active"));
        ctx.status(204);
    }

    public void getUserDetails(Context ctx) {
        Integer id = Integer.parseInt(ctx.pathParam("id"));
        ctx.json(userService.getUserFullProfile(id));
    }

    public void getGlobalSts(Context ctx) {
        ctx.json(walletService.getAdminDashboard(this.geckoClient));
    }
}
