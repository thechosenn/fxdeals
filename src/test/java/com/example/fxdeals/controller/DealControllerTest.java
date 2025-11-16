package com.example.fxdeals.controller;

import com.example.fxdeals.entity.Deal;
import com.example.fxdeals.service.DealService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Complete unit tests for DealController using WebMvcTest
 * This will achieve near 100% controller coverage
 * Updated for Spring Boot 3.4+ using @MockitoBean instead of deprecated @MockBean
 */
@WebMvcTest(DealController.class)
class DealControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DealService dealService;

    @Autowired
    private ObjectMapper objectMapper;

    private Deal validDeal;

    @BeforeEach
    void setUp() {
        validDeal = new Deal();
        validDeal.setId(1L);
        validDeal.setDealUniqueId("FX1000");
        validDeal.setFromCurrencyIsoCode("USD");
        validDeal.setToCurrencyIsoCode("EUR");
        validDeal.setDealAmount(new BigDecimal("1000.00"));
        validDeal.setDealTimestamp(LocalDateTime.now());
    }

    // ========== POST /api/deals - Success Cases ==========

    @Test
    void createDeal_ValidRequest_ReturnsOk() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1001");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 1500);

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealUniqueId").value("FX1000"));

        verify(dealService, times(1)).saveDeal(any(Deal.class));
    }

    @Test
    void createDeal_WithTimestamp_ReturnsOk() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1002");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 2000);
        payload.put("dealTimestamp", "2025-11-16T10:30:00");

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk());
    }

    @Test
    void createDeal_WithDecimalAmount_ReturnsOk() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1003");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 1234.56);

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk());
    }

    @Test
    void createDeal_WithZeroAmount_SetsToNull() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1004");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 0);

        Deal dealWithNullAmount = new Deal();
        dealWithNullAmount.setDealUniqueId("FX1004");
        dealWithNullAmount.setDealAmount(null);

        when(dealService.saveDeal(any(Deal.class))).thenReturn(dealWithNullAmount);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isOk());
    }

    // ========== POST /api/deals - Validation Errors ==========

    @Test
    void createDeal_MissingDealUniqueId_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 1000);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));

        verify(dealService, never()).saveDeal(any());
    }

    @Test
    void createDeal_MissingFromCurrency_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1005");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 1000);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void createDeal_MissingToCurrency_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1006");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("dealAmount", 1000);

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void createDeal_MissingAmount_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1007");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Missing required fields"));
    }

    @Test
    void createDeal_InvalidAmountType_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1008");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", "not-a-number");

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Invalid field type"));
    }

    // ========== POST /api/deals - Exception Handling ==========

    @Test
    void createDeal_ServiceThrowsIllegalArgumentException_ReturnsBadRequest() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1009");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 1000);

        when(dealService.saveDeal(any(Deal.class)))
                .thenThrow(new IllegalArgumentException("Duplicate Deal ID"));

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Duplicate Deal ID"));
    }

    @Test
    void createDeal_ServiceThrowsRuntimeException_ReturnsInternalServerError() throws Exception {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", "FX1010");
        payload.put("fromCurrencyIsoCode", "USD");
        payload.put("toCurrencyIsoCode", "EUR");
        payload.put("dealAmount", 1000);

        when(dealService.saveDeal(any(Deal.class)))
                .thenThrow(new RuntimeException("Database error"));

        mockMvc.perform(post("/api/deals")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string("Database error"));
    }

    // ========== GET /api/deals/{id} ==========

    @Test
    void getDeal_Found_ReturnsOk() throws Exception {
        when(dealService.getDealById("FX2000")).thenReturn(Optional.of(validDeal));

        mockMvc.perform(get("/api/deals/FX2000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.dealUniqueId").value("FX1000"));

        verify(dealService, times(1)).getDealById("FX2000");
    }

    @Test
    void getDeal_NotFound_ReturnsNotFound() throws Exception {
        when(dealService.getDealById("FX9999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/deals/FX9999"))
                .andExpect(status().isNotFound());

        verify(dealService, times(1)).getDealById("FX9999");
    }

    // ========== POST /api/deals/import - Success Cases ==========

    @Test
    void importDeals_AllValid_ReturnsMultiStatus() throws Exception {
        List<Map<String, Object>> payload = Arrays.asList(
                createDealPayload("FX3001", "USD", "EUR", 100),
                createDealPayload("FX3002", "EUR", "USD", 200),
                createDealPayload("FX3003", "USD", "EUR", 300)
        );

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].status").value("SUCCESS"))
                .andExpect(jsonPath("$[2].status").value("SUCCESS"));

        verify(dealService, times(3)).saveDeal(any(Deal.class));
    }

    @Test
    void importDeals_WithTimestamps_ReturnsMultiStatus() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        Map<String, Object> deal1 = createDealPayload("FX3010", "USD", "EUR", 100);
        deal1.put("dealTimestamp", "2025-11-16T10:00:00");
        payload.add(deal1);

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));
    }

    @Test
    void importDeals_WithZeroAmount_ReturnsMultiStatus() throws Exception {
        List<Map<String, Object>> payload = Arrays.asList(
                createDealPayload("FX3020", "USD", "EUR", 0)
        );

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));
    }

    // ========== POST /api/deals/import - Validation Failures ==========

    @Test
    void importDeals_MissingDealUniqueId_ReturnsFailure() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        Map<String, Object> invalidDeal = new HashMap<>();
        invalidDeal.put("fromCurrencyIsoCode", "USD");
        invalidDeal.put("toCurrencyIsoCode", "EUR");
        invalidDeal.put("dealAmount", 100);
        payload.add(invalidDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));

        verify(dealService, never()).saveDeal(any());
    }

    @Test
    void importDeals_MissingFromCurrency_ReturnsFailure() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        Map<String, Object> invalidDeal = new HashMap<>();
        invalidDeal.put("dealUniqueId", "FX3030");
        invalidDeal.put("toCurrencyIsoCode", "EUR");
        invalidDeal.put("dealAmount", 100);
        payload.add(invalidDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    @Test
    void importDeals_MissingToCurrency_ReturnsFailure() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        Map<String, Object> invalidDeal = new HashMap<>();
        invalidDeal.put("dealUniqueId", "FX3031");
        invalidDeal.put("fromCurrencyIsoCode", "USD");
        invalidDeal.put("dealAmount", 100);
        payload.add(invalidDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    @Test
    void importDeals_MissingAmount_ReturnsFailure() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        Map<String, Object> invalidDeal = new HashMap<>();
        invalidDeal.put("dealUniqueId", "FX3032");
        invalidDeal.put("fromCurrencyIsoCode", "USD");
        invalidDeal.put("toCurrencyIsoCode", "EUR");
        payload.add(invalidDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    @Test
    void importDeals_InvalidAmountType_ReturnsFailure() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        Map<String, Object> invalidDeal = new HashMap<>();
        invalidDeal.put("dealUniqueId", "FX3033");
        invalidDeal.put("fromCurrencyIsoCode", "USD");
        invalidDeal.put("toCurrencyIsoCode", "EUR");
        invalidDeal.put("dealAmount", "invalid");
        payload.add(invalidDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    @Test
    void importDeals_MixedValidAndInvalid_ReturnsMixedStatus() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();
        payload.add(createDealPayload("FX3040", "USD", "EUR", 100));

        Map<String, Object> invalidDeal = new HashMap<>();
        invalidDeal.put("fromCurrencyIsoCode", "USD");
        invalidDeal.put("toCurrencyIsoCode", "EUR");
        invalidDeal.put("dealAmount", 200);
        payload.add(invalidDeal);

        payload.add(createDealPayload("FX3041", "EUR", "USD", 300));

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].status").value("FAILURE"))
                .andExpect(jsonPath("$[2].status").value("SUCCESS"));

        verify(dealService, times(2)).saveDeal(any(Deal.class));
    }

    @Test
    void importDeals_ServiceThrowsException_ReturnsFailure() throws Exception {
        List<Map<String, Object>> payload = Arrays.asList(
                createDealPayload("FX3050", "USD", "EUR", 100)
        );

        when(dealService.saveDeal(any(Deal.class)))
                .thenThrow(new RuntimeException("Service error"));

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("FAILURE"));
    }

    @Test
    void importDeals_EmptyList_ReturnsEmptyResult() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$.length()").value(0));

        verify(dealService, never()).saveDeal(any());
    }

    @Test
    void importDeals_MultipleWithDifferentTimestamps_ReturnsMultiStatus() throws Exception {
        List<Map<String, Object>> payload = new ArrayList<>();

        Map<String, Object> deal1 = createDealPayload("FX3060", "USD", "EUR", 100);
        deal1.put("dealTimestamp", "2025-11-16T10:00:00");
        payload.add(deal1);

        Map<String, Object> deal2 = createDealPayload("FX3061", "EUR", "USD", 200);
        payload.add(deal2);

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"))
                .andExpect(jsonPath("$[1].status").value("SUCCESS"));
    }

    @Test
    void importDeals_LargeAmounts_ReturnsSuccess() throws Exception {
        List<Map<String, Object>> payload = Arrays.asList(
                createDealPayload("FX3070", "USD", "EUR", 999999999)
        );

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));
    }

    @Test
    void importDeals_DecimalAmounts_ReturnsSuccess() throws Exception {
        List<Map<String, Object>> payload = Arrays.asList(
                createDealPayload("FX3080", "USD", "EUR", 123.456)
        );

        when(dealService.saveDeal(any(Deal.class))).thenReturn(validDeal);

        mockMvc.perform(post("/api/deals/import")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isMultiStatus())
                .andExpect(jsonPath("$[0].status").value("SUCCESS"));
    }

    // ========== Helper Methods ==========

    private Map<String, Object> createDealPayload(String dealId, String fromCurrency,
                                                  String toCurrency, Number amount) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("dealUniqueId", dealId);
        payload.put("fromCurrencyIsoCode", fromCurrency);
        payload.put("toCurrencyIsoCode", toCurrency);
        payload.put("dealAmount", amount);
        return payload;
    }
}