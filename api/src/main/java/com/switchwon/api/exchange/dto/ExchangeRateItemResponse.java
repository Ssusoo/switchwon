package com.switchwon.api.exchange.dto;

import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ExchangeRateItemResponse(
        CurrencyCode currency,
        BigDecimal buyRate,
        BigDecimal tradeStanRate,
        BigDecimal sellRate,
        LocalDateTime dateTime
) {
    public static ExchangeRateItemResponse from(ExchangeRateHistory exchangeRateHistory) {
        return new ExchangeRateItemResponse(
                exchangeRateHistory.getCurrency(),
                exchangeRateHistory.getBuyRate(),
                exchangeRateHistory.getTradeStanRate(),
                exchangeRateHistory.getSellRate(),
                exchangeRateHistory.getCollectedAt()
        );
    }
}
