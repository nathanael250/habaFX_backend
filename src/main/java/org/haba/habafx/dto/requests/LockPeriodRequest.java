package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LockPeriodRequest {
    @NotBlank(message = "Period is required")
    private String period; // Format: YYYY-MM
}


