package org.haba.habafx.repositories;

import org.haba.habafx.entities.Journal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JournalRepository extends JpaRepository<Journal, Integer> {
    Optional<Journal> findByCode(String code);
    Optional<Journal> findByName(String name);
    List<Journal> findByIsActiveTrue();
    boolean existsByCode(String code);
}

