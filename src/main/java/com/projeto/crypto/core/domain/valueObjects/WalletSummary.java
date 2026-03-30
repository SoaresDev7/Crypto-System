package com.projeto.crypto.core.domain.valueObjects;

import java.math.BigDecimal;
import java.util.List;

public record WalletSummary(

        BigDecimal totalBalanceUsd,
        List<CoinBalance> assets
) {
}

