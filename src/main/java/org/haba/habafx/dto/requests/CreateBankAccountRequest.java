package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.haba.habafx.enums.BankAccountType;

import java.math.BigDecimal;

@Data
public class CreateBankAccountRequest {
    @NotNull(message = "Account ID (chart of accounts) is required")
    private Integer accountId;

    @NotBlank(message = "Bank name is required")
    private String bankName;

    private String branch;

    @NotBlank(message = "Account number is required")
    private String accountNumber;

    @NotNull(message = "Account type is required")
    private BankAccountType accountType = BankAccountType.CHECKING;

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    private BigDecimal openingBalance = BigDecimal.ZERO;
}

