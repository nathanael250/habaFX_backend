package org.haba.habafx.controllers;

import jakarta.validation.Valid;
import org.haba.habafx.dto.requests.StartDayClosingRequest;
import org.haba.habafx.dto.responses.ApiResponse;
import org.haba.habafx.dto.responses.DayCloseResponse;
import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.CashDrawerCurrency;
import org.haba.habafx.entities.DayClose;
import org.haba.habafx.enums.DayCloseStatus;
import org.haba.habafx.enums.DrawerStatus;
import org.haba.habafx.repositories.CashDrawerCurrencyRepository;
import org.haba.habafx.repositories.CashDrawerRepository;
import org.haba.habafx.repositories.DayCloseRepository;
import org.haba.habafx.services.DayCloseService;
import org.haba.habafx.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/day-management")
public class DayManagementController {

    private final DayCloseRepository dayCloseRepository;
    private final CashDrawerRepository cashDrawerRepository;
    private final CashDrawerCurrencyRepository cashDrawerCurrencyRepository;
    private final DayCloseService dayCloseService;

    @Autowired
    public DayManagementController(DayCloseRepository dayCloseRepository,
                                   CashDrawerRepository cashDrawerRepository,
                                   CashDrawerCurrencyRepository cashDrawerCurrencyRepository,
                                   DayCloseService dayCloseService) {
        this.dayCloseRepository = dayCloseRepository;
        this.cashDrawerRepository = cashDrawerRepository;
        this.cashDrawerCurrencyRepository = cashDrawerCurrencyRepository;
        this.dayCloseService = dayCloseService;
    }

