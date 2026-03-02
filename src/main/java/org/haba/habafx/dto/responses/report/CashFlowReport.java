package org.haba.habafx.dto.responses.report;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CashFlowReport {
    private String period;
    private BigDecimal operatingActivities;
    private BigDecimal investingActivities;
    private BigDecimal financingActivities;
    private BigDecimal netCashFlow;
}


