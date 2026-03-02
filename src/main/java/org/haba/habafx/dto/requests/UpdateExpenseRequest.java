package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.haba.habafx.enums.ExpensePaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class UpdateExpenseRequest {
    private Integer categoryId;

    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    private Integer currencyId;

    private String description;

    private LocalDate expenseDate;

    private ExpensePaymentMethod paymentMethod;

    private Integer drawerId;  // If paid from cash drawer

    private Integer bankAccountId;  // If paid from bank account
}




