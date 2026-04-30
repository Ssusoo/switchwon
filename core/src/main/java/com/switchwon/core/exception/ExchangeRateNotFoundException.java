package com.switchwon.core.exception;

import com.switchwon.core.common.CurrencyCode;

public class ExchangeRateNotFoundException extends RuntimeException {
    public ExchangeRateNotFoundException(CurrencyCode currency) {
        super("Latest exchange rate not found for currency: " + currency);
    }
}
