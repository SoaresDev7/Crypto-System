package com.projeto.crypto.api.dtos;

import java.math.BigDecimal;
import java.util.List;

public record WalletSummary(

        BigDecimal totalBalanceUsd,
        List<CoinBalance> assets
) {
}

