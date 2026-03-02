package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DayCurrencyInventoryResponse {
    private Integer id;
    private Integer currencyId;
    private String currencyCode;
    private String currencyName;
    private BigDecimal openingBalance;
    private BigDecimal bought;
    private BigDecimal sold;
    private BigDecimal systemClosing;
    private BigDecimal actualClosing;
    private BigDecimal variance;
    private String notes;
}

