package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.haba.habafx.config.DayCloseStatusConverter;
import org.haba.habafx.enums.DayCloseStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "day_close", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"close_date"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DayClose {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "close_date", nullable = false, unique = true)
    private LocalDate closeDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "closed_by", nullable = false)
    private User closedBy;

    @Convert(converter = DayCloseStatusConverter.class)
    @Column(nullable = false)
    private DayCloseStatus status = DayCloseStatus.OPEN;

    @Column(name = "total_cash_expected", nullable = false, precision = 24, scale = 6)
    private BigDecimal totalCashExpected = BigDecimal.ZERO;

    @Column(name = "total_cash_actual", nullable = false, precision = 24, scale = 6)
    private BigDecimal totalCashActual = BigDecimal.ZERO;

    @Column(name = "total_variance", precision = 24, scale = 6, insertable = false, updatable = false)
    private BigDecimal totalVariance;

    @Column(name = "total_transactions")
    private Integer totalTransactions = 0;

    @Column(name = "total_buy_amount", precision = 24, scale = 6)
    private BigDecimal totalBuyAmount = BigDecimal.ZERO;

    @Column(name = "total_sell_amount", precision = 24, scale = 6)
    private BigDecimal totalSellAmount = BigDecimal.ZERO;

    @Column(name = "total_profit", precision = 24, scale = 6)
    private BigDecimal totalProfit = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @OneToMany(mappedBy = "dayClose", cascade = CascadeType.ALL)
    private List<DayCurrencyInventory> currencyInventories = new ArrayList<>();

    @OneToMany(mappedBy = "dayClose", cascade = CascadeType.ALL)
    private List<DayCloseDrawer> drawers = new ArrayList<>();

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

