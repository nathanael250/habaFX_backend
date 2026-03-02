package org.haba.habafx.repositories;

import org.haba.habafx.entities.JournalEntry;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface JournalEntryRepository extends JpaRepository<JournalEntry, Integer> {
    List<JournalEntry> findByPeriod(String period);
    List<JournalEntry> findByStatus(TransactionStatus status);
    List<JournalEntry> findByCreatedBy(User user);
    List<JournalEntry> findBySourceTypeAndSourceId(String sourceType, Integer sourceId);
    
    @Query("SELECT je FROM JournalEntry je WHERE je.entryDate BETWEEN :startDate AND :endDate")
    List<JournalEntry> findByDateRange(@Param("startDate") LocalDate startDate, 
                                      @Param("endDate") LocalDate endDate);
}


