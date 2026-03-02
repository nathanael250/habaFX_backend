package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateExchangeRateRequest;
import org.haba.habafx.dto.requests.UpdateExchangeRateRequest;
import org.haba.habafx.dto.responses.ExchangeRateResponse;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.ExchangeRate;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.ExchangeRateRepository;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExchangeRateService {

    @Autowired
    private ExchangeRateRepository exchangeRateRepository;
    
    @Autowired
    private CurrencyRepository currencyRepository;

    public ExchangeRate getActiveRateForCurrency(Currency currency) {
        Optional<ExchangeRate> rate = exchangeRateRepository.findActiveRateForCurrency(currency, LocalDateTime.now());
        return rate.orElseThrow(() -> new ValidationException(
                "No active rate for " + currency.getCode() + ". Contact supervisor."));
    }

    public ExchangeRateResponse getActiveRateForCurrencyId(Integer currencyId) {
        Currency currency = currencyRepository.findById(currencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Currency", currencyId));
        ExchangeRate rate = getActiveRateForCurrency(currency);
        return mapToResponse(rate);
    }

    public ExchangeRateResponse getActiveRateForCurrencyCode(String currencyCode) {
        String normalizedCode = currencyCode == null ? null : currencyCode.trim().toUpperCase();
        Currency currency = currencyRepository.findByCode(normalizedCode)
                .orElseThrow(() -> new ResourceNotFoundException("Currency with code: " + currencyCode));
        ExchangeRate rate = getActiveRateForCurrency(currency);
        return mapToResponse(rate);
    }

    public List<ExchangeRateResponse> getAllExchangeRates() {
        return exchangeRateRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ExchangeRateResponse getExchangeRateById(Integer id) {
        ExchangeRate rate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange Rate", id));
        return mapToResponse(rate);
    }

    public ExchangeRateResponse createExchangeRate(CreateExchangeRateRequest request) {
        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        LocalDateTime effectiveFrom = request.getEffectiveFrom() != null
                ? request.getEffectiveFrom()
                : LocalDateTime.now();

        // Check for duplicate effective_from date
        if (exchangeRateRepository.existsByCurrencyAndEffectiveFrom(currency, effectiveFrom, null)) {
            throw new ValidationException("An exchange rate already exists for this currency with the same effective from date");
        }

        ExchangeRate rate = new ExchangeRate();
        rate.setCurrency(currency);
        rate.setBaseRateType(org.haba.habafx.enums.TransactionSide.BUY);
        rate.setBuyRate(request.getBuyRate());
        rate.setSellRate(request.getSellRate());
        rate.setCalculationMode(org.haba.habafx.enums.RateCalculationMode.MANUAL);
        rate.setEffectiveFrom(effectiveFrom);
        rate.setEffectiveTo(request.getEffectiveTo());
        Boolean isActive = request.getIsActive() != null ? request.getIsActive() : true;
        rate.setIsActive(isActive);
        
        User currentUser = SecurityUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ValidationException("User not authenticated");
        }
        rate.setCreatedBy(currentUser);
        rate.setCreatedAt(LocalDateTime.now());
        rate.setUpdatedAt(LocalDateTime.now());

        if (Boolean.TRUE.equals(isActive)) {
            LocalDateTime now = LocalDateTime.now();
            List<ExchangeRate> activeRates = exchangeRateRepository.findByCurrencyAndIsActive(currency, true);
            for (ExchangeRate active : activeRates) {
                active.setIsActive(false);
                if (active.getEffectiveTo() == null || active.getEffectiveTo().isAfter(now)) {
                    active.setEffectiveTo(now);
                }
                active.setUpdatedAt(now);
            }
            if (!activeRates.isEmpty()) {
                exchangeRateRepository.saveAll(activeRates);
            }
            rate.setEffectiveTo(null);
        }

        rate = exchangeRateRepository.save(rate);
        return mapToResponse(rate);
    }

    public ExchangeRateResponse updateExchangeRate(Integer id, UpdateExchangeRateRequest request) {
        ExchangeRate rate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange Rate", id));

        // Update fields
        if (request.getBuyRate() != null) {
            rate.setBuyRate(request.getBuyRate());
        }
        if (request.getSellRate() != null) {
            rate.setSellRate(request.getSellRate());
        }
        if (request.getEffectiveFrom() != null) {
            rate.setEffectiveFrom(request.getEffectiveFrom());
        }
        if (request.getClearEffectiveTo() != null && request.getClearEffectiveTo()) {
            rate.setEffectiveTo(null);
        } else if (request.getEffectiveTo() != null) {
            rate.setEffectiveTo(request.getEffectiveTo());
        }
        if (request.getIsActive() != null) {
            boolean isActive = request.getIsActive();
            rate.setIsActive(isActive);
            if (isActive) {
                LocalDateTime now = LocalDateTime.now();
                List<ExchangeRate> activeRates = exchangeRateRepository
                        .findByCurrencyAndIsActive(rate.getCurrency(), true);
                for (ExchangeRate active : activeRates) {
                    if (!active.getId().equals(rate.getId())) {
                        active.setIsActive(false);
                        if (active.getEffectiveTo() == null || active.getEffectiveTo().isAfter(now)) {
                            active.setEffectiveTo(now);
                        }
                        active.setUpdatedAt(now);
                    }
                }
                if (!activeRates.isEmpty()) {
                    exchangeRateRepository.saveAll(activeRates);
                }
                rate.setEffectiveTo(null);
            } else if (rate.getEffectiveTo() == null) {
                rate.setEffectiveTo(LocalDateTime.now());
            }
        }

        rate.setUpdatedAt(LocalDateTime.now());
        rate = exchangeRateRepository.save(rate);
        return mapToResponse(rate);
    }

    public void deleteExchangeRate(Integer id) {
        ExchangeRate rate = exchangeRateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exchange Rate", id));
        exchangeRateRepository.delete(rate);
    }

    private ExchangeRateResponse mapToResponse(ExchangeRate rate) {
        ExchangeRateResponse response = new ExchangeRateResponse();
        response.setId(rate.getId());
        response.setCurrencyId(rate.getCurrency().getId());
        response.setCurrencyCode(rate.getCurrency().getCode());
        response.setBuyRate(rate.getBuyRate());
        response.setSellRate(rate.getSellRate());
        response.setEffectiveFrom(rate.getEffectiveFrom());
        response.setEffectiveTo(rate.getEffectiveTo());
        response.setIsActive(rate.getIsActive());
        response.setCreatedById(rate.getCreatedBy().getId());
        response.setCreatedByName(rate.getCreatedBy().getName());
        response.setCreatedAt(rate.getCreatedAt());
        response.setUpdatedAt(rate.getUpdatedAt());
        return response;
    }
}
