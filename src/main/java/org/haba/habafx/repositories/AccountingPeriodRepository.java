package org.haba.habafx.repositories;

import org.haba.habafx.entities.AccountingPeriod;
import org.haba.habafx.enums.PeriodStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountingPeriodRepository extends JpaRepository<AccountingPeriod, Integer> {
    Optional<AccountingPeriod> findByPeriod(String period);
    List<AccountingPeriod> findByStatus(PeriodStatus status);
    boolean existsByPeriod(String period);
}


