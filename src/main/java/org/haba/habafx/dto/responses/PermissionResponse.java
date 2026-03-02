package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PermissionResponse {
    private Integer id;
    private String code;
    private String name;
    private String module;
    private String resource;
    private String action;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
