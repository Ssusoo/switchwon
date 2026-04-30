package com.switchwon.api.order.dto;

import com.switchwon.core.command.OrderCreateCommand;
import com.switchwon.core.common.CurrencyCode;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OrderCreateRequest(
        @NotNull @DecimalMin(value = "0.0001", inclusive = true) BigDecimal forexAmount,
        @NotNull CurrencyCode fromCurrency,
        @NotNull CurrencyCode toCurrency
) {
    public OrderCreateCommand toCommand() {
        return new OrderCreateCommand(forexAmount, fromCurrency, toCurrency);
    }
}
