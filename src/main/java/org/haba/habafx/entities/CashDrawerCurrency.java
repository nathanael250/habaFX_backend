package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cash_drawer_currencies", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"drawer_id", "currency_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CashDrawerCurrency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_id", nullable = false)
    private CashDrawer drawer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(name = "opening_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal openingBalance = BigDecimal.ZERO;

    @Column(name = "current_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "closing_balance", precision = 24, scale = 6)
    private BigDecimal closingBalance;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        // Initialize current balance with opening balance
        if (currentBalance == null || currentBalance.compareTo(BigDecimal.ZERO) == 0) {
            currentBalance = openingBalance;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}


