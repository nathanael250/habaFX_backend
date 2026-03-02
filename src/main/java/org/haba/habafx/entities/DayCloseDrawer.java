package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "day_close_drawers", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"day_close_id", "drawer_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DayCloseDrawer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "day_close_id", nullable = false)
    private DayClose dayClose;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_id", nullable = false)
    private CashDrawer drawer;

    @Column(name = "opening_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal openingBalance;

    @Column(name = "system_balance", nullable = false, precision = 24, scale = 6)
    private BigDecimal systemBalance;

    @Column(name = "physical_count", precision = 24, scale = 6)
    private BigDecimal physicalCount;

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

