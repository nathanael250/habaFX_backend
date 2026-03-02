package org.haba.habafx.repositories;

import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.DayClose;
import org.haba.habafx.entities.DayCloseDrawer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DayCloseDrawerRepository extends JpaRepository<DayCloseDrawer, Integer> {
    List<DayCloseDrawer> findByDayClose(DayClose dayClose);
    Optional<DayCloseDrawer> findByDayCloseAndDrawer(DayClose dayClose, CashDrawer drawer);
}

