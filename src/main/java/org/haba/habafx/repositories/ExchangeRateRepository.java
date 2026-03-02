package org.haba.habafx.repositories;

import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Integer> {
    List<ExchangeRate> findByCurrency(Currency currency);
    
    @Query("SELECT er FROM ExchangeRate er WHERE er.currency = :currency " +
           "AND er.isActive = true " +
           "AND (er.effectiveTo IS NULL OR er.effectiveTo >= :date) " +
           "AND er.effectiveFrom <= :date " +
           "ORDER BY er.effectiveFrom DESC")
    Optional<ExchangeRate> findActiveRateForCurrency(@Param("currency") Currency currency, 
                                                      @Param("date") LocalDateTime date);
    
    List<ExchangeRate> findByCurrencyAndIsActive(Currency currency, Boolean isActive);
    
    /**
     * Check if an exchange rate exists with the same currency and effectiveFrom date
     * (excluding the current record if updating)
     */
    @Query("SELECT COUNT(er) > 0 FROM ExchangeRate er WHERE er.currency = :currency " +
           "AND er.effectiveFrom = :effectiveFrom " +
           "AND (:excludeId IS NULL OR er.id != :excludeId)")
    boolean existsByCurrencyAndEffectiveFrom(@Param("currency") Currency currency,
                                             @Param("effectiveFrom") LocalDateTime effectiveFrom,
                                             @Param("excludeId") Integer excludeId);
}


