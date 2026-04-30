package com.switchwon.core.domain;

import com.switchwon.core.common.CurrencyCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Entity
@Table(name = "exchange_rate_history", indexes = {
        @Index(name = "idx_exchange_rate_history_currency_collected_at", columnList = "currency,collectedAt")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ExchangeRateHistory {
    private static final BigDecimal BUY_SPREAD = new BigDecimal("1.05");
    private static final BigDecimal SELL_SPREAD = new BigDecimal("0.95");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 3)
    private CurrencyCode currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal tradeStanRate;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal buyRate;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal sellRate;

    @Column(nullable = false)
    private LocalDateTime collectedAt;

    private ExchangeRateHistory(
            CurrencyCode currency,
            BigDecimal tradeStanRate,
            BigDecimal buyRate,
            BigDecimal sellRate,
            LocalDateTime collectedAt
    ) {
        this.currency = currency;
        this.tradeStanRate = tradeStanRate;
        this.buyRate = buyRate;
        this.sellRate = sellRate;
        this.collectedAt = collectedAt;
    }

    public static ExchangeRateHistory create(CurrencyCode currency, BigDecimal marketRate, LocalDateTime collectedAt) {
        validate(currency, marketRate, collectedAt);

        BigDecimal standardizedTradeRate = marketRate
                .multiply(currency.getQuoteUnit())
                .setScale(2, RoundingMode.HALF_UP);

        return new ExchangeRateHistory(
                currency,
                standardizedTradeRate,
                applySpread(standardizedTradeRate, BUY_SPREAD),
                applySpread(standardizedTradeRate, SELL_SPREAD),
                collectedAt.withNano(0)
        );
    }

    private static BigDecimal applySpread(BigDecimal tradeRate, BigDecimal spread) {
        return tradeRate.multiply(spread).setScale(2, RoundingMode.HALF_UP);
    }

    private static void validate(CurrencyCode currency, BigDecimal marketRate, LocalDateTime collectedAt) {
        if (currency == null || !currency.isForeignCurrency()) {
            throw new IllegalArgumentException("currency must be a supported foreign currency");
        }
        if (marketRate == null || marketRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("marketRate must be greater than zero");
        }
        if (collectedAt == null) {
            throw new IllegalArgumentException("collectedAt must not be null");
        }
    }
}
