package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.haba.habafx.config.TransactionSideConverter;
import org.haba.habafx.config.TransactionStatusConverter;
import org.haba.habafx.enums.TransactionSide;
import org.haba.habafx.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fx_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FxTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cashier_id", nullable = false)
    private User cashier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traded_currency_id", nullable = false)
    private Currency tradedCurrency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "local_currency_id", nullable = false)
    private Currency localCurrency;

    @Convert(converter = TransactionSideConverter.class)
    @Column(nullable = false)
    private TransactionSide side;

    @Column(name = "amount_traded", nullable = false, precision = 24, scale = 6)
    private BigDecimal amountTraded;

    @Column(name = "local_amount", nullable = false, precision = 24, scale = 6)
    private BigDecimal localAmount;

    @Column(name = "rate_applied", nullable = false, precision = 18, scale = 6)
    private BigDecimal rateApplied;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exchange_rate_id", nullable = false)
    private ExchangeRate exchangeRate;

    @Convert(converter = TransactionStatusConverter.class)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.POSTED;

    @Column(name = "paid_amount", precision = 24, scale = 6)
    private BigDecimal paidAmount;

    @Column(name = "balance_amount", precision = 24, scale = 6)
    private BigDecimal balanceAmount;

    @Column(name = "due_date")
    private java.time.LocalDate dueDate;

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


