package org.haba.habafx.repositories;

import org.haba.habafx.entities.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, Integer> {
    List<ExpenseCategory> findByIsActiveTrue();
    Optional<ExpenseCategory> findByName(String name);
    boolean existsByName(String name);
}

