package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.PeriodStatus;

import java.time.LocalDateTime;

@Data
public class AccountingPeriodResponse {
    private Integer id;
    private String period;
    private PeriodStatus status;
    private Integer lockedById;
    private String lockedByName;
    private LocalDateTime lockedAt;
    private LocalDateTime createdAt;
}


