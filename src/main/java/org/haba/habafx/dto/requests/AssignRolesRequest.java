package org.haba.habafx.dto.requests;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class AssignRolesRequest {
    @NotEmpty(message = "At least one role ID is required")
    private List<Integer> roleIds;
}
