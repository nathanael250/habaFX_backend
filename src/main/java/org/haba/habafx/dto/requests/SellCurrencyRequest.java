package org.haba.habafx.dto.requests;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.haba.habafx.enums.IdType;
import org.haba.habafx.validation.ValidClientInfo;

import java.math.BigDecimal;

@Data
@ValidClientInfo
public class SellCurrencyRequest {
    // Option 1: Use existing client (provide clientId)
    private Integer clientId;

    // Option 2: Create new client (provide client information)
    @Valid
    private ClientInfo clientInfo;

    @NotNull(message = "Traded currency ID is required")
    private Integer tradedCurrencyId;

    @NotNull(message = "Local currency ID is required")
    private Integer localCurrencyId;

    @NotNull(message = "Amount traded is required")
    @Positive(message = "Amount traded must be positive")
    private BigDecimal amountTraded;

    // Payment information (optional - defaults to full payment)
    private BigDecimal paidAmount; // If null, defaults to full localAmount

    private java.time.LocalDate dueDate; // Optional - calculated from client's payment terms if not provided

    // Nested class for client information
    @Data
    public static class ClientInfo {
        @NotNull(message = "Full name is required when creating new client")
        private String fullName;

        @NotNull(message = "ID type is required when creating new client")
        private IdType idType;

        @NotNull(message = "ID number is required when creating new client")
        private String idNumber;

        private String phone;
        private String nationality;
    }
}


