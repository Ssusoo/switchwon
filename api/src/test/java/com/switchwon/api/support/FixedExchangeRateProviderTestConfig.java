package com.switchwon.api.support;

import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.provider.ExchangeRateProvider;
import com.switchwon.core.provider.ExchangeRateSnapshot;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import java.math.BigDecimal;
import java.util.List;

@TestConfiguration
public class FixedExchangeRateProviderTestConfig {
    @Bean
    @Primary
    ExchangeRateProvider fixedExchangeRateProvider() {
        return () -> List.of(
                new ExchangeRateSnapshot(CurrencyCode.USD, new BigDecimal("1477.45")),
                new ExchangeRateSnapshot(CurrencyCode.JPY, new BigDecimal("9.1050")),
                new ExchangeRateSnapshot(CurrencyCode.CNY, new BigDecimal("204.37")),
                new ExchangeRateSnapshot(CurrencyCode.EUR, new BigDecimal("1598.21"))
        );
    }
}
