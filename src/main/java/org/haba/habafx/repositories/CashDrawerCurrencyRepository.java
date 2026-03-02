package org.haba.habafx.repositories;

import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.CashDrawerCurrency;
import org.haba.habafx.entities.Currency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CashDrawerCurrencyRepository extends JpaRepository<CashDrawerCurrency, Integer> {
    List<CashDrawerCurrency> findByDrawer(CashDrawer drawer);
    Optional<CashDrawerCurrency> findByDrawerAndCurrency(CashDrawer drawer, Currency currency);
    
    @Query("SELECT cdc FROM CashDrawerCurrency cdc WHERE cdc.drawer = :drawer AND cdc.currency = :currency")
    Optional<CashDrawerCurrency> findDrawerCurrency(@Param("drawer") CashDrawer drawer, @Param("currency") Currency currency);
}