    /**
     * Get the status of the current day (today).
     * Returns whether the day is open, closed, or locked.
     * Includes information about who opened the day and opening balances.
     */
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDayStatus() {
        LocalDate today = LocalDate.now();
        
        Map<String, Object> status = new HashMap<>();
        status.put("date", today.toString());
        
        // Check if any drawers are open for today
        List<CashDrawer> openDrawers = cashDrawerRepository.findByStatus(DrawerStatus.OPEN).stream()
                .filter(d -> d.getOpenedAt() != null && d.getOpenedAt().toLocalDate().equals(today))
                .collect(Collectors.toList());
        
        // Get day closing status
        DayClose dayClose = dayCloseRepository.findByCloseDate(today).orElse(null);
        
        if (openDrawers.isEmpty() && dayClose == null) {
            // Day is not open - no drawers opened and no closing record
            status.put("status", "NOT_OPEN");
            status.put("message", "Day is not open. No drawers have been opened today.");
            status.put("canStartClosing", false);
            status.put("canAddCounts", false);
            status.put("canComplete", false);
            status.put("canLock", false);
            status.put("openedAt", null);
            status.put("openedBy", null);
            status.put("openingBalance", BigDecimal.ZERO);
        } else if (!openDrawers.isEmpty()) {
            // Day is open - drawers are open
            status.put("status", "OPEN");
            status.put("message", "Day is open. Drawers are active.");
            status.put("canStartClosing", true);
            status.put("canAddCounts", false);
            status.put("canComplete", false);
            status.put("canLock", false);
            
            // Find the earliest opened drawer (first drawer opened today)
            CashDrawer firstDrawer = openDrawers.stream()
                    .min((d1, d2) -> {
                        LocalDateTime t1 = d1.getOpenedAt() != null ? d1.getOpenedAt() : LocalDateTime.MAX;
                        LocalDateTime t2 = d2.getOpenedAt() != null ? d2.getOpenedAt() : LocalDateTime.MAX;
                        return t1.compareTo(t2);
                    })
                    .orElse(null);
            
            if (firstDrawer != null) {
                status.put("openedAt", firstDrawer.getOpenedAt());
                status.put("openedBy", firstDrawer.getUser().getName());
                status.put("openedById", firstDrawer.getUser().getId());
            } else {
                status.put("openedAt", null);
                status.put("openedBy", null);
                status.put("openedById", null);
            }
            
            // Calculate total opening balance from all open drawers
            BigDecimal totalOpeningBalance = BigDecimal.ZERO;
            for (CashDrawer drawer : openDrawers) {
                List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
                BigDecimal drawerOpening = currencies.stream()
                        .map(CashDrawerCurrency::getOpeningBalance)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalOpeningBalance = totalOpeningBalance.add(drawerOpening);
            }
            status.put("openingBalance", totalOpeningBalance);
            status.put("openDrawersCount", openDrawers.size());
            
            // If day closing also exists, include that info
            if (dayClose != null) {
                status.put("dayCloseId", dayClose.getId());
                status.put("dayCloseStatus", dayClose.getStatus().toString());
            }
        } else if (dayClose != null) {
            // Day closing exists but no open drawers - day is closed
            status.put("status", dayClose.getStatus().toString());
            status.put("dayCloseId", dayClose.getId());
            status.put("closedBy", dayClose.getClosedBy().getName());
            status.put("closedAt", dayClose.getClosedAt());
            status.put("totalTransactions", dayClose.getTotalTransactions());
            status.put("totalBuyAmount", dayClose.getTotalBuyAmount());
            status.put("totalSellAmount", dayClose.getTotalSellAmount());
            status.put("totalProfit", dayClose.getTotalProfit());
            status.put("totalCashExpected", dayClose.getTotalCashExpected());
            status.put("totalCashActual", dayClose.getTotalCashActual());
            status.put("totalVariance", dayClose.getTotalVariance());
            
            // Determine what actions are allowed based on status
            DayCloseStatus closeStatus = dayClose.getStatus();
            status.put("canStartClosing", false);
            status.put("canAddCounts", closeStatus == DayCloseStatus.OPEN);
            status.put("canComplete", closeStatus == DayCloseStatus.OPEN);
            status.put("canLock", closeStatus == DayCloseStatus.CLOSED);
            
            if (closeStatus == DayCloseStatus.OPEN) {
                status.put("message", "Day closing is in progress. Add drawer and currency counts.");
            } else if (closeStatus == DayCloseStatus.CLOSED) {
                status.put("message", "Day closing is completed. Can be locked to prevent changes.");
            } else if (closeStatus == DayCloseStatus.LOCKED) {
                status.put("message", "Day closing is locked. No changes allowed.");
            }
            
            // Try to get opening info from closed drawers
            List<CashDrawer> todayDrawers = cashDrawerRepository.findAll().stream()
                    .filter(d -> d.getOpenedAt() != null && d.getOpenedAt().toLocalDate().equals(today))
                    .collect(Collectors.toList());
            
            if (!todayDrawers.isEmpty()) {
                CashDrawer firstDrawer = todayDrawers.stream()
                        .min((d1, d2) -> {
                            LocalDateTime t1 = d1.getOpenedAt() != null ? d1.getOpenedAt() : LocalDateTime.MAX;
                            LocalDateTime t2 = d2.getOpenedAt() != null ? d2.getOpenedAt() : LocalDateTime.MAX;
                            return t1.compareTo(t2);
                        })
                        .orElse(null);
                
                if (firstDrawer != null) {
                    status.put("openedAt", firstDrawer.getOpenedAt());
                    status.put("openedBy", firstDrawer.getUser().getName());
                    
                    // Calculate opening balance from all drawers opened today
                    BigDecimal totalOpeningBalance = BigDecimal.ZERO;
                    for (CashDrawer drawer : todayDrawers) {
                        List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
                        BigDecimal drawerOpening = currencies.stream()
                                .map(CashDrawerCurrency::getOpeningBalance)
                                .reduce(BigDecimal.ZERO, BigDecimal::add);
                        totalOpeningBalance = totalOpeningBalance.add(drawerOpening);
                    }
                    status.put("openingBalance", totalOpeningBalance);
                }
            }
        }
        
        return ResponseEntity.ok(ApiResponse.success(status));
    }

