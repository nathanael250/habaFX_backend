package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.haba.habafx.enums.ExpensePaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateExpenseRequest {
    @NotNull(message = "Category ID is required")
    private Integer categoryId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    private String description;

    private LocalDate expenseDate;

    @NotNull(message = "Payment method is required")
    private ExpensePaymentMethod paymentMethod = ExpensePaymentMethod.CASH;

    private Integer drawerId;  // If paid from cash drawer

    private Integer bankAccountId;  // If paid from bank account
}

