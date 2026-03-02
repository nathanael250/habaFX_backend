package org.haba.habafx.dto.responses.report;

import lombok.Data;
import org.haba.habafx.enums.TransactionSide;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DailyTransactionReport {
    private LocalDate date;
    private Integer totalTransactions;
    private BigDecimal totalBuyAmount;
    private BigDecimal totalSellAmount;
    private List<TransactionDetail> transactions;

    @Data
    public static class TransactionDetail {
        private Integer id;
        private String clientName;
        private TransactionSide side;
        private String tradedCurrency;
        private BigDecimal amountTraded;
        private BigDecimal localAmount;
        private BigDecimal rate;
        private LocalDateTime createdAt;
    }
}


