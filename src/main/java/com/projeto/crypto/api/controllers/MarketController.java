package com.projeto.crypto.api.controllers;

import com.projeto.crypto.core.usecase.services.CoinService;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;
import io.javalin.http.Context;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MarketController {
    private static final Logger logger = LoggerFactory.getLogger(MarketController.class);
    private final CoinService coinService;
    private final CoinGeckoClient geckoClient;

    public MarketController(CoinService coinService, CoinGeckoClient geckoClient) {
        this.coinService = coinService;
        this.geckoClient = geckoClient;
    }

    public void getTopCoins(Context ctx) {
        try {
            ctx.json(coinService.getTopCoins());
        } catch (Exception e) {
            logger.error("Erro ao buscar as top coins", e);
            ctx.status(503).result("Serviço de mercado fora do ar no momento.");
        }
    }

    public void getHistory(Context ctx) {
        try {
            String id = ctx.pathParam("id");
            String historyJson = geckoClient.fetchCoinHistory(id);
            ctx.result(historyJson).contentType("application/json");
        } catch (Exception e) {
            logger.error("Erro ao buscar histórico da moeda: {}", ctx.pathParam("id"), e);
            ctx.status(404).result("Moeda não encontrada ou o histórico está indisponível.");
        }
    }
}
