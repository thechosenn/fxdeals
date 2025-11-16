package com.example.fxdeals.entity;

import com.example.fxdeals.entity.Deal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Deal entity - tests getters, setters, and basic object behavior
 */
class DealEntityTest {

    @Test
    void testDealCreation() {
        Deal deal = new Deal();
        assertNotNull(deal);
    }

    @Test
    void testSetAndGetId() {
        Deal deal = new Deal();
        deal.setId(1L);
        assertEquals(1L, deal.getId());
    }

    @Test
    void testSetAndGetDealUniqueId() {
        Deal deal = new Deal();
        deal.setDealUniqueId("FX1234");
        assertEquals("FX1234", deal.getDealUniqueId());
    }

    @Test
    void testSetAndGetFromCurrencyIsoCode() {
        Deal deal = new Deal();
        deal.setFromCurrencyIsoCode("USD");
        assertEquals("USD", deal.getFromCurrencyIsoCode());
    }

    @Test
    void testSetAndGetToCurrencyIsoCode() {
        Deal deal = new Deal();
        deal.setToCurrencyIsoCode("EUR");
        assertEquals("EUR", deal.getToCurrencyIsoCode());
    }

    @Test
    void testSetAndGetDealAmount() {
        Deal deal = new Deal();
        BigDecimal amount = new BigDecimal("1000.50");
        deal.setDealAmount(amount);
        assertEquals(amount, deal.getDealAmount());
    }

    @Test
    void testSetAndGetDealTimestamp() {
        Deal deal = new Deal();
        LocalDateTime timestamp = LocalDateTime.of(2025, 11, 16, 10, 30, 0);
        deal.setDealTimestamp(timestamp);
        assertEquals(timestamp, deal.getDealTimestamp());
    }

    @Test
    void testAllFieldsTogether() {
        Deal deal = new Deal();
        deal.setId(10L);
        deal.setDealUniqueId("FX9999");
        deal.setFromCurrencyIsoCode("EUR");
        deal.setToCurrencyIsoCode("USD");
        deal.setDealAmount(new BigDecimal("5000.75"));
        deal.setDealTimestamp(LocalDateTime.of(2025, 11, 16, 15, 45, 30));

        assertEquals(10L, deal.getId());
        assertEquals("FX9999", deal.getDealUniqueId());
        assertEquals("EUR", deal.getFromCurrencyIsoCode());
        assertEquals("USD", deal.getToCurrencyIsoCode());
        assertEquals(new BigDecimal("5000.75"), deal.getDealAmount());
        assertEquals(LocalDateTime.of(2025, 11, 16, 15, 45, 30), deal.getDealTimestamp());
    }

    @Test
    void testNullValues() {
        Deal deal = new Deal();
        assertNull(deal.getId());
        assertNull(deal.getDealUniqueId());
        assertNull(deal.getFromCurrencyIsoCode());
        assertNull(deal.getToCurrencyIsoCode());
        assertNull(deal.getDealAmount());
        assertNull(deal.getDealTimestamp());
    }

    @Test
    void testSetNullValues() {
        Deal deal = new Deal();
        deal.setId(1L);
        deal.setDealUniqueId("FX123");
        deal.setFromCurrencyIsoCode("USD");
        deal.setToCurrencyIsoCode("EUR");
        deal.setDealAmount(new BigDecimal("100"));
        deal.setDealTimestamp(LocalDateTime.now());

        // Set to null
        deal.setId(null);
        deal.setDealUniqueId(null);
        deal.setFromCurrencyIsoCode(null);
        deal.setToCurrencyIsoCode(null);
        deal.setDealAmount(null);
        deal.setDealTimestamp(null);

        assertNull(deal.getId());
        assertNull(deal.getDealUniqueId());
        assertNull(deal.getFromCurrencyIsoCode());
        assertNull(deal.getToCurrencyIsoCode());
        assertNull(deal.getDealAmount());
        assertNull(deal.getDealTimestamp());
    }

    @Test
    void testBigDecimalPrecision() {
        Deal deal = new Deal();
        BigDecimal preciseAmount = new BigDecimal("123.456789");
        deal.setDealAmount(preciseAmount);
        assertEquals(preciseAmount, deal.getDealAmount());
        assertEquals(6, deal.getDealAmount().scale());
    }

    @Test
    void testMultipleInstances() {
        Deal deal1 = new Deal();
        deal1.setDealUniqueId("FX001");
        deal1.setDealAmount(new BigDecimal("100"));

        Deal deal2 = new Deal();
        deal2.setDealUniqueId("FX002");
        deal2.setDealAmount(new BigDecimal("200"));

        assertNotEquals(deal1.getDealUniqueId(), deal2.getDealUniqueId());
        assertNotEquals(deal1.getDealAmount(), deal2.getDealAmount());
    }

    @Test
    void testEmptyStrings() {
        Deal deal = new Deal();
        deal.setDealUniqueId("");
        deal.setFromCurrencyIsoCode("");
        deal.setToCurrencyIsoCode("");

        assertEquals("", deal.getDealUniqueId());
        assertEquals("", deal.getFromCurrencyIsoCode());
        assertEquals("", deal.getToCurrencyIsoCode());
    }

    @Test
    void testZeroAmount() {
        Deal deal = new Deal();
        deal.setDealAmount(BigDecimal.ZERO);
        assertEquals(BigDecimal.ZERO, deal.getDealAmount());
    }

    @Test
    void testNegativeAmount() {
        Deal deal = new Deal();
        deal.setDealAmount(new BigDecimal("-100"));
        assertEquals(new BigDecimal("-100"), deal.getDealAmount());
    }

    @Test
    void testVeryLargeId() {
        Deal deal = new Deal();
        deal.setId(Long.MAX_VALUE);
        assertEquals(Long.MAX_VALUE, deal.getId());
    }

    @Test
    void testTimestampEdgeCases() {
        Deal deal = new Deal();

        // Test past date
        LocalDateTime past = LocalDateTime.of(1900, 1, 1, 0, 0);
        deal.setDealTimestamp(past);
        assertEquals(past, deal.getDealTimestamp());

        // Test future date
        LocalDateTime future = LocalDateTime.of(2100, 12, 31, 23, 59);
        deal.setDealTimestamp(future);
        assertEquals(future, deal.getDealTimestamp());
    }

    @Test
    void testCurrencyCodeCases() {
        Deal deal = new Deal();

        // Test lowercase
        deal.setFromCurrencyIsoCode("usd");
        assertEquals("usd", deal.getFromCurrencyIsoCode());

        // Test mixed case
        deal.setToCurrencyIsoCode("EuR");
        assertEquals("EuR", deal.getToCurrencyIsoCode());
    }

    @Test
    void testSpecialCharactersInDealId() {
        Deal deal = new Deal();
        deal.setDealUniqueId("FX-2025-001");
        assertEquals("FX-2025-001", deal.getDealUniqueId());

        deal.setDealUniqueId("FX_2025_002");
        assertEquals("FX_2025_002", deal.getDealUniqueId());
    }
}