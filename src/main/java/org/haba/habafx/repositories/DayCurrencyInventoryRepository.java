package org.haba.habafx.repositories;

import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.DayClose;
import org.haba.habafx.entities.DayCurrencyInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DayCurrencyInventoryRepository extends JpaRepository<DayCurrencyInventory, Integer> {
    List<DayCurrencyInventory> findByDayClose(DayClose dayClose);
    Optional<DayCurrencyInventory> findByDayCloseAndCurrency(DayClose dayClose, Currency currency);
}

