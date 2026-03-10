package com.projeto.crypto.infrastructure.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class CoinGeckoClient {

    private final HttpClient httpClient;
    private static final String API_URL = "https://api.coingecko.com/api/v3";

    public CoinGeckoClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }


    public String fetchMarketData() throws Exception {

        String url = API_URL + "/coins/markets?vs_currency=usd&order=market_cap_desc&per_page=10&page=1";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Accept", "application/json")
                .timeout(Duration.ofSeconds(5))
                .GET().build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Falha ao buscar dados do Coin: HTTP " + response.statusCode());

        }

        return response.body();
    }

    public String fetchCoinHistory(String coinId) throws Exception {
        String url = API_URL + "/coins/" + coinId + "/market_chart?vs_currency=usd&days=7";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET().build();

        return httpClient.send(request, HttpResponse.BodyHandlers.ofString()).body();
    }

    public BigDecimal getCoinPrice(String coinId, String vsCurrency) {
        try {
            String url = API_URL + "/simple/price?ids=" + coinId + "&vs_currencies=" + vsCurrency.toLowerCase();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .GET().build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new RuntimeException("Falha ao buscar preço: HTTP " + response.statusCode());
            }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response.body());

            BigDecimal price = new BigDecimal(jsonNode.get(coinId).get(vsCurrency.toLowerCase()).asText());
            return price;
        } catch (Exception e) {
            throw new RuntimeException("Erro ao processar preço da moeda: " + coinId, e);
        }
    }
}
