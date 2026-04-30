package com.switchwon.core.provider;

import java.util.List;

public interface ExchangeRateProvider {
    List<ExchangeRateSnapshot> fetchLatestRates();
}
