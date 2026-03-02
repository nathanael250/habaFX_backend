package org.haba.habafx.services;

import org.haba.habafx.dto.requests.ManualJournalEntryRequest;
import org.haba.habafx.dto.responses.JournalEntryResponse;
import org.haba.habafx.dto.responses.GeneralLedgerSummaryResponse;
import org.haba.habafx.dto.responses.JournalLineResponse;
import org.haba.habafx.entities.*;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.*;
import org.haba.habafx.utils.AccountingRules;
import org.haba.habafx.utils.CurrencyUtils;
import org.haba.habafx.utils.PeriodUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class JournalEntryService {

    private final JournalEntryRepository journalEntryRepository;
    private final JournalLineRepository journalLineRepository;
    private final AccountRepository accountRepository;
    private final CurrencyRepository currencyRepository;
    private final UserRepository userRepository;
    private final AccountingPeriodService accountingPeriodService;
    private final JournalService journalService;
    private final ModelMapper modelMapper;
    private final BankAccountRepository bankAccountRepository;
    private final CashDrawerRepository cashDrawerRepository;
    private final ExchangeRateRepository exchangeRateRepository;

    @Autowired
    public JournalEntryService(JournalEntryRepository journalEntryRepository,
                              JournalLineRepository journalLineRepository,
                              AccountRepository accountRepository,
                              CurrencyRepository currencyRepository,
                              UserRepository userRepository,
                              AccountingPeriodService accountingPeriodService,
                              JournalService journalService,
                              ModelMapper modelMapper,
                              BankAccountRepository bankAccountRepository,
                              CashDrawerRepository cashDrawerRepository,
                              ExchangeRateRepository exchangeRateRepository) {
        this.journalEntryRepository = journalEntryRepository;
        this.journalLineRepository = journalLineRepository;
        this.accountRepository = accountRepository;
        this.currencyRepository = currencyRepository;
        this.userRepository = userRepository;
        this.accountingPeriodService = accountingPeriodService;
        this.journalService = journalService;
        this.modelMapper = modelMapper;
        this.bankAccountRepository = bankAccountRepository;
        this.cashDrawerRepository = cashDrawerRepository;
        this.exchangeRateRepository = exchangeRateRepository;
    }

    public JournalEntry createJournalEntryForTransaction(FxTransaction transaction, User createdBy) {
        String period = PeriodUtils.getPeriod(transaction.getCreatedAt().toLocalDate());
        
        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get Forex Journal
        Journal journal = journalService.getJournalEntityByCode("FXJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("FX_TRANSACTION");
        entry.setSourceId(transaction.getId());
        entry.setEntryDate(transaction.getCreatedAt().toLocalDate());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);

        // Get accounting rules for this transaction
        AccountingRules.TransactionAccounts accounts;
        if (transaction.getSide() == org.haba.habafx.enums.TransactionSide.BUY) {
            accounts = AccountingRules.getBuyTransactionAccounts(transaction);
        } else {
            accounts = AccountingRules.getSellTransactionAccounts(transaction);
        }

        // Create journal lines
        // Debit line
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(getAccountByCategory(accounts.debitAccount, transaction.getTradedCurrency()));
        debitLine.setDescription("FX Transaction " + transaction.getSide() + " - " + transaction.getTradedCurrency().getCode());
        debitLine.setDebit(accounts.debitAmount);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(transaction.getTradedCurrency());
        applyBaseAmounts(debitLine,
                transaction.getTradedCurrency(),
                accounts.debitAmount,
                BigDecimal.ZERO,
                transaction.getCreatedAt().toLocalDate(),
                transaction.getRateApplied(),
                true);

        // Credit line
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(getAccountByCategory(accounts.creditAccount, transaction.getLocalCurrency()));
        creditLine.setDescription("FX Transaction " + transaction.getSide() + " - " + transaction.getLocalCurrency().getCode());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(accounts.creditAmount);
        creditLine.setCurrency(transaction.getLocalCurrency());
        applyBaseAmounts(creditLine,
                transaction.getLocalCurrency(),
                BigDecimal.ZERO,
                accounts.creditAmount,
                transaction.getCreatedAt().toLocalDate(),
                transaction.getRateApplied(),
                true);

        entry.getJournalLines().add(debitLine);
        entry.getJournalLines().add(creditLine);

        return journalEntryRepository.save(entry);
    }

    /**
     * Create one posted journal entry for vault -> drawer float assignment.
     * For each currency:
     *  - Debit drawer cash account
     *  - Credit vault account
     * Base amounts are saved in local/base currency, using MID rate for non-base currencies.
     */
    public JournalEntry createDrawerFloatAssignmentEntry(CashDrawer drawer,
                                                         List<CashDrawerCurrency> drawerCurrencies,
                                                         User createdBy) {
        if (drawerCurrencies == null || drawerCurrencies.isEmpty()) {
            throw new ValidationException("At least one currency is required for float assignment");
        }

        LocalDate entryDate = drawer.getBusinessDate() != null ? drawer.getBusinessDate() : LocalDate.now();
        String period = PeriodUtils.getPeriod(entryDate);
        accountingPeriodService.validatePeriodNotLocked(period);

        Journal journal = journalService.getJournalEntityByCode("GJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("DRAWER_FLOAT_ASSIGNMENT");
        entry.setSourceId(drawer.getId());
        entry.setEntryDate(entryDate);
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);
        entry = journalEntryRepository.save(entry);

        Currency baseCurrency = getBaseCurrency();
        int baseDecimals = getCurrencyDecimals(baseCurrency);
        BigDecimal totalBaseDebit = BigDecimal.ZERO;
        BigDecimal totalBaseCredit = BigDecimal.ZERO;

        for (CashDrawerCurrency drawerCurrency : drawerCurrencies) {
            Currency currency = drawerCurrency.getCurrency();
            BigDecimal amount = drawerCurrency.getOpeningBalance();

            if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Float amount must be greater than 0 for " + currency.getCode());
            }

            Account drawerAccount = findDrawerCashAccountForCurrency(currency);
            Account vaultAccount = findVaultAccountForCurrency(currency);

            if (drawerAccount.getId().equals(vaultAccount.getId())) {
                throw new ValidationException("Drawer and vault accounts cannot be the same for " + currency.getCode());
            }

            BigDecimal fxRateUsed = currency.getId().equals(baseCurrency.getId())
                    ? BigDecimal.ONE
                    : getMidRateForCurrencyOnDate(currency, entryDate);
            BigDecimal baseAmount = CurrencyUtils.round(amount.multiply(fxRateUsed), baseDecimals);

            JournalLine debitLine = new JournalLine();
            debitLine.setJournalEntry(entry);
            debitLine.setAccount(drawerAccount);
            debitLine.setDescription("Float assignment IN - " + currency.getCode());
            debitLine.setDebit(amount);
            debitLine.setCredit(BigDecimal.ZERO);
            debitLine.setCurrency(currency);
            debitLine.setBaseCurrency(baseCurrency);
            debitLine.setFxRateUsed(fxRateUsed);
            debitLine.setBaseDebit(baseAmount);
            debitLine.setBaseCredit(BigDecimal.ZERO);
            journalLineRepository.save(debitLine);

            JournalLine creditLine = new JournalLine();
            creditLine.setJournalEntry(entry);
            creditLine.setAccount(vaultAccount);
            creditLine.setDescription("Float assignment OUT - " + currency.getCode());
            creditLine.setDebit(BigDecimal.ZERO);
            creditLine.setCredit(amount);
            creditLine.setCurrency(currency);
            creditLine.setBaseCurrency(baseCurrency);
            creditLine.setFxRateUsed(fxRateUsed);
            creditLine.setBaseDebit(BigDecimal.ZERO);
            creditLine.setBaseCredit(baseAmount);
            journalLineRepository.save(creditLine);

            totalBaseDebit = totalBaseDebit.add(baseAmount);
            totalBaseCredit = totalBaseCredit.add(baseAmount);
        }

        validateBaseBalance(totalBaseDebit, totalBaseCredit, baseDecimals);
        return entry;
    }

    public JournalEntryResponse createManualJournalEntry(ManualJournalEntryRequest request, Integer createdById) {
        if (request.getJournalLines() == null || request.getJournalLines().size() < 2) {
            throw new ValidationException("Journal entry must contain at least 2 lines");
        }

        String expectedPeriod = PeriodUtils.getPeriod(request.getEntryDate());
        if (!expectedPeriod.equals(request.getPeriod())) {
            throw new ValidationException("Period does not match entry date. Expected: " + expectedPeriod);
        }

        accountingPeriodService.validatePeriodNotLocked(request.getPeriod());

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdById));

        List<ManualJournalEntryRequest.JournalLineRequest> lineRequests = request.getJournalLines();
        Currency baseCurrency = getBaseCurrency();
        int baseDecimals = getCurrencyDecimals(baseCurrency);
        BigDecimal totalBaseDebit = BigDecimal.ZERO;
        BigDecimal totalBaseCredit = BigDecimal.ZERO;

        Map<Integer, Account> accountById = loadAccountsForManualEntry(lineRequests);
        Map<Integer, Currency> payloadCurrencyById = loadPayloadCurrenciesForManualEntry(lineRequests);
        List<PreparedManualLine> preparedLines = new ArrayList<>(lineRequests.size());

        for (int i = 0; i < lineRequests.size(); i++) {
            ManualJournalEntryRequest.JournalLineRequest lineRequest = lineRequests.get(i);
            int lineNo = i + 1;
            Account account = accountById.get(lineRequest.getAccountId());
            validateManualLineAccount(account);

            BigDecimal debit = validateAndNormalizeLineAmount(lineRequest.getDebit(), lineNo, "debit");
            BigDecimal credit = validateAndNormalizeLineAmount(lineRequest.getCredit(), lineNo, "credit");
            validateExactlyOnePostingSide(lineNo, debit, credit);

            Currency payloadCurrency = lineRequest.getCurrencyId() != null
                    ? payloadCurrencyById.get(lineRequest.getCurrencyId())
                    : null;
            Currency postingCurrency = resolveManualPostingCurrency(account, payloadCurrency, baseCurrency, lineNo);

            int postingDecimals = getCurrencyDecimals(postingCurrency);
            BigDecimal roundedDebit = CurrencyUtils.round(debit, postingDecimals);
            BigDecimal roundedCredit = CurrencyUtils.round(credit, postingDecimals);

            BigDecimal fxRateUsed;
            BigDecimal baseDebit;
            BigDecimal baseCredit;
            if (postingCurrency.getId().equals(baseCurrency.getId())) {
                fxRateUsed = BigDecimal.ONE;
                baseDebit = CurrencyUtils.round(roundedDebit, baseDecimals);
                baseCredit = CurrencyUtils.round(roundedCredit, baseDecimals);
            } else {
                fxRateUsed = getMidRateForCurrencyOnDate(postingCurrency, request.getEntryDate());
                baseDebit = CurrencyUtils.round(roundedDebit.multiply(fxRateUsed), baseDecimals);
                baseCredit = CurrencyUtils.round(roundedCredit.multiply(fxRateUsed), baseDecimals);
            }

            totalBaseDebit = totalBaseDebit.add(baseDebit);
            totalBaseCredit = totalBaseCredit.add(baseCredit);

            preparedLines.add(new PreparedManualLine(
                    account,
                    lineRequest.getDescription(),
                    postingCurrency,
                    roundedDebit,
                    roundedCredit,
                    baseDebit,
                    baseCredit,
                    fxRateUsed
            ));
        }

        validateTwoLineAccountConflict(preparedLines);
        validateBaseBalance(totalBaseDebit, totalBaseCredit, baseDecimals);

        Journal journal = journalService.getJournalEntityByCode("GJ");
        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("MANUAL");
        entry.setEntryDate(request.getEntryDate());
        entry.setPeriod(request.getPeriod());
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);
        entry = journalEntryRepository.save(entry);

        for (PreparedManualLine preparedLine : preparedLines) {
            JournalLine line = new JournalLine();
            line.setJournalEntry(entry);
            line.setAccount(preparedLine.account());
            line.setDescription(preparedLine.description());
            line.setCurrency(preparedLine.currency());
            line.setDebit(preparedLine.debit());
            line.setCredit(preparedLine.credit());
            line.setBaseCurrency(baseCurrency);
            line.setBaseDebit(preparedLine.baseDebit());
            line.setBaseCredit(preparedLine.baseCredit());
            line.setFxRateUsed(preparedLine.fxRateUsed());
            journalLineRepository.save(line);
        }

        return getJournalEntryById(entry.getId());
    }

    private Map<Integer, Account> loadAccountsForManualEntry(List<ManualJournalEntryRequest.JournalLineRequest> lineRequests) {
        Set<Integer> accountIds = lineRequests.stream()
                .map(ManualJournalEntryRequest.JournalLineRequest::getAccountId)
                .collect(Collectors.toCollection(HashSet::new));

        Map<Integer, Account> accountById = accountRepository.findAllById(accountIds).stream()
                .collect(Collectors.toMap(Account::getId, account -> account));

        for (Integer accountId : accountIds) {
            if (!accountById.containsKey(accountId)) {
                throw new ResourceNotFoundException("Account", accountId);
            }
        }

        return accountById;
    }

    private Map<Integer, Currency> loadPayloadCurrenciesForManualEntry(List<ManualJournalEntryRequest.JournalLineRequest> lineRequests) {
        Set<Integer> currencyIds = lineRequests.stream()
                .map(ManualJournalEntryRequest.JournalLineRequest::getCurrencyId)
                .filter(id -> id != null)
                .collect(Collectors.toCollection(HashSet::new));

        if (currencyIds.isEmpty()) {
            return new HashMap<>();
        }

        Map<Integer, Currency> currencyById = currencyRepository.findAllById(currencyIds).stream()
                .collect(Collectors.toMap(Currency::getId, currency -> currency));

        for (Integer currencyId : currencyIds) {
            if (!currencyById.containsKey(currencyId)) {
                throw new ResourceNotFoundException("Currency", currencyId);
            }
        }

        return currencyById;
    }

    private void validateManualLineAccount(Account account) {
        if (!Boolean.TRUE.equals(account.getIsActive())) {
            throw new ValidationException("Account " + account.getCode() + " is inactive");
        }
        if (!Boolean.TRUE.equals(account.getIsPostable())) {
            throw new ValidationException("Account " + account.getCode() + " is not postable");
        }
    }

    private BigDecimal validateAndNormalizeLineAmount(BigDecimal amount, int lineNo, String side) {
        if (amount == null) {
            throw new ValidationException("Line " + lineNo + " " + side + " amount is required");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Line " + lineNo + " " + side + " amount cannot be negative");
        }
        return amount;
    }

    private void validateExactlyOnePostingSide(int lineNo, BigDecimal debit, BigDecimal credit) {
        boolean hasDebit = debit.compareTo(BigDecimal.ZERO) > 0;
        boolean hasCredit = credit.compareTo(BigDecimal.ZERO) > 0;
        if (hasDebit == hasCredit) {
            throw new ValidationException(
                    "Line " + lineNo + " must have exactly one side with a positive amount (debit XOR credit)");
        }
    }

    private Currency resolveManualPostingCurrency(Account account, Currency payloadCurrency, Currency baseCurrency, int lineNo) {
        Currency forcedCurrency = account.getCurrency() != null ? account.getCurrency() : baseCurrency;

        if (payloadCurrency != null && !payloadCurrency.getId().equals(forcedCurrency.getId())) {
            throw new ValidationException(
                    "ACCOUNT_CURRENCY_MISMATCH: line " + lineNo + " account " + account.getCode()
                            + " requires currency " + forcedCurrency.getCode()
                            + " but received " + payloadCurrency.getCode());
        }

        return forcedCurrency;
    }

    private void validateTwoLineAccountConflict(List<PreparedManualLine> preparedLines) {
        if (preparedLines.size() != 2) {
            return;
        }

        PreparedManualLine debitLine = preparedLines.stream()
                .filter(line -> line.debit().compareTo(BigDecimal.ZERO) > 0)
                .findFirst()
                .orElse(null);
        PreparedManualLine creditLine = preparedLines.stream()
                .filter(line -> line.credit().compareTo(BigDecimal.ZERO) > 0)
                .findFirst()
                .orElse(null);

        if (debitLine != null
                && creditLine != null
                && debitLine.account().getId().equals(creditLine.account().getId())) {
            throw new ValidationException("Debit and credit account cannot be the same for a 2-line journal entry");
        }
    }

    private void validateBaseBalance(BigDecimal totalBaseDebit, BigDecimal totalBaseCredit, int baseDecimals) {
        BigDecimal roundedBaseDebit = CurrencyUtils.round(totalBaseDebit, baseDecimals);
        BigDecimal roundedBaseCredit = CurrencyUtils.round(totalBaseCredit, baseDecimals);
        BigDecimal tolerance = baseDecimals == 0 ? BigDecimal.ONE : new BigDecimal("0.01");
        BigDecimal difference = roundedBaseDebit.subtract(roundedBaseCredit).abs();

        if (difference.compareTo(tolerance) > 0) {
            throw new ValidationException(
                    "Base totals are not balanced: baseDebit=" + roundedBaseDebit
                            + ", baseCredit=" + roundedBaseCredit
                            + ", difference=" + difference);
        }
    }

    /**
     * Create a journal entry for bank account opening balance.
     * Debits the bank account (Asset) and credits Opening Balance Equity (Equity).
     * 
     * @param bankAccount The bank account entity
     * @param openingBalance The opening balance amount
     * @param createdBy The user creating the entry
     */
    public void createBankAccountOpeningBalanceEntry(BankAccount bankAccount, BigDecimal openingBalance, User createdBy) {
        if (openingBalance.compareTo(BigDecimal.ZERO) <= 0) {
            // No journal entry needed for zero or negative opening balance
            return;
        }

        String period = PeriodUtils.getPeriod(java.time.LocalDate.now());
        
        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get General Journal
        Journal journal = journalService.getJournalEntityByCode("GJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("BANK_ACCOUNT_OPENING");
        entry.setSourceId(bankAccount.getId());
        entry.setEntryDate(java.time.LocalDate.now());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);

        entry = journalEntryRepository.save(entry);

        // Debit: Bank Account (Asset)
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(bankAccount.getAccount()); // The account from chart of accounts
        debitLine.setDescription("Bank Account Opening Balance - " + bankAccount.getBankName() + " " + bankAccount.getAccountNumber());
        debitLine.setDebit(openingBalance);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(bankAccount.getCurrency());
        applyBaseAmounts(debitLine, bankAccount.getCurrency(), openingBalance, BigDecimal.ZERO, entry.getEntryDate());
        journalLineRepository.save(debitLine);

        // Credit: Opening Balance Equity (Equity)
        Account equityAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.EQUITY, bankAccount.getCurrency());
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(equityAccount);
        creditLine.setDescription("Bank Account Opening Balance - " + bankAccount.getBankName() + " " + bankAccount.getAccountNumber());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(openingBalance);
        creditLine.setCurrency(bankAccount.getCurrency());
        applyBaseAmounts(creditLine, bankAccount.getCurrency(), BigDecimal.ZERO, openingBalance, entry.getEntryDate());
        journalLineRepository.save(creditLine);
    }

    /**
     * Create a journal entry for debtor creation.
     * Debits Accounts Receivable (Asset) and credits Revenue/Income account (specified by user).
     * 
     * @param debtor The debtor entity
     * @param revenueAccount The revenue/income account to credit
     * @param createdBy The user creating the entry
     */
    public JournalEntry createDebtorEntry(Debtor debtor, Account revenueAccount, User createdBy) {
        String period = PeriodUtils.getPeriod(java.time.LocalDate.now());
        
        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get General Journal
        Journal journal = journalService.getJournalEntityByCode("GJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("DEBTOR_CREATION");
        entry.setSourceId(debtor.getId());
        entry.setEntryDate(java.time.LocalDate.now());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);
        
        // Save entry first to get ID
        entry = journalEntryRepository.save(entry);

        // Round amount based on currency decimals
        BigDecimal roundedAmount = org.haba.habafx.utils.CurrencyUtils.round(
            debtor.getAmount(), debtor.getCurrency().getDecimals());

        // Debit: Accounts Receivable (Asset)
        Account arAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, debtor.getCurrency());
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(arAccount);
        debitLine.setDescription("Debtor - " + debtor.getClientName() + (debtor.getReason() != null ? " (" + debtor.getReason() + ")" : ""));
        debitLine.setDebit(roundedAmount);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(debtor.getCurrency());
        applyBaseAmounts(debitLine, debtor.getCurrency(), roundedAmount, BigDecimal.ZERO, entry.getEntryDate());
        journalLineRepository.save(debitLine);

        // Credit: Revenue/Income account (user-specified)
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(revenueAccount);
        creditLine.setDescription("Debtor - " + debtor.getClientName() + (debtor.getReason() != null ? " (" + debtor.getReason() + ")" : ""));
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(roundedAmount);
        creditLine.setCurrency(debtor.getCurrency());
        applyBaseAmounts(creditLine, debtor.getCurrency(), BigDecimal.ZERO, roundedAmount, entry.getEntryDate());
        journalLineRepository.save(creditLine);

        return entry;
    }

    /**
     * Create a journal entry for creditor creation.
     * Debits Expense account (specified by user) and credits Accounts Payable (Liability).
     * 
     * @param creditor The creditor entity
     * @param expenseAccount The expense account to debit
     * @param createdBy The user creating the entry
     */
    public JournalEntry createCreditorEntry(Creditor creditor, Account expenseAccount, User createdBy) {
        String period = PeriodUtils.getPeriod(java.time.LocalDate.now());
        
        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get General Journal
        Journal journal = journalService.getJournalEntityByCode("GJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("CREDITOR_CREATION");
        entry.setSourceId(creditor.getId());
        entry.setEntryDate(java.time.LocalDate.now());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);
        
        // Save entry first to get ID
        entry = journalEntryRepository.save(entry);

        // Round amount based on currency decimals
        BigDecimal roundedAmount = org.haba.habafx.utils.CurrencyUtils.round(
            creditor.getAmount(), creditor.getCurrency().getDecimals());

        // Debit: Expense account (user-specified)
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(expenseAccount);
        debitLine.setDescription("Creditor - " + creditor.getName() + (creditor.getReason() != null ? " (" + creditor.getReason() + ")" : ""));
        debitLine.setDebit(roundedAmount);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(creditor.getCurrency());
        applyBaseAmounts(debitLine, creditor.getCurrency(), roundedAmount, BigDecimal.ZERO, entry.getEntryDate());
        journalLineRepository.save(debitLine);

        // Credit: Accounts Payable (Liability)
        Account apAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.LIABILITY, creditor.getCurrency());
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(apAccount);
        creditLine.setDescription("Creditor - " + creditor.getName() + (creditor.getReason() != null ? " (" + creditor.getReason() + ")" : ""));
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(roundedAmount);
        creditLine.setCurrency(creditor.getCurrency());
        applyBaseAmounts(creditLine, creditor.getCurrency(), BigDecimal.ZERO, roundedAmount, entry.getEntryDate());
        journalLineRepository.save(creditLine);

        return entry;
    }

    /**
     * Create a journal entry for debtor payment.
     * Debits Cash Drawer or Bank Account (Asset) and credits Accounts Receivable (Asset).
     * 
     * @param debtor The debtor entity
     * @param paymentAmount The payment amount
     * @param drawerId Optional drawer ID if paying from cash drawer
     * @param bankAccountId Optional bank account ID if paying from bank
     * @param createdBy The user creating the entry
     */
    public JournalEntry createDebtorPaymentEntry(Debtor debtor, BigDecimal paymentAmount, 
                                                  Integer drawerId, Integer bankAccountId, User createdBy) {
        String period = PeriodUtils.getPeriod(java.time.LocalDate.now());
        
        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get General Journal
        Journal journal = journalService.getJournalEntityByCode("GJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("DEBTOR_PAYMENT");
        entry.setSourceId(debtor.getId());
        entry.setEntryDate(java.time.LocalDate.now());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);
        
        // Save entry first to get ID
        entry = journalEntryRepository.save(entry);

        // Round payment amount based on currency decimals
        BigDecimal roundedAmount = org.haba.habafx.utils.CurrencyUtils.round(
            paymentAmount, debtor.getCurrency().getDecimals());

        // Determine the account to debit (Cash Drawer or Bank Account)
        Account debitAccount;
        String description;
        if (drawerId != null) {
            // Get cash account for the currency
            debitAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, debtor.getCurrency());
            description = "Payment received from " + debtor.getClientName() + " (Cash Drawer)";
        } else if (bankAccountId != null) {
            BankAccount bankAccount = bankAccountRepository.findById(bankAccountId)
                    .orElseThrow(() -> new ResourceNotFoundException("BankAccount", bankAccountId));
            debitAccount = bankAccount.getAccount();
            description = "Payment received from " + debtor.getClientName() + " (Bank: " + bankAccount.getBankName() + ")";
        } else {
            // Default to cash account if neither specified
            debitAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, debtor.getCurrency());
            description = "Payment received from " + debtor.getClientName();
        }

        // Debit: Cash Drawer or Bank Account
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(debitAccount);
        debitLine.setDescription(description);
        debitLine.setDebit(roundedAmount);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(debtor.getCurrency());
        applyBaseAmounts(debitLine, debtor.getCurrency(), roundedAmount, BigDecimal.ZERO, entry.getEntryDate());
        journalLineRepository.save(debitLine);

        // Credit: Accounts Receivable (Asset)
        Account arAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, debtor.getCurrency());
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(arAccount);
        creditLine.setDescription("Payment received from " + debtor.getClientName());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(roundedAmount);
        creditLine.setCurrency(debtor.getCurrency());
        applyBaseAmounts(creditLine, debtor.getCurrency(), BigDecimal.ZERO, roundedAmount, entry.getEntryDate());
        journalLineRepository.save(creditLine);

        return entry;
    }

    /**
     * Create a journal entry for an expense.
     * Debits Expense account (category) and credits Cash/Bank (Asset).
     *
     * @param expense The expense entity
     * @param createdBy The user creating the entry
     */
    public JournalEntry createExpenseEntry(Expense expense, User createdBy) {
        String period = PeriodUtils.getPeriod(expense.getExpenseDate());

        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get Expense Journal
        Journal journal = journalService.getJournalEntityByCode("EJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("EXPENSE");
        entry.setSourceId(expense.getId());
        entry.setEntryDate(expense.getExpenseDate());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);

        // Save entry first to get ID
        entry = journalEntryRepository.save(entry);

        // Round amount based on currency decimals
        BigDecimal roundedAmount = CurrencyUtils.round(
                expense.getAmount(), getCurrencyDecimals(expense.getCurrency()));

        // Debit: Expense account (category account)
        Account expenseAccount = expense.getCategory().getAccount();
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(expenseAccount);
        debitLine.setDescription("Expense - " + expense.getCategory().getName());
        debitLine.setDebit(roundedAmount);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(expense.getCurrency());
        applyBaseAmounts(debitLine, expense.getCurrency(), roundedAmount, BigDecimal.ZERO, entry.getEntryDate());
        journalLineRepository.save(debitLine);

        // Credit: Cash or Bank account (Asset)
        Account creditAccount;
        if (expense.getBankAccount() != null) {
            creditAccount = expense.getBankAccount().getAccount();
        } else {
            creditAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, expense.getCurrency());
        }

        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(creditAccount);
        creditLine.setDescription("Expense payment - " + expense.getCategory().getName());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(roundedAmount);
        creditLine.setCurrency(expense.getCurrency());
        applyBaseAmounts(creditLine, expense.getCurrency(), BigDecimal.ZERO, roundedAmount, entry.getEntryDate());
        journalLineRepository.save(creditLine);

        return entry;
    }

    /**
     * Create a journal entry for creditor payment.
     * Debits Accounts Payable (Liability) and credits Cash Drawer or Bank Account (Asset).
     * 
     * @param creditor The creditor entity
     * @param paymentAmount The payment amount
     * @param drawerId Optional drawer ID if paying from cash drawer
     * @param bankAccountId Optional bank account ID if paying from bank
     * @param createdBy The user creating the entry
     */
    public JournalEntry createCreditorPaymentEntry(Creditor creditor, BigDecimal paymentAmount,
                                                    Integer drawerId, Integer bankAccountId, User createdBy) {
        String period = PeriodUtils.getPeriod(java.time.LocalDate.now());
        
        // Validate period is not locked
        accountingPeriodService.validatePeriodNotLocked(period);

        // Get General Journal
        Journal journal = journalService.getJournalEntityByCode("GJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("CREDITOR_PAYMENT");
        entry.setSourceId(creditor.getId());
        entry.setEntryDate(java.time.LocalDate.now());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);
        
        // Save entry first to get ID
        entry = journalEntryRepository.save(entry);

        // Round payment amount based on currency decimals
        BigDecimal roundedAmount = org.haba.habafx.utils.CurrencyUtils.round(
            paymentAmount, creditor.getCurrency().getDecimals());

        // Debit: Accounts Payable (Liability)
        Account apAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.LIABILITY, creditor.getCurrency());
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(apAccount);
        debitLine.setDescription("Payment to " + creditor.getName());
        debitLine.setDebit(roundedAmount);
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(creditor.getCurrency());
        applyBaseAmounts(debitLine, creditor.getCurrency(), roundedAmount, BigDecimal.ZERO, entry.getEntryDate());
        journalLineRepository.save(debitLine);

        // Determine the account to credit (Cash Drawer or Bank Account)
        Account creditAccount;
        String description;
        if (drawerId != null) {
            // Get cash account for the currency
            creditAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, creditor.getCurrency());
            description = "Payment to " + creditor.getName() + " (Cash Drawer)";
        } else if (bankAccountId != null) {
            BankAccount bankAccount = bankAccountRepository.findById(bankAccountId)
                    .orElseThrow(() -> new ResourceNotFoundException("BankAccount", bankAccountId));
            creditAccount = bankAccount.getAccount();
            description = "Payment to " + creditor.getName() + " (Bank: " + bankAccount.getBankName() + ")";
        } else {
            // Default to cash account if neither specified
            creditAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, creditor.getCurrency());
            description = "Payment to " + creditor.getName();
        }

        // Credit: Cash Drawer or Bank Account
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(creditAccount);
        creditLine.setDescription(description);
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(roundedAmount);
        creditLine.setCurrency(creditor.getCurrency());
        applyBaseAmounts(creditLine, creditor.getCurrency(), BigDecimal.ZERO, roundedAmount, entry.getEntryDate());
        journalLineRepository.save(creditLine);

        return entry;
    }

    public JournalEntryResponse getJournalEntryById(Integer id) {
        JournalEntry entry = journalEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("JournalEntry", id));
        return mapToResponse(entry);
    }

    public List<JournalEntryResponse> getJournalEntriesByPeriod(String period) {
        return journalEntryRepository.findByPeriod(period).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<JournalEntryResponse> getAllJournalEntries() {
        return journalEntryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public GeneralLedgerSummaryResponse getGeneralLedgerSummary(LocalDate startDate, LocalDate endDate) {
        Currency baseCurrency = getBaseCurrency();
        int baseDecimals = getCurrencyDecimals(baseCurrency);

        Object[] totals = journalLineRepository.sumBaseByDateRange(
                startDate, endDate, org.haba.habafx.enums.TransactionStatus.POSTED);
        BigDecimal totalDebit = totals[0] != null ? (BigDecimal) totals[0] : BigDecimal.ZERO;
        BigDecimal totalCredit = totals[1] != null ? (BigDecimal) totals[1] : BigDecimal.ZERO;

        totalDebit = CurrencyUtils.round(totalDebit, baseDecimals);
        totalCredit = CurrencyUtils.round(totalCredit, baseDecimals);

        GeneralLedgerSummaryResponse response = new GeneralLedgerSummaryResponse();
        response.setTotalDebits(totalDebit);
        response.setTotalCredits(totalCredit);
        response.setNetBalance(totalDebit.subtract(totalCredit));
        response.setBaseCurrencyId(baseCurrency.getId());
        response.setBaseCurrencyCode(baseCurrency.getCode());
        return response;
    }

    private Account getAccountByCategory(org.haba.habafx.enums.AccountCategory category, Currency currency) {
        // This is a simplified version - in production, you'd have a mapping table
        // or configuration for which account to use for each category and currency
        List<Account> accounts = accountRepository.findByCategory(category);
        
        // Try to find account with matching currency
        Account account = accounts.stream()
                .filter(a -> a.getCurrency() != null && a.getCurrency().equals(currency))
                .findFirst()
                .orElse(null);

        if (account == null) {
            // Fallback to any account with this category
            account = accounts.stream()
                    .filter(Account::getIsActive)
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            "No active account found for category: " + category));
        }

        return account;
    }

    private Account findVaultAccountForCurrency(Currency currency) {
        return accountRepository.findByCategory(org.haba.habafx.enums.AccountCategory.ASSET).stream()
                .filter(Account::getIsActive)
                .filter(account -> account.getCurrency() != null && account.getCurrency().getId().equals(currency.getId()))
                .filter(account -> {
                    String name = account.getName() != null ? account.getName().toUpperCase() : "";
                    String code = account.getCode() != null ? account.getCode().toUpperCase() : "";
                    return name.contains("VAULT") || code.contains("VAULT");
                })
                .findFirst()
                .orElseThrow(() -> new ValidationException("Vault account not found for " + currency.getCode()));
    }

    private Account findDrawerCashAccountForCurrency(Currency currency) {
        List<Account> candidates = accountRepository.findByCategory(org.haba.habafx.enums.AccountCategory.ASSET).stream()
                .filter(Account::getIsActive)
                .filter(account -> account.getCurrency() != null && account.getCurrency().getId().equals(currency.getId()))
                .filter(account -> {
                    String name = account.getName() != null ? account.getName().toUpperCase() : "";
                    String code = account.getCode() != null ? account.getCode().toUpperCase() : "";
                    return !name.contains("VAULT") && !code.contains("VAULT");
                })
                .collect(Collectors.toList());

        if (candidates.isEmpty()) {
            throw new ValidationException("Drawer cash account not found for " + currency.getCode());
        }

        return candidates.stream()
                .filter(account -> {
                    String name = account.getName() != null ? account.getName().toUpperCase() : "";
                    return name.contains("CASH") || name.contains("DRAWER");
                })
                .findFirst()
                .orElse(candidates.get(0));
    }

    private JournalEntryResponse mapToResponse(JournalEntry entry) {
        JournalEntryResponse response = modelMapper.map(entry, JournalEntryResponse.class);
        response.setCreatedById(entry.getCreatedBy().getId());
        response.setCreatedByName(entry.getCreatedBy().getName());
        
        if (entry.getJournal() != null) {
            response.setJournalId(entry.getJournal().getId());
            response.setJournalCode(entry.getJournal().getCode());
            response.setJournalName(entry.getJournal().getName());
        }
        
        List<JournalLineResponse> lines = journalLineRepository.findByJournalEntry(entry).stream()
                .map(this::mapLineToResponse)
                .collect(Collectors.toList());
        response.setJournalLines(lines);
        
        return response;
    }

    private JournalLineResponse mapLineToResponse(JournalLine line) {
        JournalLineResponse response = modelMapper.map(line, JournalLineResponse.class);
        response.setJournalEntryId(line.getJournalEntry().getId());
        response.setAccountId(line.getAccount().getId());
        response.setAccountCode(line.getAccount().getCode());
        response.setAccountName(line.getAccount().getName());
        if (line.getCurrency() != null) {
            response.setCurrencyId(line.getCurrency().getId());
            response.setCurrencyCode(line.getCurrency().getCode());
        }
        response.setBaseDebit(line.getBaseDebit());
        response.setBaseCredit(line.getBaseCredit());
        response.setFxRateUsed(line.getFxRateUsed());
        if (line.getBaseCurrency() != null) {
            response.setBaseCurrencyId(line.getBaseCurrency().getId());
            response.setBaseCurrencyCode(line.getBaseCurrency().getCode());
        }
        return response;
    }

    private void applyBaseAmounts(JournalLine line, Currency lineCurrency, BigDecimal debit, BigDecimal credit, LocalDate entryDate) {
        applyBaseAmounts(line, lineCurrency, debit, credit, entryDate, null, false);
    }

    private void applyBaseAmounts(JournalLine line, Currency lineCurrency, BigDecimal debit, BigDecimal credit,
                                  LocalDate entryDate, BigDecimal rateOverride, boolean amountsAlreadyBase) {
        Currency baseCurrency = getBaseCurrency();
        int baseDecimals = getCurrencyDecimals(baseCurrency);

        line.setBaseCurrency(baseCurrency);

        if (amountsAlreadyBase) {
            BigDecimal rateUsed = rateOverride != null ? rateOverride : BigDecimal.ONE;
            line.setFxRateUsed(rateUsed);
            line.setBaseDebit(CurrencyUtils.round(debit, baseDecimals));
            line.setBaseCredit(CurrencyUtils.round(credit, baseDecimals));
            return;
        }

        if (lineCurrency == null || lineCurrency.getId().equals(baseCurrency.getId())) {
            line.setFxRateUsed(BigDecimal.ONE);
            line.setBaseDebit(CurrencyUtils.round(debit, baseDecimals));
            line.setBaseCredit(CurrencyUtils.round(credit, baseDecimals));
            return;
        }

        BigDecimal rateUsed = rateOverride != null ? rateOverride : getMidRateForCurrencyOnDate(lineCurrency, entryDate);
        line.setFxRateUsed(rateUsed);
        line.setBaseDebit(CurrencyUtils.round(debit.multiply(rateUsed), baseDecimals));
        line.setBaseCredit(CurrencyUtils.round(credit.multiply(rateUsed), baseDecimals));
    }

    private BigDecimal getMidRateForCurrencyOnDate(Currency currency, LocalDate date) {
        LocalDateTime atTime = date.atTime(LocalTime.MAX);
        ExchangeRate rate = exchangeRateRepository.findActiveRateForCurrency(currency, atTime)
                .orElseThrow(() -> new ValidationException(
                        "No active rate for " + currency.getCode() + " on " + date + ". Contact supervisor."));

        if (rate.getBuyRate() == null || rate.getSellRate() == null) {
            throw new ValidationException("Invalid rate setup for " + currency.getCode() + " on " + date);
        }

        BigDecimal midRate = rate.getBuyRate()
                .add(rate.getSellRate())
                .divide(new BigDecimal("2"), 10, RoundingMode.HALF_UP);

        if (midRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Invalid MID rate for " + currency.getCode() + " on " + date);
        }

        return midRate;
    }

    private Currency getBaseCurrency() {
        return currencyRepository.findByIsLocal(true).stream()
                .findFirst()
                .orElseThrow(() -> new BusinessException("Base currency not configured (is_local = true)"));
    }

    private int getCurrencyDecimals(Currency currency) {
        return currency.getDecimals() != null ? currency.getDecimals() : 2;
    }

    private record PreparedManualLine(
            Account account,
            String description,
            Currency currency,
            BigDecimal debit,
            BigDecimal credit,
            BigDecimal baseDebit,
            BigDecimal baseCredit,
            BigDecimal fxRateUsed
    ) {
    }
}
