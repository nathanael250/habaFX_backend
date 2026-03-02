package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.ArApStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CreditorResponse {
    private Integer id;
    private String name;
    private String contactInfo;
    private BigDecimal amount;
    private Integer currencyId;
    private String currencyCode;
    private Integer accountId;
    private String accountCode;
    private String accountName;
    private String reason;
    private String description;
    private ArApStatus status;
    private Integer entryId;
    private Integer paymentEntryId;
    private LocalDate dueDate;
    private BigDecimal paidAmount;
    private BigDecimal outstandingAmount;
    private Integer createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

