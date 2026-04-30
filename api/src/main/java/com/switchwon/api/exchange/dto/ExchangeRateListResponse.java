package com.switchwon.api.exchange.dto;

import java.util.List;

public record ExchangeRateListResponse(
        List<ExchangeRateItemResponse> exchangeRateList
) {
}
