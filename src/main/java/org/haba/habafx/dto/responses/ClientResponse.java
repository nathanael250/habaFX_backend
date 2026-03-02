package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.IdType;

import java.time.LocalDateTime;

@Data
public class ClientResponse {
    private Integer id;
    private String fullName;
    private IdType idType;
    private String idNumber;
    private String phone;
    private String nationality;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


