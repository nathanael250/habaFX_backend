package org.haba.habafx.services;

import org.haba.habafx.dto.responses.DashboardResponse;
import org.haba.habafx.entities.ExchangeRate;
import org.haba.habafx.entities.FxTransaction;
import org.haba.habafx.enums.CurrencyStatus;
import org.haba.habafx.enums.DrawerStatus;
import org.haba.habafx.enums.TransactionSide;
import org.haba.habafx.repositories.CashDrawerRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.ExchangeRateRepository;
import org.haba.habafx.repositories.FxTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private final FxTransactionRepository fxTransactionRepository;
    private final CashDrawerRepository cashDrawerRepository;
    private final ExchangeRateRepository exchangeRateRepository;
    private final CurrencyRepository currencyRepository;

    @Autowired
    public DashboardService(FxTransactionRepository fxTransactionRepository,
                           CashDrawerRepository cashDrawerRepository,
                           ExchangeRateRepository exchangeRateRepository,
                           CurrencyRepository currencyRepository) {
        this.fxTransactionRepository = fxTransactionRepository;
        this.cashDrawerRepository = cashDrawerRepository;
        this.exchangeRateRepository = exchangeRateRepository;
        this.currencyRepository = currencyRepository;
    }

    public DashboardResponse getDashboardData() {
        DashboardResponse response = new DashboardResponse();

        // Get today's date range
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        // Get today's transactions
        List<FxTransaction> todayTransactions = fxTransactionRepository.findByDateRange(startOfDay, endOfDay);

        // Calculate totals
        // totalDailyTransactions: Sum of all transaction values (buy + sell) for today in RWF
        BigDecimal totalDailyTransactions = todayTransactions.stream()
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        response.setTotalDailyTransactions(totalDailyTransactions);
        
        // totalTransactionsCount: Total number of transactions (all time)
        response.setTotalTransactionsCount((int) fxTransactionRepository.count());

        // Calculate buy/sell summary
        DashboardResponse.DailySalesSummary salesSummary = new DashboardResponse.DailySalesSummary();
        BigDecimal totalBuy = todayTransactions.stream()
                .filter(t -> t.getSide() == TransactionSide.BUY)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalSell = todayTransactions.stream()
                .filter(t -> t.getSide() == TransactionSide.SELL)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        salesSummary.setTotalBuy(totalBuy);
        salesSummary.setTotalSell(totalSell);
        salesSummary.setBuyCount((int) todayTransactions.stream()
                .filter(t -> t.getSide() == TransactionSide.BUY).count());
        salesSummary.setSellCount((int) todayTransactions.stream()
                .filter(t -> t.getSide() == TransactionSide.SELL).count());
        response.setDailySales(salesSummary);

        // Get open drawers count
        long openDrawersCount = cashDrawerRepository.findByStatus(DrawerStatus.OPEN).size();
        response.setOpenDrawersCount((int) openDrawersCount);

        // Get active rates - one latest rate per active currency
        LocalDateTime now = LocalDateTime.now();
        List<DashboardResponse.ActiveRateSummary> activeRates = currencyRepository
                .findByStatus(CurrencyStatus.ACTIVE)
                .stream()
                .map(currency -> exchangeRateRepository.findActiveRateForCurrency(currency, now))
                .filter(java.util.Optional::isPresent)
                .map(java.util.Optional::get)
                .map(er -> {
                    DashboardResponse.ActiveRateSummary summary = new DashboardResponse.ActiveRateSummary();
                    summary.setCurrencyCode(er.getCurrency().getCode());
                    summary.setBuyRate(er.getBuyRate());
                    summary.setSellRate(er.getSellRate());
                    return summary;
                })
                .collect(Collectors.toList());
        response.setActiveRates(activeRates);

        // Calculate trading chart data (last 7 days)
        response.setTradingChartData(calculateTradingChartData(7));

        return response;
    }

    /**
     * Calculate trading chart data for the last N days
     * @param days Number of days to include (default: 7)
     * @return List of TradingChartData with buy/sell amounts per day
     */
    private List<DashboardResponse.TradingChartData> calculateTradingChartData(int days) {
        LocalDate today = LocalDate.now();
        LocalDate startDate = today.minusDays(days - 1); // Include today
        
        // Get all transactions for the date range
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = today.atTime(LocalTime.MAX);
        List<FxTransaction> chartTransactions = fxTransactionRepository.findByDateRange(startDateTime, endDateTime);
        
        // Group transactions by date and calculate buy/sell totals
        Map<LocalDate, Map<TransactionSide, BigDecimal>> dailyTotals = chartTransactions.stream()
                .collect(Collectors.groupingBy(
                    t -> t.getCreatedAt().toLocalDate(),
                    Collectors.groupingBy(
                        FxTransaction::getSide,
                        Collectors.reducing(
                            BigDecimal.ZERO,
                            FxTransaction::getLocalAmount,
                            BigDecimal::add
                        )
                    )
                ));
        
        // Create chart data for each day (including days with no transactions)
        DateTimeFormatter dateFormatter = DateTimeFormatter.ISO_DATE;
        List<DashboardResponse.TradingChartData> chartData = new ArrayList<>();
        
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            Map<TransactionSide, BigDecimal> dayTotals = dailyTotals.getOrDefault(
                date, 
                Collections.emptyMap()
            );
            
            DashboardResponse.TradingChartData data = new DashboardResponse.TradingChartData();
            data.setDate(date.format(dateFormatter));
            data.setBuy(dayTotals.getOrDefault(TransactionSide.BUY, BigDecimal.ZERO));
            data.setSell(dayTotals.getOrDefault(TransactionSide.SELL, BigDecimal.ZERO));
            
            chartData.add(data);
        }
        
        return chartData;
    }
}

