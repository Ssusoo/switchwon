package com.switchwon.api.exchange.controller;

import com.switchwon.api.exchange.dto.ExchangeRateItemResponse;
import com.switchwon.api.exchange.dto.ExchangeRateListResponse;
import com.switchwon.api.global.response.ApiResponse;
import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.service.ExchangeRateQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/exchange-rate")
public class ExchangeRateController {
    private final ExchangeRateQueryService exchangeRateQueryService;

    @GetMapping("/latest")
    public ApiResponse<ExchangeRateListResponse> getLatestRates() {
        return ApiResponse.ok(new ExchangeRateListResponse(
                exchangeRateQueryService.getLatestRates().stream()
                        .map(ExchangeRateItemResponse::from)
                        .toList()
        ));
    }

    @GetMapping("/latest/{currency}")
    public ApiResponse<ExchangeRateItemResponse> getLatestRate(@PathVariable CurrencyCode currency) {
        return ApiResponse.ok(ExchangeRateItemResponse.from(exchangeRateQueryService.getLatestRate(currency)));
    }
}
