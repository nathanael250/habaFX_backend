package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AddDrawerCountRequest {
    @NotNull(message = "Drawer ID is required")
    private Integer drawerId;

    @NotNull(message = "Physical count is required")
    @PositiveOrZero(message = "Physical count must be zero or positive")
    private BigDecimal physicalCount;

    private String notes;
}

