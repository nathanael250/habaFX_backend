package org.haba.habafx.dto.requests;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.haba.habafx.enums.CurrencyStatus;

@Data
public class UpdateCurrencyRequest {
    @Size(min = 3, max = 3, message = "Currency code must be 3 characters")
    private String code;

    private String name;

    private Boolean isLocal;

    @Min(value = 0, message = "Decimals must be zero or greater")
    private Integer decimals;

    private CurrencyStatus status;

    @JsonAlias("is_active")
    private Boolean isActive;
}