    /**
     * Check if the day is open (simplified endpoint).
     * Returns basic information about day opening status.
     */
    @GetMapping("/open")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDayOpenStatus() {
        LocalDate today = LocalDate.now();
        
        Map<String, Object> response = new HashMap<>();
        response.put("date", today.toString());
        
        // Check if any drawers are open for today
        List<CashDrawer> openDrawers = cashDrawerRepository.findByStatus(DrawerStatus.OPEN).stream()
                .filter(d -> d.getOpenedAt() != null && d.getOpenedAt().toLocalDate().equals(today))
                .collect(Collectors.toList());
        
        if (openDrawers.isEmpty()) {
            // Day is not open
            response.put("isOpen", false);
            response.put("message", "Day is not open. No drawers have been opened today.");
            response.put("openedAt", null);
            response.put("openedBy", null);
            response.put("openingBalance", BigDecimal.ZERO);
        } else {
            // Day is open
            response.put("isOpen", true);
            response.put("message", "Day is already open.");
            
            // Find the earliest opened drawer
            CashDrawer firstDrawer = openDrawers.stream()
                    .min((d1, d2) -> {
                        LocalDateTime t1 = d1.getOpenedAt() != null ? d1.getOpenedAt() : LocalDateTime.MAX;
                        LocalDateTime t2 = d2.getOpenedAt() != null ? d2.getOpenedAt() : LocalDateTime.MAX;
                        return t1.compareTo(t2);
                    })
                    .orElse(null);
            
            if (firstDrawer != null) {
                response.put("openedAt", firstDrawer.getOpenedAt());
                response.put("openedBy", firstDrawer.getUser().getName());
                response.put("openedById", firstDrawer.getUser().getId());
            } else {
                response.put("openedAt", null);
                response.put("openedBy", null);
                response.put("openedById", null);
            }
            
            // Calculate total opening balance from all open drawers
            BigDecimal totalOpeningBalance = BigDecimal.ZERO;
            for (CashDrawer drawer : openDrawers) {
                List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
                BigDecimal drawerOpening = currencies.stream()
                        .map(CashDrawerCurrency::getOpeningBalance)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                totalOpeningBalance = totalOpeningBalance.add(drawerOpening);
            }
            response.put("openingBalance", totalOpeningBalance);
            response.put("openDrawersCount", openDrawers.size());
        }
        
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    /**
     * Get the status of a specific date.
     */
    @GetMapping("/status/{date}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDayStatusByDate(
            @PathVariable String date) {
        LocalDate targetDate = LocalDate.parse(date);
        
        Map<String, Object> status = new HashMap<>();
        status.put("date", targetDate.toString());
        
        DayClose dayClose = dayCloseRepository.findByCloseDate(targetDate).orElse(null);
        
        if (dayClose == null) {
            status.put("status", "OPEN");
            status.put("message", "Day is open. No closing process has been started.");
            status.put("canStartClosing", true);
        } else {
            status.put("status", dayClose.getStatus().toString());
            status.put("dayCloseId", dayClose.getId());
            status.put("closedBy", dayClose.getClosedBy().getName());
            status.put("closedAt", dayClose.getClosedAt());
            status.put("totalTransactions", dayClose.getTotalTransactions());
            status.put("totalBuyAmount", dayClose.getTotalBuyAmount());
            status.put("totalSellAmount", dayClose.getTotalSellAmount());
            status.put("totalProfit", dayClose.getTotalProfit());
            status.put("canStartClosing", false);
        }
        
        return ResponseEntity.ok(ApiResponse.success(status));
    }

    /**
     * Start day closing process (convenience endpoint).
     * Delegates to DayCloseService.startDayClosing.
     * If closeDate is not provided, defaults to today's date.
     */
    @PostMapping("/close")
    public ResponseEntity<ApiResponse<DayCloseResponse>> startDayClosing(
            @RequestBody(required = false) StartDayClosingRequest request) {
        Integer closedById = SecurityUtils.getCurrentUserId();
        if (closedById == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponse.error("User not authenticated"));
        }
        
        // If request is null or closeDate is null, default to today
        if (request == null || request.getCloseDate() == null) {
            request = new StartDayClosingRequest();
            request.setCloseDate(LocalDate.now());
        }
        
        DayCloseResponse response = dayCloseService.startDayClosing(request, closedById);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Day closing started successfully", response));
    }
}

