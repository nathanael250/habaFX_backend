package org.haba.habafx.dto.requests;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.haba.habafx.enums.InvoicePaperSize;

@Data
public class UpdateInvoiceSettingsRequest {
    @JsonAlias("company_name")
    @Size(max = 150, message = "Company name cannot exceed 150 characters")
    private String companyName;

    @JsonAlias("company_address")
    @Size(max = 255, message = "Company address cannot exceed 255 characters")
    private String companyAddress;

    @JsonAlias("company_phone")
    @Size(max = 50, message = "Company phone cannot exceed 50 characters")
    private String companyPhone;

    @JsonAlias("company_email")
    @Size(max = 150, message = "Company email cannot exceed 150 characters")
    private String companyEmail;

    @JsonAlias("company_tin")
    @Size(max = 50, message = "Company TIN cannot exceed 50 characters")
    private String companyTin;

    @JsonAlias("logo_url")
    @Size(max = 500, message = "Logo URL cannot exceed 500 characters")
    private String logoUrl;

    @JsonAlias("header_text")
    @Size(max = 255, message = "Header text cannot exceed 255 characters")
    private String headerText;

    @JsonAlias("footer_text")
    @Size(max = 500, message = "Footer text cannot exceed 500 characters")
    private String footerText;

    @JsonAlias("show_logo")
    private Boolean showLogo;
    @JsonAlias("show_tin")
    private Boolean showTin;
    @JsonAlias("show_cashier")
    private Boolean showCashier;
    @JsonAlias("show_exchange_rate")
    private Boolean showExchangeRate;
    @JsonAlias("show_transaction_reference")
    private Boolean showTransactionReference;

    @JsonAlias({"paper_size", "print_paper_size"})
    private InvoicePaperSize paperSize;

    @JsonAlias("paper_type")
    private InvoicePaperSize paperType;

    @JsonAlias("print_copies")
    @Min(value = 1, message = "Print copies must be at least 1")
    private Integer printCopies;

    @JsonAlias("invoice_prefix")
    @Size(max = 20, message = "Invoice prefix cannot exceed 20 characters")
    private String invoicePrefix;

    @JsonAlias("next_invoice_number")
    @Positive(message = "Next invoice number must be positive")
    private Long nextInvoiceNumber;

    @JsonAlias("reset_number_daily")
    private Boolean resetNumberDaily;
    @JsonAlias("is_active")
    private Boolean isActive;
}
