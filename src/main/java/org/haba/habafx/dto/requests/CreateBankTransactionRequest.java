package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.haba.habafx.enums.BankTransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateBankTransactionRequest {
    @NotNull(message = "Bank account ID is required")
    private Integer bankAccountId;

    @NotNull(message = "Transaction type is required")
    private BankTransactionType transactionType;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    private String description;

    private String referenceNumber;

    private LocalDate transactionDate;

    private Integer relatedBankAccountId;  // For transfers
}

