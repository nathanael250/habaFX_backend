package org.haba.habafx.services;

import org.haba.habafx.dto.requests.ManualJournalEntryRequest;
import org.haba.habafx.dto.responses.JournalEntryResponse;
import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.ExchangeRate;
import org.haba.habafx.entities.Journal;
import org.haba.habafx.entities.JournalEntry;
import org.haba.habafx.entities.JournalLine;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.AccountCategory;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.BankAccountRepository;
import org.haba.habafx.repositories.CashDrawerRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.ExchangeRateRepository;
import org.haba.habafx.repositories.JournalEntryRepository;
import org.haba.habafx.repositories.JournalLineRepository;
import org.haba.habafx.repositories.UserRepository;
import org.haba.habafx.utils.PeriodUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JournalEntryServiceManualEntryTest {

    private JournalEntryRepository journalEntryRepository;
    private JournalLineRepository journalLineRepository;
    private AccountRepository accountRepository;
    private CurrencyRepository currencyRepository;
    private UserRepository userRepository;
    private AccountingPeriodService accountingPeriodService;
    private JournalService journalService;
    private BankAccountRepository bankAccountRepository;
    private CashDrawerRepository cashDrawerRepository;
    private ExchangeRateRepository exchangeRateRepository;

    private JournalEntryService journalEntryService;

    @BeforeEach
    void setUp() {
        journalEntryRepository = mock(JournalEntryRepository.class);
        journalLineRepository = mock(JournalLineRepository.class);
        accountRepository = mock(AccountRepository.class);
        currencyRepository = mock(CurrencyRepository.class);
        userRepository = mock(UserRepository.class);
        accountingPeriodService = mock(AccountingPeriodService.class);
        journalService = mock(JournalService.class);
        bankAccountRepository = mock(BankAccountRepository.class);
        cashDrawerRepository = mock(CashDrawerRepository.class);
        exchangeRateRepository = mock(ExchangeRateRepository.class);

        journalEntryService = new JournalEntryService(
                journalEntryRepository,
                journalLineRepository,
                accountRepository,
                currencyRepository,
                userRepository,
                accountingPeriodService,
                journalService,
                new ModelMapper(),
                bankAccountRepository,
                cashDrawerRepository,
                exchangeRateRepository
        );
    }

    @Test
    void shouldRejectAccountCurrencyMismatch() {
        LocalDate entryDate = LocalDate.of(2026, 1, 15);
        String period = PeriodUtils.getPeriod(entryDate);
        ManualJournalEntryRequest request = buildTwoLineRequest(entryDate, period, 101, 102,
                new BigDecimal("100.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, new BigDecimal("132000.00"),
                2, 2);

        Currency rwf = currency(2, "RWF", true, 0);
        Currency usd = currency(1, "USD", false, 2);
        Account usdAccount = account(101, "1101", "Vault USD", usd, true, true);
        Account rwfAccount = account(102, "3101", "Owner Capital", rwf, true, true);
        User user = user(7, "Tester");

        doNothing().when(accountingPeriodService).validatePeriodNotLocked(period);
        when(userRepository.findById(7)).thenReturn(Optional.of(user));
        when(currencyRepository.findByIsLocal(true)).thenReturn(List.of(rwf));
        when(accountRepository.findAllById(any())).thenReturn(List.of(usdAccount, rwfAccount));
        when(currencyRepository.findAllById(any())).thenReturn(List.of(usd, rwf));

        ValidationException ex = assertThrows(ValidationException.class,
                () -> journalEntryService.createManualJournalEntry(request, 7));

        assertTrue(ex.getMessage().contains("ACCOUNT_CURRENCY_MISMATCH"));
        verify(journalEntryRepository, never()).save(any(JournalEntry.class));
    }

    @Test
    void shouldRejectWhenFxRateMissingForForeignPostingCurrency() {
        LocalDate entryDate = LocalDate.of(2026, 1, 15);
        String period = PeriodUtils.getPeriod(entryDate);
        ManualJournalEntryRequest request = buildTwoLineRequest(entryDate, period, 201, 202,
                new BigDecimal("100.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, new BigDecimal("130000.00"),
                null, null);

        Currency rwf = currency(2, "RWF", true, 0);
        Currency usd = currency(1, "USD", false, 2);
        Account usdAccount = account(201, "1101", "Vault USD", usd, true, true);
        Account rwfAccount = account(202, "3101", "Owner Capital", null, true, true);
        User user = user(8, "Tester");

        doNothing().when(accountingPeriodService).validatePeriodNotLocked(period);
        when(userRepository.findById(8)).thenReturn(Optional.of(user));
        when(currencyRepository.findByIsLocal(true)).thenReturn(List.of(rwf));
        when(accountRepository.findAllById(any())).thenReturn(List.of(usdAccount, rwfAccount));
        when(exchangeRateRepository.findActiveRateForCurrency(eq(usd), eq(entryDate.atTime(LocalTime.MAX))))
                .thenReturn(Optional.empty());

        ValidationException ex = assertThrows(ValidationException.class,
                () -> journalEntryService.createManualJournalEntry(request, 8));

        assertTrue(ex.getMessage().contains("No active rate for USD on 2026-01-15"));
        verify(journalEntryRepository, never()).save(any(JournalEntry.class));
    }

    @Test
    void shouldPostManualEntryUsingMidRateAndBalancedBaseTotals() {
        LocalDate entryDate = LocalDate.of(2026, 1, 15);
        String period = PeriodUtils.getPeriod(entryDate);
        ManualJournalEntryRequest request = buildTwoLineRequest(entryDate, period, 301, 302,
                new BigDecimal("5000.00"), BigDecimal.ZERO,
                BigDecimal.ZERO, new BigDecimal("6600000"),
                null, null);

        Currency rwf = currency(2, "RWF", true, 0);
        Currency usd = currency(1, "USD", false, 2);
        Account usdAccount = account(301, "1101", "Vault USD", usd, true, true);
        Account rwfAccount = account(302, "3101", "Owner Capital", null, true, true);
        User user = user(9, "Tester");
        Journal journal = journal(5, "GJ", "General Journal");

        ExchangeRate rate = new ExchangeRate();
        rate.setBuyRate(new BigDecimal("1310"));
        rate.setSellRate(new BigDecimal("1330"));

        List<JournalLine> savedLines = new ArrayList<>();
        AtomicReference<JournalEntry> savedEntryRef = new AtomicReference<>();

        doNothing().when(accountingPeriodService).validatePeriodNotLocked(period);
        when(userRepository.findById(9)).thenReturn(Optional.of(user));
        when(currencyRepository.findByIsLocal(true)).thenReturn(List.of(rwf));
        when(accountRepository.findAllById(any())).thenReturn(List.of(usdAccount, rwfAccount));
        when(exchangeRateRepository.findActiveRateForCurrency(eq(usd), eq(entryDate.atTime(LocalTime.MAX))))
                .thenReturn(Optional.of(rate));
        when(journalService.getJournalEntityByCode("GJ")).thenReturn(journal);
        when(journalEntryRepository.save(any(JournalEntry.class))).thenAnswer(invocation -> {
            JournalEntry toSave = invocation.getArgument(0);
            toSave.setId(900);
            savedEntryRef.set(toSave);
            return toSave;
        });
        when(journalLineRepository.save(any(JournalLine.class))).thenAnswer(invocation -> {
            JournalLine line = invocation.getArgument(0);
            savedLines.add(line);
            return line;
        });
        when(journalEntryRepository.findById(900)).thenAnswer(invocation -> Optional.of(savedEntryRef.get()));
        when(journalLineRepository.findByJournalEntry(any(JournalEntry.class))).thenReturn(savedLines);

        JournalEntryResponse response = journalEntryService.createManualJournalEntry(request, 9);

        assertEquals(900, response.getId());
        assertEquals(2, response.getJournalLines().size());
        assertEquals(new BigDecimal("1320.0000000000"),
                response.getJournalLines().stream()
                        .filter(line -> "USD".equals(line.getCurrencyCode()))
                        .findFirst()
                        .orElseThrow()
                        .getFxRateUsed());
        assertEquals(new BigDecimal("6600000"),
                response.getJournalLines().stream()
                        .filter(line -> "USD".equals(line.getCurrencyCode()))
                        .findFirst()
                        .orElseThrow()
                        .getBaseDebit());
    }

    private ManualJournalEntryRequest buildTwoLineRequest(
            LocalDate entryDate,
            String period,
            Integer debitAccountId,
            Integer creditAccountId,
            BigDecimal debitAmount,
            BigDecimal debitCredit,
            BigDecimal creditDebit,
            BigDecimal creditAmount,
            Integer debitCurrencyId,
            Integer creditCurrencyId) {
        ManualJournalEntryRequest request = new ManualJournalEntryRequest();
        request.setEntryDate(entryDate);
        request.setPeriod(period);

        ManualJournalEntryRequest.JournalLineRequest debitLine = new ManualJournalEntryRequest.JournalLineRequest();
        debitLine.setAccountId(debitAccountId);
        debitLine.setDebit(debitAmount);
        debitLine.setCredit(debitCredit);
        debitLine.setCurrencyId(debitCurrencyId);
        debitLine.setDescription("Debit line");

        ManualJournalEntryRequest.JournalLineRequest creditLine = new ManualJournalEntryRequest.JournalLineRequest();
        creditLine.setAccountId(creditAccountId);
        creditLine.setDebit(creditDebit);
        creditLine.setCredit(creditAmount);
        creditLine.setCurrencyId(creditCurrencyId);
        creditLine.setDescription("Credit line");

        request.setJournalLines(List.of(debitLine, creditLine));
        return request;
    }

    private Currency currency(Integer id, String code, boolean isLocal, int decimals) {
        Currency currency = new Currency();
        currency.setId(id);
        currency.setCode(code);
        currency.setIsLocal(isLocal);
        currency.setDecimals(decimals);
        return currency;
    }

    private Account account(Integer id, String code, String name, Currency currency, boolean isActive, boolean isPostable) {
        Account account = new Account();
        account.setId(id);
        account.setCode(code);
        account.setName(name);
        account.setCategory(AccountCategory.ASSET);
        account.setCurrency(currency);
        account.setIsActive(isActive);
        account.setIsPostable(isPostable);
        return account;
    }

    private User user(Integer id, String name) {
        User user = new User();
        user.setId(id);
        user.setName(name);
        user.setEmail(name.toLowerCase() + "@example.com");
        return user;
    }

    private Journal journal(Integer id, String code, String name) {
        Journal journal = new Journal();
        journal.setId(id);
        journal.setCode(code);
        journal.setName(name);
        return journal;
    }
}
