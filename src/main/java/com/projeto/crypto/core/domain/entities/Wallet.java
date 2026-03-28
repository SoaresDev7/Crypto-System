package com.projeto.crypto.core.domain.entities;

import java.math.BigDecimal;

public record Wallet(
        Integer userId,
        String coinId,
        BigDecimal balance
) {
}