package com.switchwon.api.exchange;

import com.switchwon.api.support.FixedExchangeRateProviderTestConfig;
import com.switchwon.core.service.ExchangeRateCollectorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(FixedExchangeRateProviderTestConfig.class)
class ExchangeRateControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExchangeRateCollectorService exchangeRateCollectorService;

    @BeforeEach
    void setUp() {
        exchangeRateCollectorService.collectLatestRates();
    }

    @Test
    @DisplayName("전체 최신 환율 조회 API")
    void getLatestRates() throws Exception {
        mockMvc.perform(get("/exchange-rate/latest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.returnObject.exchangeRateList.length()").value(4))
                .andExpect(jsonPath("$.returnObject.exchangeRateList[0].currency").value("USD"));
    }

    @Test
    @DisplayName("특정 통화 최신 환율 조회 API")
    void getLatestRate() throws Exception {
        mockMvc.perform(get("/exchange-rate/latest/USD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.returnObject.currency").value("USD"))
                .andExpect(jsonPath("$.returnObject.tradeStanRate").value(1477.45));
    }
}
