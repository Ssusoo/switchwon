package com.switchwon.core.repository;

import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExchangeRateHistoryRepository extends JpaRepository<ExchangeRateHistory, Long> {
    Optional<ExchangeRateHistory> findFirstByCurrencyOrderByCollectedAtDesc(CurrencyCode currency);
}
