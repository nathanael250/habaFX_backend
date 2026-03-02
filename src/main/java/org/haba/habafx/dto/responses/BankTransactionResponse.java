package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.BankTransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BankTransactionResponse {
    private Integer id;
    private Integer bankAccountId;
    private String bankAccountNumber;
    private BankTransactionType transactionType;
    private BigDecimal amount;
    private Integer currencyId;
    private String currencyCode;
    private String description;
    private String referenceNumber;
    private LocalDate transactionDate;
    private Integer entryId;
    private Integer relatedBankAccountId;
    private Integer createdById;
    private String createdByName;
    private LocalDateTime createdAt;
}

