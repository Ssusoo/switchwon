package com.switchwon.core.domain;

import com.switchwon.core.common.CurrencyCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExchangeRateHistoryTest {

    @Test
    @DisplayName("USD 환율 생성 시 스프레드와 소수 둘째 자리 반올림을 적용한다")
    void createUsdExchangeRate() {
        ExchangeRateHistory history = ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1477.451"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        assertThat(history.getTradeStanRate()).isEqualByComparingTo("1477.45");
        assertThat(history.getBuyRate()).isEqualByComparingTo("1551.32");
        assertThat(history.getSellRate()).isEqualByComparingTo("1403.58");
    }

    @Test
    @DisplayName("JPY 환율 생성 시 100엔 기준으로 환산한다")
    void createJpyExchangeRate() {
        ExchangeRateHistory history = ExchangeRateHistory.create(
                CurrencyCode.JPY,
                new BigDecimal("9.105"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        assertThat(history.getTradeStanRate()).isEqualByComparingTo("910.50");
        assertThat(history.getBuyRate()).isEqualByComparingTo("956.03");
        assertThat(history.getSellRate()).isEqualByComparingTo("864.98");
    }

    @Test
    @DisplayName("KRW는 환율 이력으로 생성할 수 없다")
    void createWithKrwFails() {
        assertThrows(IllegalArgumentException.class, () ->
                ExchangeRateHistory.create(CurrencyCode.KRW, new BigDecimal("1"), LocalDateTime.now())
        );
    }
}
