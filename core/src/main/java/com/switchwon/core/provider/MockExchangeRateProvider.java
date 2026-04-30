package com.switchwon.core.provider;

import com.switchwon.core.common.CurrencyCode;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Component
public class MockExchangeRateProvider implements ExchangeRateProvider {
    private static final Map<CurrencyCode, BigDecimal> BASE_RATES = Map.of(
            CurrencyCode.USD, new BigDecimal("1477.45"),
            CurrencyCode.JPY, new BigDecimal("9.1050"),
            CurrencyCode.CNY, new BigDecimal("204.37"),
            CurrencyCode.EUR, new BigDecimal("1598.21")
    );

    @Override
    public List<ExchangeRateSnapshot> fetchLatestRates() {
        return CurrencyCode.supportedForeignCurrencies().stream()
                .map(currency -> new ExchangeRateSnapshot(currency, vary(BASE_RATES.get(currency))))
                .toList();
    }

    private BigDecimal vary(BigDecimal baseRate) {
        double ratio = ThreadLocalRandom.current().nextDouble(0.995, 1.005);
        return baseRate.multiply(BigDecimal.valueOf(ratio)).setScale(4, RoundingMode.HALF_UP);
    }
}
