package org.haba.habafx.dto.responses.report;

import lombok.Data;
import org.haba.habafx.enums.CashMovementType;
import org.haba.habafx.enums.DrawerStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CashDrawerReport {
    private Integer drawerId;
    private Integer userId;
    private String userName;
    private String currencyCode;
    private BigDecimal openingBalance;
    private BigDecimal closingBalance;
    private DrawerStatus status;
    private List<MovementDetail> movements;

    @Data
    public static class MovementDetail {
        private CashMovementType type;
        private BigDecimal amount;
        private String note;
        private LocalDateTime createdAt;
    }
}


