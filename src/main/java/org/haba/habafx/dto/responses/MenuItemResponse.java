package org.haba.habafx.dto.responses;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class MenuItemResponse {

    private Integer id;
    private String title;
    private String route;
    private String module;
    private Integer parentId;
    private Boolean isReport;
    private String permissionCode;
    private String icon;
    private Integer orderIndex;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<MenuItemResponse> children = new ArrayList<>();
}








