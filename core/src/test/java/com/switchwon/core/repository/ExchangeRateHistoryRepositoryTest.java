package com.switchwon.core.repository;

import com.switchwon.core.CoreApplication;
import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = CoreApplication.class)
class ExchangeRateHistoryRepositoryTest {
    @Autowired
    private ExchangeRateHistoryRepository exchangeRateHistoryRepository;

    @Test
    @DisplayName("통화별 최신 환율 1건을 조회한다")
    void findLatestRateByCurrency() {
        exchangeRateHistoryRepository.save(ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1470.00"),
                LocalDateTime.of(2026, 4, 22, 10, 0)
        ));
        exchangeRateHistoryRepository.save(ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1480.00"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        ));

        ExchangeRateHistory latestRate = exchangeRateHistoryRepository
                .findFirstByCurrencyOrderByCollectedAtDesc(CurrencyCode.USD)
                .orElseThrow();

        assertThat(latestRate.getTradeStanRate()).isEqualByComparingTo("1480.00");
        assertThat(latestRate.getCollectedAt()).isEqualTo(LocalDateTime.of(2026, 4, 22, 10, 1));
    }
}
