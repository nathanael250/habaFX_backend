package org.haba.habafx.repositories;

import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.JournalEntry;
import org.haba.habafx.entities.JournalLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JournalLineRepository extends JpaRepository<JournalLine, Integer> {
    List<JournalLine> findByJournalEntry(JournalEntry journalEntry);
    List<JournalLine> findByAccount(Account account);
    
    @Query("SELECT jl FROM JournalLine jl WHERE jl.account = :account AND jl.currency = :currency")
    List<JournalLine> findByAccountAndCurrency(@Param("account") Account account, @Param("currency") Currency currency);

    @Query("SELECT COALESCE(SUM(jl.baseDebit), 0), COALESCE(SUM(jl.baseCredit), 0) " +
           "FROM JournalLine jl JOIN jl.journalEntry je " +
           "WHERE je.entryDate BETWEEN :startDate AND :endDate " +
           "AND je.status = :status")
    Object[] sumBaseByDateRange(@Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate,
                                @Param("status") org.haba.habafx.enums.TransactionStatus status);
}
