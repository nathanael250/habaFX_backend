package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.haba.habafx.config.BankAccountStatusConverter;
import org.haba.habafx.config.BankAccountTypeConverter;
import org.haba.habafx.enums.BankAccountStatus;
import org.haba.habafx.enums.BankAccountType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BankAccount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Column(name = "bank_name", nullable = false, length = 100)
    private String bankName;

    @Column(length = 100)
    private String branch;

    @Column(name = "account_number", nullable = false, length = 50, unique = true)
    private String accountNumber;

    @Convert(converter = BankAccountTypeConverter.class)
    @Column(name = "account_type", nullable = false)
    private BankAccountType accountType = BankAccountType.CHECKING;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(name = "opening_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal openingBalance = BigDecimal.ZERO;

    @Column(name = "current_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Convert(converter = BankAccountStatusConverter.class)
    @Column(nullable = false)
    private BankAccountStatus status = BankAccountStatus.ACTIVE;

    @OneToMany(mappedBy = "bankAccount", cascade = CascadeType.ALL)
    private List<BankTransaction> transactions = new ArrayList<>();

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

