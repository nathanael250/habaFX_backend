package org.haba.habafx.repositories;

import org.haba.habafx.entities.DayClose;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.DayCloseStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DayCloseRepository extends JpaRepository<DayClose, Integer> {
    Optional<DayClose> findByCloseDate(LocalDate closeDate);
    List<DayClose> findByStatus(DayCloseStatus status);
    List<DayClose> findByClosedBy(User user);
    
    @Query("SELECT dc FROM DayClose dc WHERE dc.closeDate BETWEEN :startDate AND :endDate ORDER BY dc.closeDate DESC")
    List<DayClose> findByCloseDateBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT dc FROM DayClose dc WHERE dc.closeDate < :date AND dc.status = 'CLOSED' ORDER BY dc.closeDate DESC LIMIT 1")
    Optional<DayClose> findLastClosedDayBefore(@Param("date") LocalDate date);
}

