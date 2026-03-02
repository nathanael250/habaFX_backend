package org.haba.habafx.dto.requests;

import lombok.Data;
import org.haba.habafx.enums.IdType;

import java.math.BigDecimal;

@Data
public class UpdateClientRequest {
    private String fullName;
    private IdType idType;
    private String idNumber;
    private String phone;
    private String nationality;
    private Boolean creditAllowed;
    private BigDecimal creditLimit;
    private Integer paymentTermsDays;
}




