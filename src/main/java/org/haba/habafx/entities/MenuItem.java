package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "menu_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 250)
    private String route;  // Frontend route, e.g., /my-drawer/summary

    @Column(length = 50)
    private String module;  // Module name for grouping, e.g., "MY_DRAWER"

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private MenuItem parent;  // Parent menu item for nested menus

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<MenuItem> children = new ArrayList<>();

    @Column(name = "is_report")
    private Boolean isReport = false;  // Whether this is a report menu item

    @Column(name = "permission_code", length = 100)
    private String permissionCode;  // Required permission code to view this menu

    @Column(length = 100)
    private String icon;  // Icon name or class

    @Column(name = "order_index")
    private Integer orderIndex = 0;  // Display order

    @Column(name = "is_active")
    private Boolean isActive = true;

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








