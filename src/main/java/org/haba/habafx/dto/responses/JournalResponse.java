package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JournalResponse {
    private Integer id;
    private String name;
    private String code;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

