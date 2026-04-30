package com.switchwon.core.domain;

import com.switchwon.core.common.CurrencyCode;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ForexOrderTest {

    @Test
    @DisplayName("KRW에서 USD를 매수할 때 buyRate를 적용하고 KRW는 버림 처리한다")
    void buyUsd() {
        ExchangeRateHistory history = ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1477.45"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        ForexOrder order = ForexOrder.buy(
                CurrencyCode.USD,
                new BigDecimal("200"),
                history,
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        assertThat(order.getFromCurrency()).isEqualTo(CurrencyCode.KRW);
        assertThat(order.getFromAmount()).isEqualByComparingTo("310264");
        assertThat(order.getToCurrency()).isEqualTo(CurrencyCode.USD);
        assertThat(order.getToAmount()).isEqualByComparingTo("200");
        assertThat(order.getTradeRate()).isEqualByComparingTo("1551.32");
    }

    @Test
    @DisplayName("USD를 KRW로 매도할 때 sellRate를 적용하고 KRW는 버림 처리한다")
    void sellUsd() {
        ExchangeRateHistory history = ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1477.45"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        ForexOrder order = ForexOrder.sell(
                CurrencyCode.USD,
                new BigDecimal("133"),
                history,
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        assertThat(order.getFromCurrency()).isEqualTo(CurrencyCode.USD);
        assertThat(order.getFromAmount()).isEqualByComparingTo("133");
        assertThat(order.getToCurrency()).isEqualTo(CurrencyCode.KRW);
        assertThat(order.getToAmount()).isEqualByComparingTo("186676");
        assertThat(order.getTradeRate()).isEqualByComparingTo("1403.58");
    }

    @Test
    @DisplayName("JPY는 100엔 기준 환율을 사용해 KRW를 계산한다")
    void buyJpy() {
        ExchangeRateHistory history = ExchangeRateHistory.create(
                CurrencyCode.JPY,
                new BigDecimal("9.105"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        ForexOrder order = ForexOrder.buy(
                CurrencyCode.JPY,
                new BigDecimal("200"),
                history,
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        assertThat(order.getFromAmount()).isEqualByComparingTo("1912");
        assertThat(order.getTradeRate()).isEqualByComparingTo("956.03");
    }
}
