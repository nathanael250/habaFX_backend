package org.haba.habafx.services;

import org.haba.habafx.dto.responses.report.*;
import org.haba.habafx.entities.*;
import org.haba.habafx.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final FxTransactionRepository fxTransactionRepository;
    private final CashDrawerRepository cashDrawerRepository;
    private final CashDrawerCurrencyRepository cashDrawerCurrencyRepository;
    private final CashMovementRepository cashMovementRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalLineRepository journalLineRepository;
    private final AccountRepository accountRepository;

    @Autowired
    public ReportService(FxTransactionRepository fxTransactionRepository,
                        CashDrawerRepository cashDrawerRepository,
                        CashDrawerCurrencyRepository cashDrawerCurrencyRepository,
                        CashMovementRepository cashMovementRepository,
                        JournalEntryRepository journalEntryRepository,
                        JournalLineRepository journalLineRepository,
                        AccountRepository accountRepository) {
        this.fxTransactionRepository = fxTransactionRepository;
        this.cashDrawerRepository = cashDrawerRepository;
        this.cashDrawerCurrencyRepository = cashDrawerCurrencyRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.journalLineRepository = journalLineRepository;
        this.accountRepository = accountRepository;
    }

    public DailyTransactionReport getDailyTransactionReport(LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);

        List<FxTransaction> transactions = fxTransactionRepository.findByDateRange(startOfDay, endOfDay);

        DailyTransactionReport report = new DailyTransactionReport();
        report.setDate(date);
        report.setTotalTransactions(transactions.size());
        report.setTotalBuyAmount(transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.BUY)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTotalSellAmount(transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.SELL)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
        report.setTransactions(transactions.stream()
                .map(this::mapTransactionToReport)
                .collect(Collectors.toList()));

        return report;
    }

    public CashDrawerReport getCashDrawerReport(Integer drawerId) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new org.haba.habafx.exceptions.ResourceNotFoundException("CashDrawer", drawerId));

        List<org.haba.habafx.entities.CashMovement> movements = cashMovementRepository.findByDrawer(drawer);
        List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);

        CashDrawerReport report = new CashDrawerReport();
        report.setDrawerId(drawer.getId());
        report.setUserId(drawer.getUser().getId());
        report.setUserName(drawer.getUser().getName());
        
        // For multi-currency drawers, use first currency or "MULTI
        if (!currencies.isEmpty()) {
            Currency firstCurrency = currencies.get(0).getCurrency();
            report.setCurrencyCode(firstCurrency.getCode());
        } else {
            report.setCurrencyCode("MULTI");
        }
        
        // Calculate total opening and closing balances from all currencies
        BigDecimal totalOpening = currencies.stream()
                .map(CashDrawerCurrency::getOpeningBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalClosing = currencies.stream()
                .map(cdc -> cdc.getClosingBalance() != null ? cdc.getClosingBalance() : cdc.getCurrentBalance())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        report.setOpeningBalance(totalOpening);
        report.setClosingBalance(totalClosing);
        report.setStatus(drawer.getStatus());
        report.setMovements(movements.stream()
                .map(m -> {
                    CashDrawerReport.MovementDetail detail = new CashDrawerReport.MovementDetail();
                    detail.setType(m.getMovementType());
                    detail.setAmount(m.getAmount());
                    detail.setNote(m.getNote());
                    detail.setCreatedAt(m.getCreatedAt());
                    return detail;
                })
                .collect(Collectors.toList()));

        return report;
    }

    public ProfitLossReport getProfitLossReport(String period) {
        List<JournalEntry> entries = journalEntryRepository.findByPeriod(period);

        ProfitLossReport report = new ProfitLossReport();
        report.setPeriod(period);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        // Calculate income and expense from journal entries (INCOME and EXPENSE accounts)
        for (JournalEntry entry : entries) {
            if (entry.getStatus() != org.haba.habafx.enums.TransactionStatus.POSTED) {
                continue;
            }
            List<JournalLine> lines = journalLineRepository.findByJournalEntry(entry);
            for (JournalLine line : lines) {
                BigDecimal lineDebit = line.getBaseDebit() != null ? line.getBaseDebit() : line.getDebit();
                BigDecimal lineCredit = line.getBaseCredit() != null ? line.getBaseCredit() : line.getCredit();
                if (line.getAccount().getCategory() == org.haba.habafx.enums.AccountCategory.INCOME) {
                    totalIncome = totalIncome.add(lineCredit).subtract(lineDebit);
                } else if (line.getAccount().getCategory() == org.haba.habafx.enums.AccountCategory.EXPENSE) {
                    totalExpense = totalExpense.add(lineDebit).subtract(lineCredit);
                }
            }
        }

        // Calculate forex profit from transactions
        // Get date range for the period (e.g., "2026-01" -> 2026-01-01 to 2026-01-31)
        LocalDate periodStart = org.haba.habafx.utils.PeriodUtils.getPeriodStartDate(period);
        LocalDate periodEnd = org.haba.habafx.utils.PeriodUtils.getPeriodEndDate(period);
        LocalDateTime startDateTime = periodStart.atStartOfDay();
        LocalDateTime endDateTime = periodEnd.atTime(LocalTime.MAX);

        List<FxTransaction> transactions = fxTransactionRepository.findByDateRange(startDateTime, endDateTime);

        // Forex Income: Money received from SELL transactions (clients selling foreign currency to us)
        BigDecimal forexIncome = transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.SELL)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Forex Cost: Money paid for BUY transactions (clients buying foreign currency from us)
        BigDecimal forexCost = transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.BUY)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Forex Profit = Income from selling - Cost of buying
        // Note: This is simplified. Actual profit depends on inventory valuation
        BigDecimal forexProfit = forexIncome.subtract(forexCost);

        // Add forex profit to income (if positive) or expense (if negative)
        if (forexProfit.compareTo(BigDecimal.ZERO) > 0) {
            totalIncome = totalIncome.add(forexProfit);
        } else {
            totalExpense = totalExpense.add(forexProfit.abs());
        }

        report.setTotalIncome(totalIncome);
        report.setTotalExpense(totalExpense);
        report.setNetProfit(totalIncome.subtract(totalExpense));

        return report;
    }

    public TrialBalanceReport getTrialBalanceReport(String period) {
        List<JournalEntry> entries = journalEntryRepository.findByPeriod(period);
        List<Account> accounts = accountRepository.findAll();

        TrialBalanceReport report = new TrialBalanceReport();
        report.setPeriod(period);

        List<TrialBalanceReport.AccountBalance> accountBalances = accounts.stream()
                .map(account -> {
                    BigDecimal debit = BigDecimal.ZERO;
                    BigDecimal credit = BigDecimal.ZERO;

                    List<JournalLine> lines = journalLineRepository.findByAccount(account);
                    for (JournalLine line : lines) {
                        if (line.getJournalEntry().getPeriod().equals(period)
                                && line.getJournalEntry().getStatus() == org.haba.habafx.enums.TransactionStatus.POSTED) {
                            debit = debit.add(line.getBaseDebit() != null ? line.getBaseDebit() : line.getDebit());
                            credit = credit.add(line.getBaseCredit() != null ? line.getBaseCredit() : line.getCredit());
                        }
                    }

                    TrialBalanceReport.AccountBalance balance = new TrialBalanceReport.AccountBalance();
                    balance.setAccountCode(account.getCode());
                    balance.setAccountName(account.getName());
                    balance.setDebit(debit);
                    balance.setCredit(credit);
                    return balance;
                })
                .filter(b -> b.getDebit().compareTo(BigDecimal.ZERO) > 0 || b.getCredit().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        report.setAccountBalances(accountBalances);

        BigDecimal totalDebit = accountBalances.stream()
                .map(TrialBalanceReport.AccountBalance::getDebit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCredit = accountBalances.stream()
                .map(TrialBalanceReport.AccountBalance::getCredit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.setTotalDebit(totalDebit);
        report.setTotalCredit(totalCredit);

        return report;
    }

    private DailyTransactionReport.TransactionDetail mapTransactionToReport(FxTransaction transaction) {
        DailyTransactionReport.TransactionDetail detail = new DailyTransactionReport.TransactionDetail();
        detail.setId(transaction.getId());
        detail.setClientName(transaction.getClient().getFullName());
        detail.setSide(transaction.getSide());
        detail.setTradedCurrency(transaction.getTradedCurrency().getCode());
        detail.setAmountTraded(transaction.getAmountTraded());
        detail.setLocalAmount(transaction.getLocalAmount());
        detail.setRate(transaction.getRateApplied());
        detail.setCreatedAt(transaction.getCreatedAt());
        return detail;
    }
}

