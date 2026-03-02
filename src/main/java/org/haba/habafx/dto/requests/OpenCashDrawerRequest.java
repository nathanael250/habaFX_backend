package org.haba.habafx.dto.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class OpenCashDrawerRequest {
    @NotEmpty(message = "At least one currency is required")
    @Valid
    private List<CurrencyOpening> currencies;

    @Data
    public static class CurrencyOpening {
        @NotNull(message = "Currency ID is required")
        private Integer currencyId;

        @NotNull(message = "Opening balance is required")
        @PositiveOrZero(message = "Opening balance must be zero or positive")
        private BigDecimal openingBalance;
    }
}


