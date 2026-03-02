package org.haba.habafx.repositories;

import org.haba.habafx.entities.BankAccount;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.enums.BankAccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Integer> {
    Optional<BankAccount> findByAccountNumber(String accountNumber);
    List<BankAccount> findByStatus(BankAccountStatus status);
    List<BankAccount> findByCurrency(Currency currency);
    boolean existsByAccountNumber(String accountNumber);
}

