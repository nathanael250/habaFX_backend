package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Response DTO for drawer opening suggestions.
 * Contains vault balances, default floats, and suggested opening amounts per currency.
 */
@Data
public class DrawerOpeningSuggestionResponse {
    private Integer userId;
    private String userName;
    private List<CurrencySuggestion> suggestions;
    private Boolean carryForwardEnabled;

    @Data
    public static class CurrencySuggestion {
        private Integer currencyId;
        private String currencyCode;
        private BigDecimal vaultBalance;
        private BigDecimal defaultFloat;
        private BigDecimal suggestedOpening;
        private BigDecimal previousDayClosing; // If carry-forward is enabled
    }
}


