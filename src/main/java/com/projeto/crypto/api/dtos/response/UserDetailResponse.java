package com.projeto.crypto.api.dtos.response;

import com.projeto.crypto.core.domain.User;

import java.math.BigDecimal;
import java.util.Map;

public record UserDetailResponse(
        User user,
        Map<String, BigDecimal> balances
) {
}
