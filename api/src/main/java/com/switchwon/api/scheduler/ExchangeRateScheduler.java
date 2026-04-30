package com.switchwon.api.scheduler;

import com.switchwon.core.service.ExchangeRateCollectorService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ExchangeRateScheduler {
    private final ExchangeRateCollectorService exchangeRateCollectorService;

    @EventListener(ApplicationReadyEvent.class)
    public void collectOnStartup() {
        exchangeRateCollectorService.collectLatestRates();
    }

    @Scheduled(cron = "0 * * * * *")
    public void collectEveryMinute() {
        exchangeRateCollectorService.collectLatestRates();
    }
}
