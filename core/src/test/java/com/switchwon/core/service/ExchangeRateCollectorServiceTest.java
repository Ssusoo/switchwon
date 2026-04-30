package com.switchwon.core.service;

import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import com.switchwon.core.provider.ExchangeRateProvider;
import com.switchwon.core.provider.ExchangeRateSnapshot;
import com.switchwon.core.repository.ExchangeRateHistoryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class ExchangeRateCollectorServiceTest {
    @Mock
    private ExchangeRateProvider exchangeRateProvider;

    @Mock
    private ExchangeRateHistoryRepository exchangeRateHistoryRepository;

    private final Clock clock = Clock.fixed(Instant.parse("2026-04-22T01:01:30Z"), ZoneId.of("Asia/Seoul"));

    @InjectMocks
    private ExchangeRateCollectorService exchangeRateCollectorService;

    @Test
    @DisplayName("수집된 환율을 이력으로 저장한다")
    void collectLatestRates() {
        exchangeRateCollectorService = new ExchangeRateCollectorService(exchangeRateProvider, exchangeRateHistoryRepository, clock);
        given(exchangeRateProvider.fetchLatestRates()).willReturn(List.of(
                new ExchangeRateSnapshot(CurrencyCode.USD, new BigDecimal("1477.45")),
                new ExchangeRateSnapshot(CurrencyCode.JPY, new BigDecimal("9.1050"))
        ));
        given(exchangeRateHistoryRepository.saveAll(anyList())).willAnswer(invocation -> invocation.getArgument(0));

        List<ExchangeRateHistory> histories = exchangeRateCollectorService.collectLatestRates();

        then(exchangeRateHistoryRepository).should().saveAll(anyList());
        assertThat(histories).hasSize(2);
        assertThat(histories.get(0).getCollectedAt().getSecond()).isZero();
        assertThat(histories.get(1).getTradeStanRate()).isEqualByComparingTo("910.50");
    }
}
