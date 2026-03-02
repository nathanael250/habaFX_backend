package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.ExpensePaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ExpenseResponse {
    private Integer id;
    private Integer categoryId;
    private String categoryName;
    private BigDecimal amount;
    private Integer currencyId;
    private String currencyCode;
    private String description;
    private LocalDate expenseDate;
    private ExpensePaymentMethod paymentMethod;
    private Integer drawerId;
    private Integer bankAccountId;
    private Integer entryId;
    private Integer createdById;
    private String createdByName;
    private LocalDateTime createdAt;
}

