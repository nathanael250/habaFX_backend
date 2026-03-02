package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferDrawerRequest {
    @NotNull(message = "Source drawer ID is required")
    private Integer fromDrawerId;

    private Integer toDrawerId;  // Null if transferring to vault

    private Boolean toVault = false;  // True if transferring to vault

    @NotNull(message = "Currency ID is required")
    private Integer currencyId;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private BigDecimal amount;

    private String note;  // Optional note explaining transfer
}
