package com.example.fxdeals.service;

import com.example.fxdeals.entity.Deal;
import com.example.fxdeals.repository.DealRepository;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;


@Service
public class DealService {

    private final DealRepository dealRepository;

    public DealService(DealRepository dealRepository) {
        this.dealRepository = dealRepository;
    }

    public Deal saveDeal(Deal deal) {
        if(dealRepository.existsByDealUniqueId(deal.getDealUniqueId())){
            throw new IllegalArgumentException("Duplicate Deal ID");
        }

        // Example ISO check (simple, could be a Set of valid codes)
        if(!isValidCurrency(deal.getFromCurrencyIsoCode()) || !isValidCurrency(deal.getToCurrencyIsoCode())){
            throw new IllegalArgumentException("Invalid ISO currency code");
        }

        if(deal.getDealAmount() == null || deal.getDealAmount().compareTo(BigDecimal.ZERO) <= 0){
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        if(deal.getDealTimestamp() == null){
            deal.setDealTimestamp(LocalDateTime.now());
        }

        return dealRepository.save(deal);
    }

    private boolean isValidCurrency(String code) {
        return code != null && (code.equals("USD") || code.equals("EUR")); // example
    }

    public List<Deal> getAllDeals() {
        return dealRepository.findAll();
    }


    public Optional<Deal> getDealById(String id) {
        return dealRepository.findById(id);
    }
}
