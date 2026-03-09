package com.projeto.crypto.api.dtos.request;

import java.math.BigDecimal;

public record TradeRequest(
        String coinId,
        BigDecimal amount,
        String baseCurrency
) {
}
