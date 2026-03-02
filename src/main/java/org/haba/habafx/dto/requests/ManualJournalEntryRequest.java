package org.haba.habafx.dto.requests;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ManualJournalEntryRequest {
    @NotNull(message = "Entry date is required")
    private LocalDate entryDate;

    @NotNull(message = "Period is required")
    private String period; // Format: YYYY-MM

    @NotEmpty(message = "Journal lines are required")
    private List<JournalLineRequest> journalLines;

    @Data
    public static class JournalLineRequest {
        @NotNull(message = "Account ID is required")
        private Integer accountId;

        private String description;

        @NotNull(message = "Debit or credit must be provided")
        private BigDecimal debit;

        @NotNull(message = "Debit or credit must be provided")
        private BigDecimal credit;

        private Integer currencyId;

        @JsonAlias("base_debit")
        private BigDecimal baseDebit;

        @JsonAlias("base_credit")
        private BigDecimal baseCredit;

        @JsonAlias("fx_rate_used")
        private BigDecimal fxRateUsed;
    }
}

