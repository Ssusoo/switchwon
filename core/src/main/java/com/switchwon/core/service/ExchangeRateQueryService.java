package com.switchwon.core.service;

import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import com.switchwon.core.exception.ExchangeRateNotFoundException;
import com.switchwon.core.exception.InvalidOrderRequestException;
import com.switchwon.core.repository.ExchangeRateHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExchangeRateQueryService {
    private final ExchangeRateHistoryRepository exchangeRateHistoryRepository;

    public List<ExchangeRateHistory> getLatestRates() {
        return CurrencyCode.supportedForeignCurrencies().stream()
                .map(this::getLatestRate)
                .toList();
    }

    public ExchangeRateHistory getLatestRate(CurrencyCode currency) {
        if (currency == null || !currency.isForeignCurrency()) {
            throw new InvalidOrderRequestException("Currency must be one of USD, JPY, CNY, EUR");
        }

        return exchangeRateHistoryRepository.findFirstByCurrencyOrderByCollectedAtDesc(currency)
                .orElseThrow(() -> new ExchangeRateNotFoundException(currency));
    }
}
