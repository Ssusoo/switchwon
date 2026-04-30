package com.switchwon.core.domain;

import com.switchwon.core.common.CurrencyCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "forex_order")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ForexOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal fromAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode fromCurrency;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal toAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode toCurrency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tradeRate;

    @Column(nullable = false)
    private LocalDateTime orderedAt;

    private ForexOrder(
            BigDecimal fromAmount,
            CurrencyCode fromCurrency,
            BigDecimal toAmount,
            CurrencyCode toCurrency,
            BigDecimal tradeRate,
            LocalDateTime orderedAt
    ) {
        this.fromAmount = fromAmount;
        this.fromCurrency = fromCurrency;
        this.toAmount = toAmount;
        this.toCurrency = toCurrency;
        this.tradeRate = tradeRate;
        this.orderedAt = orderedAt;
    }

    public static ForexOrder buy(CurrencyCode toCurrency, BigDecimal forexAmount, ExchangeRateHistory exchangeRateHistory,
                                 LocalDateTime orderedAt) {
        validateForeignOrder(toCurrency, forexAmount, exchangeRateHistory, orderedAt);
        BigDecimal krwAmount = calculateKrwAmount(forexAmount, exchangeRateHistory.getBuyRate(), toCurrency);
        return new ForexOrder(
                krwAmount,
                CurrencyCode.KRW,
                forexAmount,
                toCurrency,
                exchangeRateHistory.getBuyRate(),
                orderedAt.withNano(0)
        );
    }

    public static ForexOrder sell(CurrencyCode fromCurrency, BigDecimal forexAmount, ExchangeRateHistory exchangeRateHistory,
                                  LocalDateTime orderedAt) {
        validateForeignOrder(fromCurrency, forexAmount, exchangeRateHistory, orderedAt);
        BigDecimal krwAmount = calculateKrwAmount(forexAmount, exchangeRateHistory.getSellRate(), fromCurrency);
        return new ForexOrder(
                forexAmount,
                fromCurrency,
                krwAmount,
                CurrencyCode.KRW,
                exchangeRateHistory.getSellRate(),
                orderedAt.withNano(0)
        );
    }

    private static BigDecimal calculateKrwAmount(BigDecimal forexAmount, BigDecimal rate, CurrencyCode currency) {
        return forexAmount
                .multiply(rate)
                .divide(currency.getQuoteUnit(), 10, RoundingMode.HALF_UP)
                .setScale(0, RoundingMode.FLOOR);
    }

    private static void validateForeignOrder(CurrencyCode foreignCurrency, BigDecimal forexAmount,
                                             ExchangeRateHistory exchangeRateHistory, LocalDateTime orderedAt) {
        if (foreignCurrency == null || !foreignCurrency.isForeignCurrency()) {
            throw new IllegalArgumentException("foreignCurrency must be a supported foreign currency");
        }
        if (forexAmount == null || forexAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("forexAmount must be greater than zero");
        }
        if (exchangeRateHistory == null) {
            throw new IllegalArgumentException("exchangeRateHistory must not be null");
        }
        if (exchangeRateHistory.getCurrency() != foreignCurrency) {
            throw new IllegalArgumentException("exchange rate currency does not match order currency");
        }
        if (orderedAt == null) {
            throw new IllegalArgumentException("orderedAt must not be null");
        }
    }
}
