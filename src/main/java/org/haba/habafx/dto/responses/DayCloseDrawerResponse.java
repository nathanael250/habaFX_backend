package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DayCloseDrawerResponse {
    private Integer id;
    private Integer drawerId;
    private Integer userId;
    private String userName;
    private Integer currencyId;
    private String currencyCode;
    private BigDecimal openingBalance;
    private BigDecimal systemBalance;
    private BigDecimal physicalCount;
    private BigDecimal variance;
    private String notes;
}

