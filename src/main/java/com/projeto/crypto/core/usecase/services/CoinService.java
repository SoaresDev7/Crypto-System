package com.projeto.crypto.core.usecase.services;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.crypto.api.dtos.response.CoinMarketDTO;
import com.projeto.crypto.infrastructure.external.clients.CoinGeckoClient;

import java.util.List;

public class CoinService {

    private final CoinGeckoClient client;
    private final ObjectMapper mapper;

    public CoinService(CoinGeckoClient client) {
        this.client = client;
        this.mapper = new ObjectMapper();
    }

    public List<CoinMarketDTO> getTopCoins() {
        try {
            String json = client.fetchMarketData();
            return mapper.readValue(json, new TypeReference<List<CoinMarketDTO>>() {
            });
        } catch (Exception e) {
            throw new RuntimeException("Erro no processamento dos dados do mercado de cripto", e);
        }
    }
}
