package com.switchwon.core.common;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public enum CurrencyCode {
    KRW(BigDecimal.ONE),
    USD(BigDecimal.ONE),
    JPY(new BigDecimal("100")),
    CNY(BigDecimal.ONE),
    EUR(BigDecimal.ONE);

    private final BigDecimal quoteUnit;

    CurrencyCode(BigDecimal quoteUnit) {
        this.quoteUnit = quoteUnit;
    }

    public BigDecimal getQuoteUnit() {
        return quoteUnit;
    }

    public boolean isKrw() {
        return this == KRW;
    }

    public boolean isForeignCurrency() {
        return !isKrw();
    }

    public static List<CurrencyCode> supportedForeignCurrencies() {
        return Arrays.asList(USD, JPY, CNY, EUR);
    }
}
