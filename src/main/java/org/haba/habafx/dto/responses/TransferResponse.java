package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransferResponse {
    private Integer fromDrawerId;
    private Integer toDrawerId;
    private Boolean toVault;
    private Integer currencyId;
    private String currencyCode;
    private BigDecimal amount;
    private LocalDateTime transferredAt;
    private String transferredBy;
    private String note;
}
