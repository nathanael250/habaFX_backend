package org.haba.habafx.controllers;

import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.report.*;
import org.haba.habafx.services.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

    private final ReportService reportService;

    @Autowired
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/daily-transactions")
    public ResponseEntity<ApiResponse<DailyTransactionReport>> getDailyTransactionReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailyTransactionReport report = reportService.getDailyTransactionReport(date);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/cash-drawer/{drawerId}")
    public ResponseEntity<ApiResponse<CashDrawerReport>> getCashDrawerReport(@PathVariable Integer drawerId) {
        CashDrawerReport report = reportService.getCashDrawerReport(drawerId);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/profit-loss")
    public ResponseEntity<ApiResponse<ProfitLossReport>> getProfitLossReport(@RequestParam String period) {
        ProfitLossReport report = reportService.getProfitLossReport(period);
        return ResponseEntity.ok(ApiResponse.success(report));
    }

    @GetMapping("/trial-balance")
    public ResponseEntity<ApiResponse<TrialBalanceReport>> getTrialBalanceReport(@RequestParam String period) {
        TrialBalanceReport report = reportService.getTrialBalanceReport(period);
        return ResponseEntity.ok(ApiResponse.success(report));
    }
}


