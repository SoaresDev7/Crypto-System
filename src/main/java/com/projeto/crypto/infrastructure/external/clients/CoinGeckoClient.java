package com.projeto.crypto.infrastructure.external.clients;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CoinGeckoClient {

    private final HttpClient httpClient;
    private static final String API_URL = "https://api.coingecko.com/api/v3";

    // CACHE STORAGE
    private static final Map<String, BigDecimal> priceCache = new ConcurrentHashMap<>();
    private static final Map<String, Long> lastUpdateCache = new ConcurrentHashMap<>();
    private static final long CACHE_DURATION_MS = 60000; // 1 minuto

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
        // 1. Normalização de parâmetros para evitar erros de busca
        if (vsCurrency == null || vsCurrency.isBlank()) vsCurrency = "usd";
        if (coinId == null || coinId.isBlank()) throw new IllegalArgumentException("O ID da moeda não pode ser nulo");

        String vsCurrencyLower = vsCurrency.toLowerCase();
        String cacheKey = coinId.toLowerCase() + "_" + vsCurrencyLower;
        long currentTime = System.currentTimeMillis();

        // 2. Verificar Cache Válido (Performance)
        if (priceCache.containsKey(cacheKey)) {
            Long lastUpdate = lastUpdateCache.get(cacheKey);
            if (lastUpdate != null && (currentTime - lastUpdate) < CACHE_DURATION_MS) {
                return priceCache.get(cacheKey);
            }
        }

        // 3. Chamada à API
        try {
            String url = API_URL + "/simple/price?ids=" + coinId.toLowerCase() + "&vs_currencies=" + vsCurrencyLower;
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Accept", "application/json")
                    .timeout(Duration.ofSeconds(5))
                    .GET().build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            // Se a API retornar erro (como 429), tenta usar o cache mesmo expirado
            if (response.statusCode() != 200) {
                if (priceCache.containsKey(cacheKey)) {
                    System.err.println("WARN: API CoinGecko retornou " + response.statusCode() + ". Usando cache expirado.");
                    return priceCache.get(cacheKey);
                }
                throw new RuntimeException("Falha na API CoinGecko: HTTP " + response.statusCode());
            }

            // 4. Parsing Seguro do JSON (Evita NullPointerException)
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(response.body());

            // Verifica se o objeto da moeda existe E se o campo do preço dentro dele existe
            if (jsonNode != null && jsonNode.has(coinId) && jsonNode.get(coinId).has(vsCurrencyLower)) {
                BigDecimal price = new BigDecimal(jsonNode.get(coinId).get(vsCurrencyLower).asText());

                // 5. Atualiza o Cache
                priceCache.put(cacheKey, price);
                lastUpdateCache.put(cacheKey, currentTime);

                return price;
            } else {
                // Se o ID da moeda estiver errado ou não vier no JSON
                if (priceCache.containsKey(cacheKey)) {
                    return priceCache.get(cacheKey);
                }
                throw new RuntimeException("Moeda não encontrada ou formato de resposta inválido: " + coinId);
            }

        } catch (Exception e) {
            // Fallback final: em caso de timeout, falta de internet ou erro de parse, tenta o cache uma última vez
            System.err.println("Erro ao processar preço: " + e.getMessage());
            if (priceCache.containsKey(cacheKey)) {
                return priceCache.get(cacheKey);
            }
            throw new RuntimeException("Erro de conexão e sem dados em cache para: " + coinId, e);
        }
    }
}