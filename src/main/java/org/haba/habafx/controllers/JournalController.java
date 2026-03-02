package org.haba.habafx.controllers;

import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.JournalResponse;
import org.haba.habafx.services.JournalService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/journals")
public class JournalController {

    private final JournalService journalService;

    @Autowired
    public JournalController(JournalService journalService) {
        this.journalService = journalService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<JournalResponse>>> getAllJournals() {
        List<JournalResponse> journals = journalService.getAllJournals();
        return ResponseEntity.ok(ApiResponse.success(journals));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<JournalResponse>>> getActiveJournals() {
        List<JournalResponse> journals = journalService.getActiveJournals();
        return ResponseEntity.ok(ApiResponse.success(journals));
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ApiResponse<JournalResponse>> getJournalByCode(@PathVariable String code) {
        JournalResponse journal = journalService.getJournalByCode(code);
        return ResponseEntity.ok(ApiResponse.success(journal));
    }
}

