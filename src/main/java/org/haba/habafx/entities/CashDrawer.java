package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.haba.habafx.config.DrawerStatusConverter;
import org.haba.habafx.enums.DrawerStatus;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "cash_drawers", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "status", "opened_at"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CashDrawer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_id")
    private org.haba.habafx.entities.Drawer drawer;  // Optional: Link to physical drawer

    @Convert(converter = DrawerStatusConverter.class)
    @Column(nullable = false)
    private DrawerStatus status = DrawerStatus.CLOSED;

    @Column(name = "opened_at")
    private LocalDateTime openedAt;

    @Column(name = "closed_at")
    private LocalDateTime closedAt;

    @Column(name = "business_date")
    private java.time.LocalDate businessDate;  // The business day this drawer belongs to

    @OneToMany(mappedBy = "drawer", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    private Set<CashDrawerCurrency> currencies = new HashSet<>();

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


