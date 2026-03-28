package com.projeto.crypto.api.dtos.response;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CoinHistoryDTO(
        List<List<Double>> prices
) {
}
