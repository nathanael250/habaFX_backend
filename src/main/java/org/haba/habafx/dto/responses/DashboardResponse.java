package org.haba.habafx.dto.responses;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DashboardResponse {
    private BigDecimal totalDailyTransactions;
    private Integer totalTransactionsCount;
    private Integer openDrawersCount;
    private List<ActiveRateSummary> activeRates;
    private DailySalesSummary dailySales;
    private List<TradingChartData> tradingChartData;

    @Data
    public static class ActiveRateSummary {
        private String currencyCode;
        private BigDecimal buyRate;
        private BigDecimal sellRate;
    }

    @Data
    public static class DailySalesSummary {
        private BigDecimal totalBuy;
        private BigDecimal totalSell;
        private Integer buyCount;
        private Integer sellCount;
    }

    @Data
    public static class TradingChartData {
        private String date;        // ISO date string (YYYY-MM-DD)
        private BigDecimal buy;      // Buy amount for this date (in RWF)
        private BigDecimal sell;     // Sell amount for this date (in RWF)
    }
}


