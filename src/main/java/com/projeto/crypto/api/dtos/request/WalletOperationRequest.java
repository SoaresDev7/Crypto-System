package com.projeto.crypto.api.dtos.request;

import java.math.BigDecimal;

public record WalletOperationRequest(
        String currencyCode,
        BigDecimal amount
) {}