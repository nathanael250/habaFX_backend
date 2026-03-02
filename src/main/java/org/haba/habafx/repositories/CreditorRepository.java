package org.haba.habafx.repositories;

import org.haba.habafx.entities.Creditor;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.ArApStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CreditorRepository extends JpaRepository<Creditor, Integer> {
    List<Creditor> findByStatus(ArApStatus status);
    List<Creditor> findByCreatedBy(User user);
    
    @Query("SELECT c FROM Creditor c WHERE c.dueDate <= :date AND c.status != 'PAID'")
    List<Creditor> findOverdueCreditors(@Param("date") LocalDate date);
    
    @Query("SELECT SUM(c.amount - c.paidAmount) FROM Creditor c WHERE c.status != 'PAID'")
    Double getTotalOutstandingCreditors();
}

