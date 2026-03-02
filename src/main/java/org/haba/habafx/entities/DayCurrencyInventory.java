package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "day_currency_inventory", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"day_close_id", "currency_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DayCurrencyInventory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "day_close_id", nullable = false)
    private DayClose dayClose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "currency_id", nullable = false)
    private Currency currency;

    @Column(name = "opening_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal openingBalance = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 6)
    private BigDecimal bought = BigDecimal.ZERO;

    @Column(nullable = false, precision = 24, scale = 6)
    private BigDecimal sold = BigDecimal.ZERO;

    @Column(name = "system_closing", nullable = false, precision = 24, scale = 6)
    private BigDecimal systemClosing = BigDecimal.ZERO;

    @Column(name = "actual_closing", precision = 24, scale = 6)
    private BigDecimal actualClosing;

    @Column(precision = 24, scale = 6, insertable = false, updatable = false)
    private BigDecimal variance;

    @Column(length = 255)
    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}

