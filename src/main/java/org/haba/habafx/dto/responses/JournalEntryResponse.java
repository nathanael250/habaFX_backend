package org.haba.habafx.dto.responses;

import lombok.Data;
import org.haba.habafx.enums.TransactionStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class JournalEntryResponse {
    private Integer id;
    private Integer journalId;
    private String journalCode;
    private String journalName;
    private String sourceType;
    private Integer sourceId;
    private LocalDate entryDate;
    private String period;
    private TransactionStatus status;
    private Integer createdById;
    private String createdByName;
    private List<JournalLineResponse> journalLines;
    private LocalDateTime createdAt;
}


