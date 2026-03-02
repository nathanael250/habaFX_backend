package org.haba.habafx.utils;

import org.haba.habafx.entities.FxTransaction;
import org.haba.habafx.enums.AccountCategory;
import org.haba.habafx.enums.TransactionSide;

import java.math.BigDecimal;

public class AccountingRules {
    
    /**
     * Determines which accounts to debit and credit for a forex transaction
     * Based on double-entry accounting principles
     */
    public static class TransactionAccounts {
        public AccountCategory debitAccount;
        public AccountCategory creditAccount;
        public BigDecimal debitAmount;
        public BigDecimal creditAmount;

        public TransactionAccounts(AccountCategory debitAccount, AccountCategory creditAccount,
                                  BigDecimal debitAmount, BigDecimal creditAmount) {
            this.debitAccount = debitAccount;
            this.creditAccount = creditAccount;
            this.debitAmount = debitAmount;
            this.creditAmount = creditAmount;
        }
    }

    /**
     * Get accounting entries for a buy transaction
     * When buying: Debit Foreign Currency Asset, Credit Local Currency Asset (Cash)
     */
    public static TransactionAccounts getBuyTransactionAccounts(FxTransaction transaction) {
        BigDecimal localAmount = transaction.getLocalAmount();
        return new TransactionAccounts(
            AccountCategory.ASSET,  // Debit: Foreign Currency Asset
            AccountCategory.ASSET,  // Credit: Local Currency Asset (Cash)
            localAmount,
            localAmount
        );
    }

    /**
     * Get accounting entries for a sell transaction
     * When selling: Debit Local Currency Asset (Cash), Credit Foreign Currency Asset
     */
    public static TransactionAccounts getSellTransactionAccounts(FxTransaction transaction) {
        BigDecimal localAmount = transaction.getLocalAmount();
        return new TransactionAccounts(
            AccountCategory.ASSET,  // Debit: Local Currency Asset (Cash)
            AccountCategory.ASSET, // Credit: Foreign Currency Asset
            localAmount,
            localAmount
        );
    }

    /**
     * Validate that debit equals credit (double-entry accounting rule)
     */
    public static boolean isBalanced(BigDecimal totalDebit, BigDecimal totalCredit) {
        return totalDebit.compareTo(totalCredit) == 0;
    }
}

