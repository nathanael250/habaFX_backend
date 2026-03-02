package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.ManualJournalEntryRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.GeneralLedgerSummaryResponse;
import org.haba.habafx.dto.responses.JournalEntryResponse;
import org.haba.habafx.services.JournalEntryService;
import org.haba.habafx.services.PermissionCheckService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/journal-entries")
public class JournalEntryController {

    private final JournalEntryService journalEntryService;
    private final PermissionCheckService permissionCheckService;

    @Autowired
    public JournalEntryController(JournalEntryService journalEntryService,
                                  PermissionCheckService permissionCheckService) {
        this.journalEntryService = journalEntryService;
        this.permissionCheckService = permissionCheckService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JournalEntryResponse>>> getAllJournalEntries() {
        permissionCheckService.checkPermission("finance:journal:view");
        List<JournalEntryResponse> entries = journalEntryService.getAllJournalEntries();
        return ResponseEntity.ok(ApiResponse.success(entries));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<JournalEntryResponse>> getJournalEntryById(@PathVariable Integer id) {
        permissionCheckService.checkPermission("finance:journal:view");
        JournalEntryResponse response = journalEntryService.getJournalEntryById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/period/{period}")
    public ResponseEntity<ApiResponse<List<JournalEntryResponse>>> getJournalEntriesByPeriod(
            @PathVariable String period) {
        permissionCheckService.checkPermission("finance:journal:view");
        List<JournalEntryResponse> entries = journalEntryService.getJournalEntriesByPeriod(period);
        return ResponseEntity.ok(ApiResponse.success(entries));
    }

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<GeneralLedgerSummaryResponse>> getGeneralLedgerSummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        permissionCheckService.checkPermission("finance:general-ledger:view");
        GeneralLedgerSummaryResponse summary = journalEntryService.getGeneralLedgerSummary(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<JournalEntryResponse>> createManualJournalEntry(
            @Valid @RequestBody ManualJournalEntryRequest request) {
        permissionCheckService.checkPermission("finance:journal:create");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        JournalEntryResponse response = journalEntryService.createManualJournalEntry(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Journal entry created successfully", response));
    }

    @PostMapping("/manual")
    public ResponseEntity<ApiResponse<JournalEntryResponse>> createManualJournalEntryWithPath(
            @Valid @RequestBody ManualJournalEntryRequest request) {
        permissionCheckService.checkPermission("finance:journal:create");
        Integer userId = SecurityUtils.getCurrentUserId();
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        JournalEntryResponse response = journalEntryService.createManualJournalEntry(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Journal entry created successfully", response));
    }
}
