package com.projeto.crypto.core.domain.entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.projeto.crypto.core.domain.enums.OperationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Transaction(
        Integer id,
        Integer userId,
        String coinId,
        BigDecimal amount,
        OperationType type,
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt) {

}
