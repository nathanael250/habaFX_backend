package org.haba.habafx.repositories;

import org.haba.habafx.entities.Drawer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DrawerRepository extends JpaRepository<Drawer, Integer> {
    Optional<Drawer> findByCode(String code);
    List<Drawer> findByIsActive(Boolean isActive);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);  // For update validation
}
