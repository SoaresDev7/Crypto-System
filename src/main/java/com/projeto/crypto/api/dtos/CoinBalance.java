package com.projeto.crypto.api.dtos;

import java.math.BigDecimal;

public record CoinBalance(
        String coinId,
        BigDecimal amount,
        BigDecimal valueInUsd
) {
}
