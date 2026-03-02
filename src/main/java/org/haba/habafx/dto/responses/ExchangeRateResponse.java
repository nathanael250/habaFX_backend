package org.haba.habafx.dto.responses;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ExchangeRateResponse {
    private Integer id;
    private Integer currencyId;
    private String currencyCode;
    private BigDecimal buyRate;
    private BigDecimal sellRate;
    private LocalDateTime effectiveFrom;
    private LocalDateTime effectiveTo;
    private Boolean isActive;
    private Integer createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

