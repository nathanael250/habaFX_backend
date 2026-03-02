package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.DrawerStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CashDrawerResponse {
    private Integer id;
    private Integer userId;
    private String userName;
    private DrawerStatus status;
    private java.time.LocalDate businessDate;  // Business day this drawer belongs to
    private List<CurrencyBalance> currencies;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private String submittedBy;  // User who submitted for closing
    private LocalDateTime submittedAt;  // When submitted for approval
    private String approvedBy;  // Supervisor who approved
    private LocalDateTime approvedAt;  // When approved
    private String rejectedBy;  // Supervisor who rejected
    private LocalDateTime rejectedAt;  // When rejected
    private String rejectionReason;  // Reason for rejection
    private Integer journalEntryId;  // Float assignment journal entry id
    private String referenceNo;  // Float assignment reference number
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Data
    public static class CurrencyBalance {
        private Integer currencyId;
        private String currencyCode;
        private BigDecimal openingBalance;
        private BigDecimal currentBalance;
        private BigDecimal closingBalance;
        private BigDecimal expectedBalance;  // System-calculated balance (same as currentBalance when closing)
        private BigDecimal variance;  // closingBalance - expectedBalance
        private String varianceStatus;  // "OK", "SHORT", "OVER"
    }
}

