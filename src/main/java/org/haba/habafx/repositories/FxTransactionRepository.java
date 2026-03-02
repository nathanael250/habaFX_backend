package org.haba.habafx.repositories;

import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.FxTransaction;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.TransactionSide;
import org.haba.habafx.enums.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FxTransactionRepository extends JpaRepository<FxTransaction, Integer> {
    List<FxTransaction> findByCashier(User cashier);
    List<FxTransaction> findByCashierAndStatus(User cashier, TransactionStatus status);
    List<FxTransaction> findByTradedCurrency(Currency currency);
    List<FxTransaction> findBySide(TransactionSide side);
    
    @Query("SELECT ft FROM FxTransaction ft WHERE ft.createdAt BETWEEN :startDate AND :endDate")
    List<FxTransaction> findByDateRange(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);
}


