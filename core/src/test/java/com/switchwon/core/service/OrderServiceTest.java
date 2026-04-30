package com.switchwon.core.service;

import com.switchwon.core.command.OrderCreateCommand;
import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import com.switchwon.core.domain.ForexOrder;
import com.switchwon.core.exception.InvalidOrderRequestException;
import com.switchwon.core.repository.ForexOrderRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private ExchangeRateQueryService exchangeRateQueryService;

    @Mock
    private ForexOrderRepository forexOrderRepository;

    private final Clock clock = Clock.fixed(Instant.parse("2026-04-22T01:01:30Z"), ZoneId.of("Asia/Seoul"));

    @InjectMocks
    private OrderService orderService;

    @Test
    @DisplayName("KRW에서 USD 매수 주문을 생성한다")
    void createBuyOrder() {
        orderService = new OrderService(exchangeRateQueryService, forexOrderRepository, clock);
        ExchangeRateHistory latestRate = ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1477.45"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );
        given(exchangeRateQueryService.getLatestRate(CurrencyCode.USD)).willReturn(latestRate);
        given(forexOrderRepository.save(any(ForexOrder.class))).willAnswer(invocation -> invocation.getArgument(0));

        ForexOrder order = orderService.create(new OrderCreateCommand(
                new BigDecimal("200"),
                CurrencyCode.KRW,
                CurrencyCode.USD
        ));

        assertThat(order.getFromAmount()).isEqualByComparingTo("310264");
        assertThat(order.getTradeRate()).isEqualByComparingTo("1551.32");
        assertThat(order.getOrderedAt()).isEqualTo(LocalDateTime.of(2026, 4, 22, 10, 1, 30));
    }

    @Test
    @DisplayName("KRW와 외화가 아닌 통화 조합은 주문할 수 없다")
    void createInvalidOrder() {
        orderService = new OrderService(exchangeRateQueryService, forexOrderRepository, clock);

        assertThrows(InvalidOrderRequestException.class, () -> orderService.create(new OrderCreateCommand(
                new BigDecimal("10"),
                CurrencyCode.USD,
                CurrencyCode.EUR
        )));
    }
}
