package com.projeto.crypto.core.domain;

import java.math.BigDecimal;

public record Wallet(
        Integer userId,
        String coinId,
        BigDecimal balance
) {
}