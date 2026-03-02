package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.CurrencyStatus;

import java.time.LocalDateTime;

@Data
public class CurrencyResponse {
    private Integer id;
    private String code;
    private String name;
    private Boolean isLocal;
    private Integer decimals;
    private CurrencyStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


