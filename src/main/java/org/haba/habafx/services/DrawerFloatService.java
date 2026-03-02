package org.haba.habafx.services;

import org.haba.habafx.entities.Currency;
import org.haba.habafx.repositories.CurrencyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service to manage default drawer float amounts per currency.
 * This can be stored in system settings or a simple configuration.
 * For now, we'll use a simple in-memory map that can be extended later.
 */
@Service
@Transactional(readOnly = true)
public class DrawerFloatService {

    private final CurrencyRepository currencyRepository;
    
    // Default float amounts per currency (can be moved to database later)
    // Format: currency code -> default float amount
    private static final Map<String, BigDecimal> DEFAULT_FLOATS = new HashMap<>();
    
    static {
        // Default float amounts (can be configured via settings later)
        DEFAULT_FLOATS.put("RWF", new BigDecimal("500000"));
        DEFAULT_FLOATS.put("USD", new BigDecimal("200"));
        DEFAULT_FLOATS.put("EUR", new BigDecimal("100"));
        DEFAULT_FLOATS.put("GBP", new BigDecimal("100"));
    }

    @Autowired
    public DrawerFloatService(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    /**
     * Get default float amount for a currency.
     * 
     * @param currencyId The currency ID
     * @return Default float amount, or ZERO if not configured
     */
    public BigDecimal getDefaultFloat(Integer currencyId) {
        Currency currency = currencyRepository.findById(currencyId)
                .orElseThrow(() -> new RuntimeException("Currency not found: " + currencyId));
        
        return DEFAULT_FLOATS.getOrDefault(currency.getCode(), BigDecimal.ZERO);
    }

    /**
     * Get default float amounts for all currencies.
     * 
     * @return Map of currency ID to default float amount
     */
    public Map<Integer, BigDecimal> getAllDefaultFloats() {
        List<Currency> currencies = currencyRepository.findAll();
        Map<Integer, BigDecimal> floats = new HashMap<>();

        for (Currency currency : currencies) {
            BigDecimal defaultFloat = getDefaultFloat(currency.getId());
            floats.put(currency.getId(), defaultFloat);
        }

        return floats;
    }

    /**
     * Calculate suggested opening amount for a currency.
     * Logic: min(default_float, vault_balance)
     * 
     * @param currencyId The currency ID
     * @param vaultBalance The current vault balance
     * @return Suggested opening amount
     */
    public BigDecimal calculateSuggestedOpening(Integer currencyId, BigDecimal vaultBalance) {
        BigDecimal defaultFloat = getDefaultFloat(currencyId);
        
        // If vault balance is less than default float, use vault balance
        if (vaultBalance.compareTo(defaultFloat) < 0) {
            return vaultBalance.max(BigDecimal.ZERO); // Don't suggest negative
        }
        
        return defaultFloat;
    }

    /**
     * Calculate suggested opening amounts for all currencies.
     * 
     * @param vaultBalances Map of currency ID to vault balance
     * @return Map of currency ID to suggested opening amount
     */
    public Map<Integer, BigDecimal> calculateAllSuggestedOpenings(Map<Integer, BigDecimal> vaultBalances) {
        Map<Integer, BigDecimal> suggestions = new HashMap<>();
        
        for (Map.Entry<Integer, BigDecimal> entry : vaultBalances.entrySet()) {
            Integer currencyId = entry.getKey();
            BigDecimal vaultBalance = entry.getValue();
            BigDecimal suggested = calculateSuggestedOpening(currencyId, vaultBalance);
            suggestions.put(currencyId, suggested);
        }
        
        return suggestions;
    }
}


