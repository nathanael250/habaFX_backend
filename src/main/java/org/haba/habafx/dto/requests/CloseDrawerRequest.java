package org.haba.habafx.dto.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CloseDrawerRequest {
    // Currencies array is optional - if empty/null, current balances will be used as closing balances
    @Valid
    private List<CurrencyClosing> currencies;
    
    private String note;

    @Data
    public static class CurrencyClosing {
        @NotNull(message = "Currency ID is required")
        private Integer currencyId;
        
        @NotNull(message = "Closing balance is required")
        private java.math.BigDecimal closingBalance;
    }
}

