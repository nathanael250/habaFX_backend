package org.haba.habafx.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.haba.habafx.enums.InvoicePaperSize;

import java.time.LocalDateTime;

@Entity
@Table(name = "invoice_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvoiceSettings {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "company_name", nullable = false, length = 150)
    private String companyName;

    @Column(name = "company_address", length = 255)
    private String companyAddress;

    @Column(name = "company_phone", length = 50)
    private String companyPhone;

    @Column(name = "company_email", length = 150)
    private String companyEmail;

    @Column(name = "company_tin", length = 50)
    private String companyTin;

    @Column(name = "logo_url", length = 500)
    private String logoUrl;

    @Column(name = "header_text", length = 255)
    private String headerText;

    @Column(name = "footer_text", length = 500)
    private String footerText;

    @Column(name = "show_logo", nullable = false)
    private Boolean showLogo = true;

    @Column(name = "show_tin", nullable = false)
    private Boolean showTin = true;

    @Column(name = "show_cashier", nullable = false)
    private Boolean showCashier = true;

    @Column(name = "show_exchange_rate", nullable = false)
    private Boolean showExchangeRate = true;

    @Column(name = "show_transaction_reference", nullable = false)
    private Boolean showTransactionReference = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "paper_size", nullable = false)
    private InvoicePaperSize paperSize = InvoicePaperSize.RECEIPT_80MM;

    @Column(name = "print_copies", nullable = false)
    private Integer printCopies = 1;

    @Column(name = "invoice_prefix", nullable = false, length = 20)
    private String invoicePrefix = "INV";

    @Column(name = "next_invoice_number", nullable = false)
    private Long nextInvoiceNumber = 1L;

    @Column(name = "reset_number_daily", nullable = false)
    private Boolean resetNumberDaily = false;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "updated_by")
    private User updatedBy;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
        if (isActive == null) {
            isActive = true;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

