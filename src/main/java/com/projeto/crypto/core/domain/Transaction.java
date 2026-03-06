package com.projeto.crypto.core.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(
        Integer id,
        Integer userId,
        String coinId,
        BigDecimal amount,
        String type,
        LocalDateTime createdAt) {
}
