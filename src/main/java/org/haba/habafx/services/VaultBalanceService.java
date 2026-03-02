package org.haba.habafx.services;

import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.JournalEntry;
import org.haba.habafx.entities.JournalLine;
import org.haba.habafx.enums.TransactionStatus;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.JournalLineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service to calculate vault balances from journal entries.
 * Vault balances are calculated as: SUM(debit) - SUM(credit) for ASSET accounts.
 */
@Service
@Transactional(readOnly = true)
public class VaultBalanceService {

    private final AccountRepository accountRepository;
    private final CurrencyRepository currencyRepository;
    private final JournalLineRepository journalLineRepository;

    @Autowired
    public VaultBalanceService(AccountRepository accountRepository,
                              CurrencyRepository currencyRepository,
                              JournalLineRepository journalLineRepository) {
        this.accountRepository = accountRepository;
        this.currencyRepository = currencyRepository;
        this.journalLineRepository = journalLineRepository;
    }

    /**
     * Get vault balance for a specific currency.
     * Looks for account with code pattern "VAULT_{CURRENCY_CODE}" or "VAULT-{CURRENCY_CODE}"
     * 
     * @param currencyId The currency ID
     * @return The vault balance (debit - credit for asset accounts)
     */
    public BigDecimal getVaultBalance(Integer currencyId) {
        Currency currency = currencyRepository.findById(currencyId)
                .orElseThrow(() -> new RuntimeException("Currency not found: " + currencyId));

        // Try to find vault account for this currency
        // Common patterns: VAULT_RWF, VAULT-USD, Vault RWF, etc.
        Optional<Account> vaultAccount = findVaultAccount(currency);
        
        if (vaultAccount.isEmpty()) {
            // If no vault account exists, return zero
            // In production, you might want to create it automatically or throw an exception
            return BigDecimal.ZERO;
        }

        return calculateAccountBalance(vaultAccount.get(), currency);
    }

    /**
     * Get vault balances for all currencies.
     * 
     * @return Map of currency ID to vault balance
     */
    public Map<Integer, BigDecimal> getAllVaultBalances() {
        List<Currency> currencies = currencyRepository.findAll();
        Map<Integer, BigDecimal> balances = new HashMap<>();

        for (Currency currency : currencies) {
            BigDecimal balance = getVaultBalance(currency.getId());
            balances.put(currency.getId(), balance);
        }

        return balances;
    }

    /**
     * Calculate account balance for a specific account and currency.
     * For ASSET accounts: Balance = SUM(debit) - SUM(credit)
     * For LIABILITY/EQUITY accounts: Balance = SUM(credit) - SUM(debit)
     * 
     * @param account The account
     * @param currency The currency
     * @return The account balance
     */
    public BigDecimal calculateAccountBalance(Account account, Currency currency) {
        List<JournalLine> lines = journalLineRepository.findByAccountAndCurrency(account, currency);
        
        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (JournalLine line : lines) {
            // Only count posted entries
            JournalEntry entry = line.getJournalEntry();
            if (entry != null && entry.getStatus() == TransactionStatus.POSTED) {
                totalDebit = totalDebit.add(line.getDebit());
                totalCredit = totalCredit.add(line.getCredit());
            }
        }

        // For ASSET accounts: debit increases, credit decreases
        // For LIABILITY/EQUITY: credit increases, debit decreases
        if (account.getCategory().name().equals("ASSET")) {
            return totalDebit.subtract(totalCredit);
        } else {
            return totalCredit.subtract(totalDebit);
        }
    }

    /**
     * Find vault account for a currency.
     * Tries multiple naming patterns.
     */
    private Optional<Account> findVaultAccount(Currency currency) {
        String currencyCode = currency.getCode();
        
        // Try different naming patterns
        String[] patterns = {
            "VAULT_" + currencyCode,
            "VAULT-" + currencyCode,
            "Vault " + currencyCode,
            "VAULT " + currencyCode,
            "Vault-" + currencyCode,
            "VAULT" + currencyCode
        };

        for (String pattern : patterns) {
            Optional<Account> account = accountRepository.findByCode(pattern);
            if (account.isPresent()) {
                return account;
            }
        }

        // If no pattern matches, search by name containing "vault" and currency
        List<Account> allAccounts = accountRepository.findAll();
        for (Account account : allAccounts) {
            String name = account.getName().toUpperCase();
            String code = account.getCode().toUpperCase();
            if ((name.contains("VAULT") || code.contains("VAULT")) && 
                account.getCurrency() != null && 
                account.getCurrency().getId().equals(currency.getId())) {
                return Optional.of(account);
            }
        }

        return Optional.empty();
    }

    /**
     * Check if vault has sufficient balance for a given amount.
     * 
     * @param currencyId The currency ID
     * @param amount The amount to check
     * @return true if vault has sufficient balance
     */
    public boolean hasSufficientBalance(Integer currencyId, BigDecimal amount) {
        BigDecimal vaultBalance = getVaultBalance(currencyId);
        return vaultBalance.compareTo(amount) >= 0;
    }
}

