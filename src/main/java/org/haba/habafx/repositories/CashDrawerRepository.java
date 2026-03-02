package org.haba.habafx.repositories;

import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.DrawerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CashDrawerRepository extends JpaRepository<CashDrawer, Integer> {
    List<CashDrawer> findByUser(User user);
    List<CashDrawer> findByStatus(DrawerStatus status);
    
    /**
     * Find drawer(s) for a user with specific status.
     * Returns Optional for single result queries (e.g., finding open drawer).
     */
    Optional<CashDrawer> findByUserAndStatus(User user, DrawerStatus status);
    
    /**
     * Find the most recent closed drawer for a user (for carry-forward logic)
     */
    @Query("SELECT cd FROM CashDrawer cd WHERE cd.user = :user AND cd.status = 'CLOSED' ORDER BY cd.closedAt DESC")
    Optional<CashDrawer> findLatestClosedDrawerByUser(@Param("user") User user);
}

