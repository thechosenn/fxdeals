package com.example.fxdeals.integration;

import com.example.fxdeals.controller.DealController;
import com.example.fxdeals.entity.Deal;
import com.example.fxdeals.service.DealService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class DealControllerIT {

    private MockMvc mockMvc;

    @Mock
    private DealService dealService;

    @InjectMocks
    private DealController dealController;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(dealController).build();
    }

    // ========== Existing Tests (Keep These) ==========

    @Test
    void testCreateDealWithZeroAmount() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX7001",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 0
        }
        """;

        Deal deal = new Deal();
        deal.setDealUniqueId("FX7001");
        deal.setFromCurrencyIsoCode("USD");
        deal.setToCurrencyIsoCode("EUR");
        deal.setDealAmount(null);

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealAmount").doesNotExist());
    }

    @Test
    void testCreateDealWithTimestamp() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX7002",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 100,
          "dealTimestamp": "2025-11-16T12:30:00"
        }
        """;

        Deal deal = new Deal();
        deal.setDealUniqueId("FX7002");
        deal.setFromCurrencyIsoCode("USD");
        deal.setToCurrencyIsoCode("EUR");
        deal.setDealAmount(BigDecimal.valueOf(100));
        deal.setDealTimestamp(java.time.LocalDateTime.parse("2025-11-16T12:30:00"));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealTimestamp").value("2025-11-16T12:30:00"));
    }

    @Test
    void testCreateDealIllegalArgumentException() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX7003",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 100
        }
        """;

        when(dealService.saveDeal(any(Deal.class)))
                .thenThrow(new IllegalArgumentException("Custom IllegalArgumentException"));

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Custom IllegalArgumentException"));
    }

    @Test
    void testCreateDealGenericException() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX7004",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 100
        }
        """;

        when(dealService.saveDeal(any(Deal.class)))
                .thenThrow(new RuntimeException("Generic Exception"));

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Generic Exception"));
    }

    @Test
    void testImportDealsWithTimestampAndZeroAmount() throws Exception {
        String json = """
        [
          {"dealUniqueId": "FX8001","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":0,"dealTimestamp":"2025-11-16T12:30:00"},
          {"dealUniqueId": "FX8002","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100}
        ]
        """;

        Deal deal1 = new Deal();
        deal1.setDealUniqueId("FX8001");
        deal1.setDealAmount(null);
        deal1.setDealTimestamp(java.time.LocalDateTime.parse("2025-11-16T12:30:00"));

        Deal deal2 = new Deal();
        deal2.setDealUniqueId("FX8002");
        deal2.setDealAmount(BigDecimal.valueOf(100));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal1).thenReturn(deal2);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].status").value("SUCCESS"));
    }

    @Test
    void testImportDealsMissingFields() throws Exception {
        String json = """
    [
      {"fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100}, 
      {"dealUniqueId":"FX9002","toCurrencyIsoCode":"EUR","dealAmount":200}
    ]
    """;

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"))
                .andExpect(jsonPath("$[1].status").value("FAILURE"));
    }

    @Test
    void testImportDealsInvalidAmountType() throws Exception {
        String json = """
    [
      {"dealUniqueId":"FX9010","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":"invalid"}
    ]
    """;

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    @Test
    void testImportDealsGenericException() throws Exception {
        String json = """
    [
      {"dealUniqueId":"FX9020","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100}
    ]
    """;

        when(dealService.saveDeal(any(Deal.class))).thenThrow(new RuntimeException("Service Exception"));

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    // ========== NEW Tests to Increase Coverage ==========

    @Test
    void testCreateDeal_Success() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX1000",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 250.50
        }
        """;

        Deal deal = new Deal();
        deal.setDealUniqueId("FX1000");
        deal.setFromCurrencyIsoCode("USD");
        deal.setToCurrencyIsoCode("EUR");
        deal.setDealAmount(BigDecimal.valueOf(250.50));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealUniqueId").value("FX1000"))
                .andExpect(jsonPath("$.fromCurrencyIsoCode").value("USD"))
                .andExpect(jsonPath("$.toCurrencyIsoCode").value("EUR"))
                .andExpect(jsonPath("$.dealAmount").value(250.50));
    }

    @Test
    void testCreateDeal_MissingDealUniqueId() throws Exception {
        String json = """
        {
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 100
        }
        """;

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void testCreateDeal_MissingFromCurrency() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX1001",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 100
        }
        """;

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void testCreateDeal_MissingToCurrency() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX1002",
          "fromCurrencyIsoCode": "USD",
          "dealAmount": 100
        }
        """;

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void testCreateDeal_MissingAmount() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX1003",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR"
        }
        """;

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void testCreateDeal_InvalidAmountType_String() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX1004",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": "not-a-number"
        }
        """;

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid field type"));
    }

    @Test
    void testGetDeal_Found() throws Exception {
        Deal deal = new Deal();
        deal.setId(1L);
        deal.setDealUniqueId("FX2000");
        deal.setFromCurrencyIsoCode("USD");
        deal.setToCurrencyIsoCode("EUR");
        deal.setDealAmount(BigDecimal.valueOf(500));

        when(dealService.getDealById("FX2000")).thenReturn(Optional.of(deal));

        mockMvc.perform(get("/api/deals/FX2000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealUniqueId").value("FX2000"))
                .andExpect(jsonPath("$.dealAmount").value(500));
    }

    @Test
    void testGetDeal_NotFound() throws Exception {
        when(dealService.getDealById("FX9999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/deals/FX9999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testImportDeals_AllSuccess() throws Exception {
        String json = """
        [
          {"dealUniqueId":"FX3001","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100},
          {"dealUniqueId":"FX3002","fromCurrencyIsoCode":"EUR","toCurrencyIsoCode":"USD","dealAmount":200}
        ]
        """;

        Deal deal1 = new Deal();
        deal1.setDealUniqueId("FX3001");
        deal1.setDealAmount(BigDecimal.valueOf(100));

        Deal deal2 = new Deal();
        deal2.setDealUniqueId("FX3002");
        deal2.setDealAmount(BigDecimal.valueOf(200));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal1).thenReturn(deal2);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].status").value("SUCCESS"));
    }

    @Test
    void testImportDeals_MixedResults() throws Exception {
        String json = """
        [
          {"dealUniqueId":"FX4001","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100},
          {"fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":200}
        ]
        """;

        Deal deal1 = new Deal();
        deal1.setDealUniqueId("FX4001");

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal1);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].status").value("FAILURE"));
    }

    @Test
    void testImportDeals_EmptyArray() throws Exception {
        String json = "[]";

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void testImportDeals_MissingMultipleFields() throws Exception {
        String json = """
        [
          {"dealUniqueId":"FX5001"},
          {"dealAmount":100}
        ]
        """;

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"))
                .andExpect(jsonPath("$[1].status").value("FAILURE"));
    }

    @Test
    void testImportDeals_WithValidTimestamp() throws Exception {
        String json = """
        [
          {"dealUniqueId":"FX6001","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":150,"dealTimestamp":"2025-11-16T10:00:00"}
        ]
        """;

        Deal deal = new Deal();
        deal.setDealUniqueId("FX6001");
        deal.setDealAmount(BigDecimal.valueOf(150));
        deal.setDealTimestamp(java.time.LocalDateTime.parse("2025-11-16T10:00:00"));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));
    }

    @Test
    void testCreateDeal_DecimalAmount() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX7010",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 123.456
        }
        """;

        Deal deal = new Deal();
        deal.setDealUniqueId("FX7010");
        deal.setDealAmount(BigDecimal.valueOf(123.456));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealAmount").value(123.456));
    }

    @Test
    void testCreateDeal_LargeAmount() throws Exception {
        String json = """
        {
          "dealUniqueId": "FX7011",
          "fromCurrencyIsoCode": "USD",
          "toCurrencyIsoCode": "EUR",
          "dealAmount": 999999999
        }
        """;

        Deal deal = new Deal();
        deal.setDealUniqueId("FX7011");
        deal.setDealAmount(BigDecimal.valueOf(999999999));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(deal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealAmount").value(999999999));
    }
}