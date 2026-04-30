package com.switchwon.core.command;

import com.switchwon.core.common.CurrencyCode;

import java.math.BigDecimal;

public record OrderCreateCommand(
        BigDecimal forexAmount,
        CurrencyCode fromCurrency,
        CurrencyCode toCurrency
) {
    public boolean isBuyOrder() {
        return fromCurrency == CurrencyCode.KRW && toCurrency != null && toCurrency.isForeignCurrency();
    }

    public boolean isSellOrder() {
        return fromCurrency != null && fromCurrency.isForeignCurrency() && toCurrency == CurrencyCode.KRW;
    }

    public CurrencyCode foreignCurrency() {
        if (isBuyOrder()) {
            return toCurrency;
        }
        if (isSellOrder()) {
            return fromCurrency;
        }
        return null;
    }
}
