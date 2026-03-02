package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.CashMovementType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CashMovementResponse {
    private Integer id;
    private Integer drawerId;
    private CashMovementType movementType;
    private String referenceType;
    private Integer referenceId;
    private BigDecimal amount;
    private String note;
    private Integer createdById;
    private String createdByName;
    private LocalDateTime createdAt;
}


