package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class GeneralLedgerSummaryResponse {
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private BigDecimal netBalance;
    private Integer baseCurrencyId;
    private String baseCurrencyCode;
}
