package com.switchwon.core.repository;

import com.switchwon.core.CoreApplication;
import com.switchwon.core.common.CurrencyCode;
import com.switchwon.core.domain.ExchangeRateHistory;
import com.switchwon.core.domain.ForexOrder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@ContextConfiguration(classes = CoreApplication.class)
class ForexOrderRepositoryTest {
    @Autowired
    private ForexOrderRepository forexOrderRepository;

    @Test
    @DisplayName("주문 내역을 최신 순으로 조회한다")
    void findAllByOrderByIdDesc() {
        ExchangeRateHistory rate = ExchangeRateHistory.create(
                CurrencyCode.USD,
                new BigDecimal("1477.45"),
                LocalDateTime.of(2026, 4, 22, 10, 1)
        );

        forexOrderRepository.save(ForexOrder.buy(CurrencyCode.USD, new BigDecimal("100"), rate,
                LocalDateTime.of(2026, 4, 22, 10, 1)));
        forexOrderRepository.save(ForexOrder.sell(CurrencyCode.USD, new BigDecimal("50"), rate,
                LocalDateTime.of(2026, 4, 22, 10, 2)));

        List<ForexOrder> orders = forexOrderRepository.findAllByOrderByIdDesc();

        assertThat(orders).hasSize(2);
        assertThat(orders.get(0).getOrderedAt()).isEqualTo(LocalDateTime.of(2026, 4, 22, 10, 2));
        assertThat(orders.get(1).getOrderedAt()).isEqualTo(LocalDateTime.of(2026, 4, 22, 10, 1));
    }
}
