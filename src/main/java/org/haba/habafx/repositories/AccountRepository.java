package org.haba.habafx.repositories;

import org.haba.habafx.entities.Account;
import org.haba.habafx.enums.AccountCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Integer> {
    Optional<Account> findByCode(String code);
    List<Account> findByCategory(AccountCategory category);
    List<Account> findByParent(Account parent);
    List<Account> findByIsActive(Boolean isActive);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Integer id);  // For update validation
}


