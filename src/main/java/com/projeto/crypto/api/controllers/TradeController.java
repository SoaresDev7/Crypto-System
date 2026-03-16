package com.projeto.crypto.api.controllers;

import com.projeto.crypto.core.usecase.services.TradeService;
import io.javalin.http.Context;
import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    public void buy(Context ctx) {
        // Proteção contra userId nulo (sessão expirada)
        Integer userId = ctx.attribute("userId");
        if (userId == null) {
            ctx.status(401).result("Usuário não autenticado");
            return;
        }

        var body = ctx.bodyAsClass(Map.class);
        String coinId = (String) body.get("coinId");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());

        // Se baseCurrency for nulo, define "usd" como padrão para evitar NPE no Service
        String baseCurrency = Optional.ofNullable((String) body.get("baseCurrency")).orElse("usd");

        tradeService.buy(userId, coinId, amount, baseCurrency);
        ctx.status(201).json(Map.of("message", "Compra realizada com sucesso"));
    }

    public void sell(Context ctx) {
        Integer userId = ctx.attribute("userId");
        if (userId == null) {
            ctx.status(401).result("Usuário não autenticado");
            return;
        }

        var body = ctx.bodyAsClass(Map.class);
        String coinId = (String) body.get("coinId");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String baseCurrency = Optional.ofNullable((String) body.get("baseCurrency")).orElse("usd");

        tradeService.sell(userId, coinId, amount, baseCurrency);
        ctx.status(200).json(Map.of("message", "Venda realizada com sucesso"));
    }
}