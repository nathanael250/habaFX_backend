package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.haba.habafx.config.IdTypeConverter;
import org.haba.habafx.enums.IdType;

import java.time.LocalDateTime;

@Entity
@Table(name = "clients", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"id_type", "id_number"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Client {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Convert(converter = IdTypeConverter.class)
    @Column(name = "id_type", nullable = false)
    private IdType idType;

    @Column(name = "id_number", nullable = false, length = 100)
    private String idNumber;

    @Column(length = 50)
    private String phone;

    @Column(length = 100)
    private String nationality;

    @Column(name = "credit_allowed", nullable = false)
    private Boolean creditAllowed = false;

    @Column(name = "credit_limit", precision = 24, scale = 6)
    private java.math.BigDecimal creditLimit;

    @Column(name = "payment_terms_days")
    private Integer paymentTermsDays;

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


