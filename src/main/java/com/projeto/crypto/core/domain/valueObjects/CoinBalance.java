package com.projeto.crypto.core.domain.valueObjects;

import java.math.BigDecimal;

public record CoinBalance(
        String coinId,
        BigDecimal amount,
        BigDecimal valueInUsd
) {
}
