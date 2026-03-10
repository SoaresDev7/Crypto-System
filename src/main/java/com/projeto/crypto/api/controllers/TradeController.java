package com.projeto.crypto.api.controllers;

import com.projeto.crypto.core.usecase.services.TradeService;
import io.javalin.http.Context;

import java.math.BigDecimal;
import java.util.Map;

public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    public void buy(Context ctx) {
        Integer userId = ctx.attribute("userId");

        var body = ctx.bodyAsClass(Map.class);
        String coinId = (String) body.get("coinId");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String baseCurrency = (String) body.get("baseCurrency");

        tradeService.buy(userId, coinId, amount, baseCurrency);
        ctx.status(201).result("Compra realizada com sucesso");
    }

    public void sell(Context ctx) {
        Integer userId = ctx.attribute("userId");

        var body = ctx.bodyAsClass(Map.class);
        String coinId = (String) body.get("coinId");
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String baseCurrency = (String) body.get("baseCurrency");
        tradeService.sell(userId, coinId, amount, baseCurrency);

        ctx.status(200).result("Venda realizada com sucesso");
    }

}
