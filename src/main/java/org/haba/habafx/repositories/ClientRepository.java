package org.haba.habafx.repositories;

import org.haba.habafx.entities.Client;
import org.haba.habafx.enums.IdType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Integer> {
    Optional<Client> findByIdTypeAndIdNumber(IdType idType, String idNumber);
    boolean existsByIdTypeAndIdNumber(IdType idType, String idNumber);
}


