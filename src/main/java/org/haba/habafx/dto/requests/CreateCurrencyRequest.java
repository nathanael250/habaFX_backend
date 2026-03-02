package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.haba.habafx.enums.CurrencyStatus;

@Data
public class CreateCurrencyRequest {
    @NotBlank(message = "Currency code is required")
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    private String code;

    @NotBlank(message = "Currency name is required")
    private String name;

    @NotNull(message = "Is local flag is required")
    private Boolean isLocal;

    @NotNull(message = "Decimals is required")
    private Integer decimals = 2;

    private CurrencyStatus status = CurrencyStatus.ACTIVE;
}


