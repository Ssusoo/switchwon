package com.switchwon.api.order;

import com.switchwon.api.support.FixedExchangeRateProviderTestConfig;
import com.switchwon.core.service.ExchangeRateCollectorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(FixedExchangeRateProviderTestConfig.class)
class OrderControllerIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExchangeRateCollectorService exchangeRateCollectorService;

    @BeforeEach
    void setUp() {
        exchangeRateCollectorService.collectLatestRates();
    }

    @Test
    @DisplayName("KRW에서 USD 매수 주문 API")
    void createBuyOrder() throws Exception {
        mockMvc.perform(post("/order")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  \"forexAmount\": 200,
                                  \"fromCurrency\": \"KRW\",
                                  \"toCurrency\": \"USD\"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.returnObject.fromCurrency").value("KRW"))
                .andExpect(jsonPath("$.returnObject.toCurrency").value("USD"))
                .andExpect(jsonPath("$.returnObject.fromAmount").value(310264))
                .andExpect(jsonPath("$.returnObject.tradeRate").value(1551.32));
    }

    @Test
    @DisplayName("주문 내역 조회 API")
    void getOrderList() throws Exception {
        mockMvc.perform(post("/order")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          \"forexAmount\": 133,
                          \"fromCurrency\": \"USD\",
                          \"toCurrency\": \"KRW\"
                        }
                        """));

        mockMvc.perform(get("/order/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("OK"))
                .andExpect(jsonPath("$.returnObject.orderList.length()").value(1))
                .andExpect(jsonPath("$.returnObject.orderList[0].fromCurrency").value("USD"))
                .andExpect(jsonPath("$.returnObject.orderList[0].toCurrency").value("KRW"));
    }
}
