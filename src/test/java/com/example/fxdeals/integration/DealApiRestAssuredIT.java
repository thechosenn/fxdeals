package com.example.fxdeals.integration;

import com.example.fxdeals.entity.Deal;
import com.example.fxdeals.repository.DealRepository;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DealApiRestAssuredIT extends AbstractIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private DealRepository dealRepository;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        dealRepository.deleteAll();
    }

    // ========== Existing Test (Keep This) ==========

    @Test
    void testAddDealRestAssured() {
        String json = """
        {
            "dealUniqueId": "FX3001",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 1500
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200)
                .body("dealUniqueId", equalTo("FX3001"));
    }

    // ========== NEW Integration Tests ==========

    @Test
    void testCreateDeal_FullEndToEnd() {
        String json = """
        {
            "dealUniqueId": "FX5001",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 2500.75
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200)
                .body("dealUniqueId", equalTo("FX5001"))
                .body("fromCurrencyIsoCode", equalTo("USD"))
                .body("toCurrencyIsoCode", equalTo("EUR"))
                .body("dealAmount", equalTo(2500.75f))
                .body("dealTimestamp", notNullValue());

        // Verify in database
        List<Deal> deals = dealRepository.findAll();
        assertEquals(1, deals.size());
        assertEquals("FX5001", deals.get(0).getDealUniqueId());
        assertEquals(new BigDecimal("2500.75"), deals.get(0).getDealAmount());
    }

    @Test
    void testCreateDeal_DuplicateId() {
        // Create first deal
        String json = """
        {
            "dealUniqueId": "FX5002",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 1000
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200);

        // Try to create duplicate
        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(400)
                .body(containsString("Duplicate Deal ID"));
    }

    @Test
    void testCreateDeal_InvalidCurrency() {
        String json = """
        {
            "dealUniqueId": "FX5003",
            "fromCurrencyIsoCode": "XXX",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 1000
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(400)
                .body(containsString("Invalid ISO currency code"));

        // Verify nothing was saved
        assertEquals(0, dealRepository.count());
    }

    @Test
    void testCreateDeal_NegativeAmount() {
        String json = """
        {
            "dealUniqueId": "FX5004",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": -100
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(400)
                .body(containsString("Amount must be greater than zero"));
    }

    @Test
    void testCreateDeal_WithTimestamp() {
        String json = """
        {
            "dealUniqueId": "FX5005",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 500,
            "dealTimestamp": "2025-11-16T15:30:00"
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200)
                .body("dealTimestamp", equalTo("2025-11-16T15:30:00"));

        // Verify timestamp in database
        Deal savedDeal = dealRepository.findAll().get(0);
        assertEquals(LocalDateTime.of(2025, 11, 16, 15, 30, 0), savedDeal.getDealTimestamp());
    }

    @Test
    void testGetDeal_Found() {
        // Create a deal first
        Deal deal = new Deal();
        deal.setDealUniqueId("FX5006");
        deal.setFromCurrencyIsoCode("USD");
        deal.setToCurrencyIsoCode("EUR");
        deal.setDealAmount(new BigDecimal("750"));
        deal.setDealTimestamp(LocalDateTime.now());
        dealRepository.save(deal);

        given()
                .when()
                .get("/api/deals/FX5006")
                .then()
                .statusCode(200)
                .body("dealUniqueId", equalTo("FX5006"))
                .body("dealAmount", equalTo(750f));
    }

    @Test
    void testGetDeal_NotFound() {
        given()
                .when()
                .get("/api/deals/FX9999")
                .then()
                .statusCode(404);
    }

    @Test
    void testImportDeals_Success() {
        String json = """
        [
            {"dealUniqueId":"FX6001","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100},
            {"dealUniqueId":"FX6002","fromCurrencyIsoCode":"EUR","toCurrencyIsoCode":"USD","dealAmount":200},
            {"dealUniqueId":"FX6003","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":300}
        ]
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals/import")
                .then()
                .statusCode(207)
                .body("size()", equalTo(3))
                .body("[0].status", equalTo("SUCCESS"))
                .body("[1].status", equalTo("SUCCESS"))
                .body("[2].status", equalTo("SUCCESS"));

        // Verify all deals were saved
        assertEquals(3, dealRepository.count());
    }

    @Test
    void testImportDeals_PartialFailure() {
        String json = """
        [
            {"dealUniqueId":"FX6010","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100},
            {"fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":200},
            {"dealUniqueId":"FX6012","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":300}
        ]
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals/import")
                .then()
                .statusCode(207)
                .body("[0].status", equalTo("SUCCESS"))
                .body("[1].status", equalTo("FAILURE"))
                .body("[2].status", equalTo("SUCCESS"));

        // Verify only 2 deals were saved
        assertEquals(2, dealRepository.count());
    }

    @Test
    void testImportDeals_AllFailures() {
        String json = """
        [
            {"fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100},
            {"dealUniqueId":"FX6021"},
            {"dealUniqueId":"FX6022","dealAmount":"invalid"}
        ]
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals/import")
                .then()
                .statusCode(207)
                .body("[0].status", equalTo("FAILURE"))
                .body("[1].status", equalTo("FAILURE"))
                .body("[2].status", equalTo("FAILURE"));

        // Verify nothing was saved
        assertEquals(0, dealRepository.count());
    }

    @Test
    void testImportDeals_DuplicateInBatch() {
        String json = """
        [
            {"dealUniqueId":"FX6030","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":100},
            {"dealUniqueId":"FX6030","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":200}
        ]
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals/import")
                .then()
                .statusCode(207)
                .body("[0].status", equalTo("SUCCESS"))
                .body("[1].status", equalTo("FAILURE"));

        // Verify only first deal was saved
        assertEquals(1, dealRepository.count());
    }

    @Test
    void testImportDeals_WithZeroAmount() {
        String json = """
        [
            {"dealUniqueId":"FX6040","fromCurrencyIsoCode":"USD","toCurrencyIsoCode":"EUR","dealAmount":0}
        ]
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals/import")
                .then()
                .statusCode(207)
                .body("[0].status", equalTo("SUCCESS"));
    }

    @Test
    void testMultipleDealsCreation() {
        // Create multiple deals sequentially
        for (int i = 1; i <= 5; i++) {
            String json = String.format("""
            {
                "dealUniqueId": "FX700%d",
                "fromCurrencyIsoCode": "USD",
                "toCurrencyIsoCode": "EUR",
                "dealAmount": %d00
            }
            """, i, i);

            given()
                    .contentType(ContentType.JSON)
                    .body(json)
                    .when()
                    .post("/api/deals")
                    .then()
                    .statusCode(200);
        }

        // Verify all were saved
        assertEquals(5, dealRepository.count());
    }

    @Test
    void testCreateDeal_EURtoUSD() {
        String json = """
        {
            "dealUniqueId": "FX8001",
            "fromCurrencyIsoCode": "EUR",
            "toCurrencyIsoCode": "USD",
            "dealAmount": 3000
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200)
                .body("fromCurrencyIsoCode", equalTo("EUR"))
                .body("toCurrencyIsoCode", equalTo("USD"));
    }

    @Test
    void testCreateDeal_VerySmallAmount() {
        String json = """
        {
            "dealUniqueId": "FX8002",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 0.01
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200)
                .body("dealAmount", equalTo(0.01f));
    }

    @Test
    void testCreateDeal_VeryLargeAmount() {
        String json = """
        {
            "dealUniqueId": "FX8003",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 999999999
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200)
                .body("dealAmount", equalTo(999999999f));
    }

    @Test
    void testImportDeals_EmptyArray() {
        String json = "[]";

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals/import")
                .then()
                .statusCode(207)
                .body("size()", equalTo(0));
    }

    @Test
    void testCreateDeal_MissingRequiredFields() {
        String json = """
        {
            "dealUniqueId": "FX9001",
            "fromCurrencyIsoCode": "USD"
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(400)
                .body(containsString("Missing required fields"));
    }

    @Test
    void testDatabasePersistence() {
        // Create a deal
        String json = """
        {
            "dealUniqueId": "FX9100",
            "fromCurrencyIsoCode": "USD",
            "toCurrencyIsoCode": "EUR",
            "dealAmount": 555
        }
        """;

        given()
                .contentType(ContentType.JSON)
                .body(json)
                .when()
                .post("/api/deals")
                .then()
                .statusCode(200);

        // Verify it persists in the database
        Deal savedDeal = dealRepository.findAll().stream()
                .filter(d -> d.getDealUniqueId().equals("FX9100"))
                .findFirst()
                .orElse(null);

        assertNotNull(savedDeal);
        assertEquals("FX9100", savedDeal.getDealUniqueId());
        assertEquals("USD", savedDeal.getFromCurrencyIsoCode());
        assertEquals("EUR", savedDeal.getToCurrencyIsoCode());
        assertEquals(new BigDecimal("555"), savedDeal.getDealAmount());
        assertNotNull(savedDeal.getDealTimestamp());
    }
}