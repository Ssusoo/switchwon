package com.switchwon.core.service;

import com.switchwon.core.command.OrderCreateCommand;
import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import com.switchwon.core.domain.ForexOrder;
import com.switchwon.core.exception.InvalidOrderRequestException;
import com.switchwon.core.repository.ForexOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final ExchangeRateQueryService exchangeRateQueryService;
    private final ForexOrderRepository forexOrderRepository;
    private final Clock clock;

    @Transactional
    public ForexOrder create(OrderCreateCommand command) {
        validate(command);

        ExchangeRateHistory latestRate = exchangeRateQueryService.getLatestRate(command.foreignCurrency());
        LocalDateTime orderedAt = LocalDateTime.now(clock).withNano(0);

        ForexOrder order = command.isBuyOrder()
                ? ForexOrder.buy(command.toCurrency(), command.forexAmount(), latestRate, orderedAt)
                : ForexOrder.sell(command.fromCurrency(), command.forexAmount(), latestRate, orderedAt);

        return forexOrderRepository.save(order);
    }

    public List<ForexOrder> getOrders() {
        return forexOrderRepository.findAllByOrderByIdDesc();
    }

    private void validate(OrderCreateCommand command) {
        if (command == null) {
            throw new InvalidOrderRequestException("Order command must not be null");
        }
        if (command.forexAmount() == null || command.forexAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidOrderRequestException("forexAmount must be greater than zero");
        }
        if (command.fromCurrency() == null || command.toCurrency() == null) {
            throw new InvalidOrderRequestException("fromCurrency and toCurrency are required");
        }
        if (command.fromCurrency() == command.toCurrency()) {
            throw new InvalidOrderRequestException("fromCurrency and toCurrency must be different");
        }
        if (!(command.isBuyOrder() || command.isSellOrder())) {
            throw new InvalidOrderRequestException("Only KRW to foreign or foreign to KRW orders are supported");
        }
        if (command.foreignCurrency() == CurrencyCode.KRW) {
            throw new InvalidOrderRequestException("Foreign currency must not be KRW");
        }
    }
}
