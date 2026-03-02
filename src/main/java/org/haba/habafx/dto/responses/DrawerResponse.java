package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class DrawerResponse {
    private Integer id;
    private String code;
    private String name;
    private String location;
    private String description;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
