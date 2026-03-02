package org.haba.habafx.repositories;

import org.haba.habafx.entities.InvoiceSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InvoiceSettingsRepository extends JpaRepository<InvoiceSettings, Integer> {
    Optional<InvoiceSettings> findFirstByIsActiveTrueOrderByIdAsc();
}

