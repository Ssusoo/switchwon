package com.switchwon.core.service;

import com.switchwon.core.domain.ExchangeRateHistory;
import com.switchwon.core.provider.ExchangeRateProvider;
import com.switchwon.core.repository.ExchangeRateHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExchangeRateCollectorService {
    private final ExchangeRateProvider exchangeRateProvider;
    private final ExchangeRateHistoryRepository exchangeRateHistoryRepository;
    private final Clock clock;

    @Transactional
    public List<ExchangeRateHistory> collectLatestRates() {
        LocalDateTime collectedAt = LocalDateTime.now(clock).withSecond(0).withNano(0);

        List<ExchangeRateHistory> histories = exchangeRateProvider.fetchLatestRates().stream()
                .map(snapshot -> ExchangeRateHistory.create(snapshot.currency(), snapshot.marketRate(), collectedAt))
                .toList();

        return exchangeRateHistoryRepository.saveAll(histories);
    }
}
