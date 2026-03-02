package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "drawers", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"code"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Drawer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;  // Unique drawer identifier (e.g., "DRAWER-001")

    @Column(nullable = false, length = 100)
    private String name;  // Drawer name (e.g., "Main Counter Drawer")

    @Column(length = 100)
    private String location;  // Optional location (e.g., "Counter 1", "Back Office")

    @Column(length = 500)
    private String description;  // Optional description

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;  // Whether the drawer is active/available

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "drawer", fetch = FetchType.LAZY)
    private Set<CashDrawer> cashDrawers = new HashSet<>();  // Cash drawer sessions using this physical drawer

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
