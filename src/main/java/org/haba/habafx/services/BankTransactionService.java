package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateBankTransactionRequest;
import org.haba.habafx.dto.responses.BankTransactionResponse;
import org.haba.habafx.entities.*;
import org.haba.habafx.enums.BankTransactionType;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.*;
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
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BankTransactionService {
    private final BankTransactionRepository bankTransactionRepository;
    private final BankAccountRepository bankAccountRepository;
    private final CurrencyRepository currencyRepository;
    private final JournalEntryRepository journalEntryRepository;
    private final JournalLineRepository journalLineRepository;
    private final AccountRepository accountRepository;
    private final JournalService journalService;
    private final AccountingPeriodService accountingPeriodService;
    private final BankAccountService bankAccountService;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final ExchangeRateRepository exchangeRateRepository;

    @Autowired
    public BankTransactionService(BankTransactionRepository bankTransactionRepository,
                                 BankAccountRepository bankAccountRepository,
                                 CurrencyRepository currencyRepository,
                                 JournalEntryRepository journalEntryRepository,
                                 JournalLineRepository journalLineRepository,
                                 AccountRepository accountRepository,
                                 JournalService journalService,
                                 AccountingPeriodService accountingPeriodService,
                                 BankAccountService bankAccountService,
                                 UserRepository userRepository,
                                 ModelMapper modelMapper,
                                 ExchangeRateRepository exchangeRateRepository) {
        this.bankTransactionRepository = bankTransactionRepository;
        this.bankAccountRepository = bankAccountRepository;
        this.currencyRepository = currencyRepository;
        this.journalEntryRepository = journalEntryRepository;
        this.journalLineRepository = journalLineRepository;
        this.accountRepository = accountRepository;
        this.journalService = journalService;
        this.accountingPeriodService = accountingPeriodService;
        this.bankAccountService = bankAccountService;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
        this.exchangeRateRepository = exchangeRateRepository;
    }

    public BankTransactionResponse createBankTransaction(CreateBankTransactionRequest request, Integer createdById) {
        BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", request.getBankAccountId()));

        if (bankAccount.getStatus() != org.haba.habafx.enums.BankAccountStatus.ACTIVE) {
            throw new ValidationException("Bank account is not active");
        }

        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        if (!bankAccount.getCurrency().equals(currency)) {
            throw new ValidationException("Transaction currency must match bank account currency");
        }

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdById));

        // Validate withdrawal doesn't exceed balance
        if (request.getTransactionType() == BankTransactionType.WITHDRAWAL || 
            request.getTransactionType() == BankTransactionType.TRANSFER) {
            if (bankAccount.getCurrentBalance().compareTo(request.getAmount()) < 0) {
                throw new ValidationException("Insufficient balance in bank account");
            }
        }

        BankAccount relatedBankAccount = null;
        if (request.getRelatedBankAccountId() != null) {
            relatedBankAccount = bankAccountRepository.findById(request.getRelatedBankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Related BankAccount", request.getRelatedBankAccountId()));
        }

        BankTransaction transaction = new BankTransaction();
        transaction.setBankAccount(bankAccount);
        transaction.setTransactionType(request.getTransactionType());
        transaction.setAmount(request.getAmount());
        transaction.setCurrency(currency);
        transaction.setDescription(request.getDescription());
        transaction.setReferenceNumber(request.getReferenceNumber());
        transaction.setTransactionDate(request.getTransactionDate() != null ? request.getTransactionDate() : LocalDate.now());
        transaction.setRelatedBankAccount(relatedBankAccount);
        transaction.setCreatedBy(createdBy);

        transaction = bankTransactionRepository.save(transaction);

        // Update bank account balance
        updateBankAccountBalance(bankAccount, request.getAmount(), request.getTransactionType(), relatedBankAccount);

        // Create journal entry
        JournalEntry journalEntry = createJournalEntryForBankTransaction(transaction, createdBy);
        transaction.setEntry(journalEntry);
        transaction = bankTransactionRepository.save(transaction);

        return mapToResponse(transaction);
    }

    private void updateBankAccountBalance(BankAccount bankAccount, BigDecimal amount, 
                                         BankTransactionType transactionType, BankAccount relatedBankAccount) {
        switch (transactionType) {
            case DEPOSIT, INTEREST:
                bankAccount.setCurrentBalance(bankAccount.getCurrentBalance().add(amount));
                break;
            case WITHDRAWAL, FEE:
                bankAccount.setCurrentBalance(bankAccount.getCurrentBalance().subtract(amount));
                break;
            case TRANSFER:
                // Debit from source account
                bankAccount.setCurrentBalance(bankAccount.getCurrentBalance().subtract(amount));
                // Credit to destination account
                if (relatedBankAccount != null) {
                    relatedBankAccount.setCurrentBalance(relatedBankAccount.getCurrentBalance().add(amount));
                    bankAccountRepository.save(relatedBankAccount);
                }
                break;
        }
        bankAccountRepository.save(bankAccount);
    }

    private JournalEntry createJournalEntryForBankTransaction(BankTransaction transaction, User createdBy) {
        String period = PeriodUtils.getPeriod(transaction.getTransactionDate());
        accountingPeriodService.validatePeriodNotLocked(period);
        Journal journal = journalService.getJournalEntityByCode("BJ");

        JournalEntry entry = new JournalEntry();
        entry.setJournal(journal);
        entry.setSourceType("BANK_TRANSACTION");
        entry.setSourceId(transaction.getId());
        entry.setEntryDate(transaction.getTransactionDate());
        entry.setPeriod(period);
        entry.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        entry.setCreatedBy(createdBy);

        switch (transaction.getTransactionType()) {
            case DEPOSIT:
                // Debit: Bank Account, Credit: Cash or other account
                createDepositJournalLines(entry, transaction);
                break;
            case WITHDRAWAL:
                // Debit: Cash or other account, Credit: Bank Account
                createWithdrawalJournalLines(entry, transaction);
                break;
            case TRANSFER:
                // Debit: Destination Bank Account, Credit: Source Bank Account
                createTransferJournalLines(entry, transaction);
                break;
            case FEE:
                // Debit: Expense Account, Credit: Bank Account
                createFeeJournalLines(entry, transaction);
                break;
            case INTEREST:
                // Debit: Bank Account, Credit: Income Account
                createInterestJournalLines(entry, transaction);
                break;
        }

        return journalEntryRepository.save(entry);
    }

    private void createDepositJournalLines(JournalEntry entry, BankTransaction transaction) {
        // Debit: Bank Account
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(transaction.getBankAccount().getAccount());
        debitLine.setDescription("Bank Deposit: " + transaction.getDescription());
        debitLine.setDebit(transaction.getAmount());
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(debitLine, transaction.getCurrency(), transaction.getAmount(), BigDecimal.ZERO, entry.getEntryDate());

        // Credit: Cash Account (simplified)
        Account cashAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, transaction.getCurrency());
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(cashAccount);
        creditLine.setDescription("Bank Deposit: " + transaction.getDescription());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(transaction.getAmount());
        creditLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(creditLine, transaction.getCurrency(), BigDecimal.ZERO, transaction.getAmount(), entry.getEntryDate());

        entry.getJournalLines().add(debitLine);
        entry.getJournalLines().add(creditLine);
    }

    private void createWithdrawalJournalLines(JournalEntry entry, BankTransaction transaction) {
        // Debit: Cash Account (simplified)
        Account cashAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.ASSET, transaction.getCurrency());
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(cashAccount);
        debitLine.setDescription("Bank Withdrawal: " + transaction.getDescription());
        debitLine.setDebit(transaction.getAmount());
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(debitLine, transaction.getCurrency(), transaction.getAmount(), BigDecimal.ZERO, entry.getEntryDate());

        // Credit: Bank Account
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(transaction.getBankAccount().getAccount());
        creditLine.setDescription("Bank Withdrawal: " + transaction.getDescription());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(transaction.getAmount());
        creditLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(creditLine, transaction.getCurrency(), BigDecimal.ZERO, transaction.getAmount(), entry.getEntryDate());

        entry.getJournalLines().add(debitLine);
        entry.getJournalLines().add(creditLine);
    }

    private void createTransferJournalLines(JournalEntry entry, BankTransaction transaction) {
        if (transaction.getRelatedBankAccount() == null) {
            throw new BusinessException("Related bank account is required for transfer");
        }

        // Debit: Destination Bank Account
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(transaction.getRelatedBankAccount().getAccount());
        debitLine.setDescription("Transfer to: " + transaction.getRelatedBankAccount().getAccountNumber());
        debitLine.setDebit(transaction.getAmount());
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(debitLine, transaction.getCurrency(), transaction.getAmount(), BigDecimal.ZERO, entry.getEntryDate());

        // Credit: Source Bank Account
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(transaction.getBankAccount().getAccount());
        creditLine.setDescription("Transfer from: " + transaction.getBankAccount().getAccountNumber());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(transaction.getAmount());
        creditLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(creditLine, transaction.getCurrency(), BigDecimal.ZERO, transaction.getAmount(), entry.getEntryDate());

        entry.getJournalLines().add(debitLine);
        entry.getJournalLines().add(creditLine);
    }

    private void createFeeJournalLines(JournalEntry entry, BankTransaction transaction) {
        // Debit: Expense Account
        Account expenseAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.EXPENSE, transaction.getCurrency());
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(expenseAccount);
        debitLine.setDescription("Bank Fee: " + transaction.getDescription());
        debitLine.setDebit(transaction.getAmount());
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(debitLine, transaction.getCurrency(), transaction.getAmount(), BigDecimal.ZERO, entry.getEntryDate());

        // Credit: Bank Account
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(transaction.getBankAccount().getAccount());
        creditLine.setDescription("Bank Fee: " + transaction.getDescription());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(transaction.getAmount());
        creditLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(creditLine, transaction.getCurrency(), BigDecimal.ZERO, transaction.getAmount(), entry.getEntryDate());

        entry.getJournalLines().add(debitLine);
        entry.getJournalLines().add(creditLine);
    }

    private void createInterestJournalLines(JournalEntry entry, BankTransaction transaction) {
        // Debit: Bank Account
        JournalLine debitLine = new JournalLine();
        debitLine.setJournalEntry(entry);
        debitLine.setAccount(transaction.getBankAccount().getAccount());
        debitLine.setDescription("Bank Interest: " + transaction.getDescription());
        debitLine.setDebit(transaction.getAmount());
        debitLine.setCredit(BigDecimal.ZERO);
        debitLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(debitLine, transaction.getCurrency(), transaction.getAmount(), BigDecimal.ZERO, entry.getEntryDate());

        // Credit: Income Account
        Account incomeAccount = getAccountByCategory(org.haba.habafx.enums.AccountCategory.INCOME, transaction.getCurrency());
        JournalLine creditLine = new JournalLine();
        creditLine.setJournalEntry(entry);
        creditLine.setAccount(incomeAccount);
        creditLine.setDescription("Bank Interest: " + transaction.getDescription());
        creditLine.setDebit(BigDecimal.ZERO);
        creditLine.setCredit(transaction.getAmount());
        creditLine.setCurrency(transaction.getCurrency());
        applyBaseAmounts(creditLine, transaction.getCurrency(), BigDecimal.ZERO, transaction.getAmount(), entry.getEntryDate());

        entry.getJournalLines().add(debitLine);
        entry.getJournalLines().add(creditLine);
    }

    private Account getAccountByCategory(org.haba.habafx.enums.AccountCategory category, Currency currency) {
        List<Account> accounts = accountRepository.findByCategory(category);
        Account account = accounts.stream()
                .filter(a -> a.getCurrency() != null && a.getCurrency().equals(currency))
                .filter(Account::getIsActive)
                .findFirst()
                .orElse(null);

        if (account == null) {
            account = accounts.stream()
                    .filter(Account::getIsActive)
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            "No active account found for category: " + category));
        }

        return account;
    }

    private void applyBaseAmounts(JournalLine line, Currency lineCurrency, BigDecimal debit, BigDecimal credit, LocalDate entryDate) {
        Currency baseCurrency = getBaseCurrency();
        int baseDecimals = getCurrencyDecimals(baseCurrency);

        line.setBaseCurrency(baseCurrency);

        if (lineCurrency == null || lineCurrency.getId().equals(baseCurrency.getId())) {
            line.setFxRateUsed(BigDecimal.ONE);
            line.setBaseDebit(CurrencyUtils.round(debit, baseDecimals));
            line.setBaseCredit(CurrencyUtils.round(credit, baseDecimals));
            return;
        }

        BigDecimal rateUsed = getMidRateForCurrencyOnDate(lineCurrency, entryDate);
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

    public BankTransactionResponse getBankTransactionById(Integer id) {
        BankTransaction transaction = bankTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BankTransaction", id));
        return mapToResponse(transaction);
    }

    public List<BankTransactionResponse> getTransactionsByBankAccount(Integer bankAccountId) {
        BankAccount bankAccount = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", bankAccountId));
        return bankTransactionRepository.findByBankAccount(bankAccount).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private BankTransactionResponse mapToResponse(BankTransaction transaction) {
        BankTransactionResponse response = modelMapper.map(transaction, BankTransactionResponse.class);
        response.setBankAccountId(transaction.getBankAccount().getId());
        response.setBankAccountNumber(transaction.getBankAccount().getAccountNumber());
        response.setCurrencyId(transaction.getCurrency().getId());
        response.setCurrencyCode(transaction.getCurrency().getCode());
        if (transaction.getEntry() != null) {
            response.setEntryId(transaction.getEntry().getId());
        }
        if (transaction.getRelatedBankAccount() != null) {
            response.setRelatedBankAccountId(transaction.getRelatedBankAccount().getId());
        }
        response.setCreatedById(transaction.getCreatedBy().getId());
        response.setCreatedByName(transaction.getCreatedBy().getName());
        return response;
    }
}
