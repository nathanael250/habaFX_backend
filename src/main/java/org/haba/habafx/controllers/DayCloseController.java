package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.AddCurrencyCountRequest;
import org.haba.habafx.dto.requests.AddDrawerCountRequest;
import org.haba.habafx.dto.requests.CompleteDayClosingRequest;
import org.haba.habafx.dto.requests.StartDayClosingRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.DayCloseResponse;
import org.haba.habafx.services.DayCloseService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/day-closings")
public class DayCloseController {

    private final DayCloseService dayCloseService;

    @Autowired
    public DayCloseController(DayCloseService dayCloseService) {
        this.dayCloseService = dayCloseService;
    }

    @PostMapping("/start")
    public ResponseEntity<ApiResponse<DayCloseResponse>> startDayClosing(
            @Valid @RequestBody StartDayClosingRequest request) {
        Integer closedById = SecurityUtils.getCurrentUserId();
        DayCloseResponse response = dayCloseService.startDayClosing(request, closedById);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Day closing started successfully", response));
    }

    @PostMapping("/{id}/drawer-count")
    public ResponseEntity<ApiResponse<DayCloseResponse>> addDrawerCount(
            @PathVariable Integer id,
            @Valid @RequestBody AddDrawerCountRequest request) {
        DayCloseResponse response = dayCloseService.addDrawerCount(id, request);
        return ResponseEntity.ok(ApiResponse.success("Drawer count added successfully", response));
    }

    @PostMapping("/{id}/currency-count")
    public ResponseEntity<ApiResponse<DayCloseResponse>> addCurrencyCount(
            @PathVariable Integer id,
            @Valid @RequestBody AddCurrencyCountRequest request) {
        DayCloseResponse response = dayCloseService.addCurrencyCount(id, request);
        return ResponseEntity.ok(ApiResponse.success("Currency count added successfully", response));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<DayCloseResponse>> completeDayClosing(
            @PathVariable Integer id,
            @Valid @RequestBody CompleteDayClosingRequest request) {
        DayCloseResponse response = dayCloseService.completeDayClosing(id, request);
        return ResponseEntity.ok(ApiResponse.success("Day closing completed successfully", response));
    }

    @PostMapping("/{id}/lock")
    public ResponseEntity<ApiResponse<DayCloseResponse>> lockDayClosing(@PathVariable Integer id) {
        DayCloseResponse response = dayCloseService.lockDayClosing(id);
        return ResponseEntity.ok(ApiResponse.success("Day closing locked successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DayCloseResponse>> getDayCloseById(@PathVariable Integer id) {
        DayCloseResponse response = dayCloseService.getDayCloseById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponse<DayCloseResponse>> getDayCloseByDate(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DayCloseResponse response = dayCloseService.getDayCloseByDate(date);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/date-range")
    public ResponseEntity<ApiResponse<List<DayCloseResponse>>> getDayClosesByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DayCloseResponse> dayCloses = dayCloseService.getDayClosesByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success(dayCloses));
    }
}

