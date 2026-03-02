package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.BankAccountStatus;
import org.haba.habafx.enums.BankAccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class BankAccountResponse {
    private Integer id;
    private Integer accountId;
    private String accountCode;
    private String accountName;
    private String bankName;
    private String branch;
    private String accountNumber;
    private BankAccountType accountType;
    private Integer currencyId;
    private String currencyCode;
    private BigDecimal openingBalance;
    private BigDecimal currentBalance;
    private BankAccountStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

