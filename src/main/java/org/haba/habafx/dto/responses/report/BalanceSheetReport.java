package org.haba.habafx.dto.responses.report;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BalanceSheetReport {
    private String period;
    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
    private BigDecimal totalLiabilitiesAndEquity;
}


