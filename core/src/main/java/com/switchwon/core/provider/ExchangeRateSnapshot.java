package com.switchwon.core.provider;

import com.switchwon.core.common.CurrencyCode;

import java.math.BigDecimal;

public record ExchangeRateSnapshot(
        CurrencyCode currency,
        BigDecimal marketRate
) {
}
