package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.InvoicePaperSize;

import java.time.LocalDateTime;

@Data
public class InvoiceSettingsResponse {
    private Integer id;
    private String companyName;
    private String companyAddress;
    private String companyPhone;
    private String companyEmail;
    private String companyTin;
    private String logoUrl;
    private String headerText;
    private String footerText;
    private Boolean showLogo;
    private Boolean showTin;
    private Boolean showCashier;
    private Boolean showExchangeRate;
    private Boolean showTransactionReference;
    private InvoicePaperSize paperSize;
    private InvoicePaperSize paperType;
    private Integer printCopies;
    private String invoicePrefix;
    private Long nextInvoiceNumber;
    private Boolean resetNumberDaily;
    private Boolean isActive;
    private Integer updatedById;
    private String updatedByName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
