package org.haba.habafx.dto.responses.report;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class TrialBalanceReport {
    private String period;
    private List<AccountBalance> accountBalances;
    private BigDecimal totalDebit;
    private BigDecimal totalCredit;

    @Data
    public static class AccountBalance {
        private String accountCode;
        private String accountName;
        private BigDecimal debit;
        private BigDecimal credit;
    }
}


