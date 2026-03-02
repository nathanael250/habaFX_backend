package org.haba.habafx.repositories;

import org.haba.habafx.entities.BankAccount;
import org.haba.habafx.entities.BankTransaction;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.BankTransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Integer> {
    List<BankTransaction> findByBankAccount(BankAccount bankAccount);
    List<BankTransaction> findByTransactionType(BankTransactionType transactionType);
    List<BankTransaction> findByCreatedBy(User user);
    List<BankTransaction> findByTransactionDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT bt FROM BankTransaction bt WHERE bt.bankAccount = :account AND bt.transactionDate = :date")
    List<BankTransaction> findByBankAccountAndDate(@Param("account") BankAccount account, @Param("date") LocalDate date);
}

