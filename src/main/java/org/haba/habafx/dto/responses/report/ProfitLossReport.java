package org.haba.habafx.dto.responses.report;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProfitLossReport {
    private String period;
    private BigDecimal totalIncome;
    private BigDecimal totalExpense;
    private BigDecimal netProfit;
}


