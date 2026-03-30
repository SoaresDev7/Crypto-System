package com.projeto.crypto.api.dtos.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CoinMarketDTO(
        String id,
        String symbol,
        String name,
        @JsonProperty("current_price") Double currentPrice,
        @JsonProperty("market_cap") Double marketCap,
        @JsonProperty("price_change_percentage_24h") Double priceChange24h
) {
}
