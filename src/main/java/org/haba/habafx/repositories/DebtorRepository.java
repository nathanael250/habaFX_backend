package org.haba.habafx.repositories;

import org.haba.habafx.entities.Debtor;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.ArApStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DebtorRepository extends JpaRepository<Debtor, Integer> {
    List<Debtor> findByClientName(String clientName);
    List<Debtor> findByStatus(ArApStatus status);
    List<Debtor> findByCreatedBy(User user);
    
    @Query("SELECT d FROM Debtor d WHERE d.dueDate <= :date AND d.status != 'PAID'")
    List<Debtor> findOverdueDebtors(@Param("date") LocalDate date);
    
    @Query("SELECT SUM(d.amount - d.paidAmount) FROM Debtor d WHERE d.status != 'PAID'")
    Double getTotalOutstandingDebtors();
}

