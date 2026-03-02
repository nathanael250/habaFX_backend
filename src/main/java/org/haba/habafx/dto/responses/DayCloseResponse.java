package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.DayCloseStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DayCloseResponse {
    private Integer id;
    private LocalDate closeDate;
    private Integer closedById;
    private String closedByName;
    private DayCloseStatus status;
    private BigDecimal totalCashExpected;
    private BigDecimal totalCashActual;
    private BigDecimal totalVariance;
    private Integer totalTransactions;
    private BigDecimal totalBuyAmount;
    private BigDecimal totalSellAmount;
    private BigDecimal totalProfit;
    private String notes;
    private LocalDateTime closedAt;
    private List<DayCurrencyInventoryResponse> currencyInventories;
    private List<DayCloseDrawerResponse> drawers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

