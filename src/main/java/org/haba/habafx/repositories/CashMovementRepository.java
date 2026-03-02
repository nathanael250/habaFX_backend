package org.haba.habafx.repositories;

import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.CashMovement;
import org.haba.habafx.enums.CashMovementType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CashMovementRepository extends JpaRepository<CashMovement, Integer> {
    List<CashMovement> findByDrawer(CashDrawer drawer);
    List<CashMovement> findByDrawerAndMovementType(CashDrawer drawer, CashMovementType movementType);
    List<CashMovement> findByDrawerAndCreatedAtBetween(CashDrawer drawer, LocalDateTime start, LocalDateTime end);
}


