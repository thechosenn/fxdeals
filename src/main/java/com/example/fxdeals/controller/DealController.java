package com.example.fxdeals.controller;

import com.example.fxdeals.entity.Deal;
import com.example.fxdeals.service.DealService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/api/deals")
public class DealController {

    private final DealService dealService;

    public DealController(DealService dealService) {
        this.dealService = dealService;
    }

    @PostMapping
    public ResponseEntity<?> createDeal(@RequestBody Map<String, Object> payload) {
        try {
            // Validate required fields
            if (!payload.containsKey("dealUniqueId") ||
                    !payload.containsKey("fromCurrencyIsoCode") ||
                    !payload.containsKey("toCurrencyIsoCode") ||
                    !payload.containsKey("dealAmount")) {
                return ResponseEntity.badRequest().body("Missing required fields");
            }

            String dealUniqueId = payload.get("dealUniqueId").toString();
            String fromCurrency = payload.get("fromCurrencyIsoCode").toString();
            String toCurrency = payload.get("toCurrencyIsoCode").toString();

            // Validate dealAmount type
            Object amountObj = payload.get("dealAmount");
            if (!(amountObj instanceof Number)) {
                return ResponseEntity.badRequest().body("Invalid field type");
            }

            // Convert amount to BigDecimal
            BigDecimal dealAmount = BigDecimal.valueOf(((Number) amountObj).doubleValue());
            if (dealAmount.compareTo(BigDecimal.ZERO) == 0) {
                dealAmount = null;
            }

            Deal deal = new Deal();
            deal.setDealUniqueId(dealUniqueId);
            deal.setFromCurrencyIsoCode(fromCurrency);
            deal.setToCurrencyIsoCode(toCurrency);
            deal.setDealAmount(dealAmount);

            // Optional timestamp
            if (payload.containsKey("dealTimestamp")) {
                deal.setDealTimestamp(java.time.LocalDateTime.parse(payload.get("dealTimestamp").toString()));
            }

            Deal saved = dealService.saveDeal(deal);
            return ResponseEntity.ok(saved);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity<?> getDeal(@PathVariable String id) {
        return dealService.getDealById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    @PostMapping("/import")
    public ResponseEntity<List<Map<String, String>>> importDeals(@RequestBody List<Map<String, Object>> dealsPayload) {
        List<Map<String, String>> results = new ArrayList<>();

        for (Map<String, Object> payload : dealsPayload) {
            try {
                // Validate required fields
                if (!payload.containsKey("dealUniqueId") ||
                        !payload.containsKey("fromCurrencyIsoCode") ||
                        !payload.containsKey("toCurrencyIsoCode") ||
                        !payload.containsKey("dealAmount")) {
                    results.add(Map.of("status", "FAILURE"));
                    continue;
                }

                String dealUniqueId = payload.get("dealUniqueId").toString();
                String fromCurrency = payload.get("fromCurrencyIsoCode").toString();
                String toCurrency = payload.get("toCurrencyIsoCode").toString();

                Object amountObj = payload.get("dealAmount");
                if (!(amountObj instanceof Number)) {
                    results.add(Map.of("status", "FAILURE"));
                    continue;
                }

                // Convert amount to BigDecimal
                BigDecimal dealAmount = BigDecimal.valueOf(((Number) amountObj).doubleValue());
                if (dealAmount.compareTo(BigDecimal.ZERO) == 0) {
                    dealAmount = null;
                }

                Deal deal = new Deal();
                deal.setDealUniqueId(dealUniqueId);
                deal.setFromCurrencyIsoCode(fromCurrency);
                deal.setToCurrencyIsoCode(toCurrency);
                deal.setDealAmount(dealAmount);

                // Optional timestamp
                if (payload.containsKey("dealTimestamp")) {
                    deal.setDealTimestamp(java.time.LocalDateTime.parse(payload.get("dealTimestamp").toString()));
                }

                dealService.saveDeal(deal);
                results.add(Map.of("status", "SUCCESS"));

            } catch (Exception e) {
                results.add(Map.of("status", "FAILURE"));
            }
        }

        return ResponseEntity.status(HttpStatus.MULTI_STATUS).body(results);
    }

}
