package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateCurrencyRequest;
import org.haba.habafx.dto.requests.UpdateCurrencyRequest;
import org.haba.habafx.dto.responses.CurrencyResponse;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.enums.CurrencyStatus;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.CurrencyRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public CurrencyService(CurrencyRepository currencyRepository, ModelMapper modelMapper) {
        this.currencyRepository = currencyRepository;
        this.modelMapper = modelMapper;
    }

    public CurrencyResponse createCurrency(CreateCurrencyRequest request) {
        if (currencyRepository.existsByCode(request.getCode())) {
            throw new ValidationException("Currency code already exists");
        }

        Currency currency = modelMapper.map(request, Currency.class);
        currency = currencyRepository.save(currency);
        return modelMapper.map(currency, CurrencyResponse.class);
    }

    public CurrencyResponse getCurrencyById(Integer id) {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currency", id));
        return modelMapper.map(currency, CurrencyResponse.class);
    }

    public List<CurrencyResponse> getAllCurrencies() {
        return currencyRepository.findAll().stream()
                .map(currency -> modelMapper.map(currency, CurrencyResponse.class))
                .collect(Collectors.toList());
    }

    public List<CurrencyResponse> getActiveCurrencies() {
        return currencyRepository.findByStatus(org.haba.habafx.enums.CurrencyStatus.ACTIVE).stream()
                .map(currency -> modelMapper.map(currency, CurrencyResponse.class))
                .collect(Collectors.toList());
    }

    public CurrencyResponse updateCurrency(Integer id, UpdateCurrencyRequest request) {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currency", id));

        if (request.getCode() != null) {
            String newCode = request.getCode().trim().toUpperCase();
            if (newCode.length() != 3) {
                throw new ValidationException("Currency code must be 3 characters");
            }
            if (!newCode.equals(currency.getCode()) && currencyRepository.existsByCode(newCode)) {
                throw new ValidationException("Currency code already exists");
            }
            currency.setCode(newCode);
        }

        if (request.getName() != null) {
            currency.setName(request.getName().trim());
        }

        if (request.getIsLocal() != null) {
            currency.setIsLocal(request.getIsLocal());
        }

        if (request.getDecimals() != null) {
            currency.setDecimals(request.getDecimals());
        }

        CurrencyStatus nextStatus = request.getStatus();
        if (nextStatus == null && request.getIsActive() != null) {
            nextStatus = request.getIsActive() ? CurrencyStatus.ACTIVE : CurrencyStatus.INACTIVE;
        }
        if (nextStatus != null) {
            currency.setStatus(nextStatus);
        }

        currency = currencyRepository.save(currency);
        return modelMapper.map(currency, CurrencyResponse.class);
    }

    public Currency getEntityById(Integer id) {
        return currencyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Currency", id));
    }

    public Currency getEntityByCode(String code) {
        return currencyRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Currency with code: " + code));
    }
}

