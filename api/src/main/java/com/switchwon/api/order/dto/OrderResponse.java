package com.switchwon.api.order.dto;

import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ForexOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderResponse(
        Long id,
        BigDecimal fromAmount,
        CurrencyCode fromCurrency,
        BigDecimal toAmount,
        CurrencyCode toCurrency,
        BigDecimal tradeRate,
        LocalDateTime dateTime
) {
    public static OrderResponse from(ForexOrder forexOrder) {
        return new OrderResponse(
                forexOrder.getId(),
                forexOrder.getFromAmount(),
                forexOrder.getFromCurrency(),
                forexOrder.getToAmount(),
                forexOrder.getToCurrency(),
                forexOrder.getTradeRate(),
                forexOrder.getOrderedAt()
        );
    }
}
