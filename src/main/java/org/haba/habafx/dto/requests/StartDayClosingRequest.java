package org.haba.habafx.dto.requests;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StartDayClosingRequest {
    // Optional: defaults to today if not provided
    private LocalDate closeDate;
}

