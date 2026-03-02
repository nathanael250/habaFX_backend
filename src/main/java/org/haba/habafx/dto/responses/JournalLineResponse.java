package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class JournalLineResponse {
    private Integer id;
    private Integer journalEntryId;
    private Integer accountId;
    private String accountCode;
    private String accountName;
    private String description;
    private BigDecimal debit;
    private BigDecimal credit;
    private Integer currencyId;
    private String currencyCode;
    private BigDecimal baseDebit;
    private BigDecimal baseCredit;
    private Integer baseCurrencyId;
    private String baseCurrencyCode;
    private BigDecimal fxRateUsed;
}

