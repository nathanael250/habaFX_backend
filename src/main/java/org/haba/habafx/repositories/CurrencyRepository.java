package org.haba.habafx.repositories;

import org.haba.habafx.entities.Currency;
import org.haba.habafx.enums.CurrencyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CurrencyRepository extends JpaRepository<Currency, Integer> {
    Optional<Currency> findByCode(String code);
    List<Currency> findByStatus(CurrencyStatus status);
    List<Currency> findByIsLocal(Boolean isLocal);
    boolean existsByCode(String code);
}


