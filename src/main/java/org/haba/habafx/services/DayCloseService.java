package org.haba.habafx.services;

import org.haba.habafx.dto.requests.AddCurrencyCountRequest;
import org.haba.habafx.dto.requests.AddDrawerCountRequest;
import org.haba.habafx.dto.requests.CompleteDayClosingRequest;
import org.haba.habafx.dto.requests.StartDayClosingRequest;
import org.haba.habafx.dto.responses.DayCloseResponse;
import org.haba.habafx.dto.responses.DayCloseDrawerResponse;
import org.haba.habafx.dto.responses.DayCurrencyInventoryResponse;
import org.haba.habafx.entities.*;
import org.haba.habafx.enums.DayCloseStatus;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.*;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class DayCloseService {
    private final DayCloseRepository dayCloseRepository;
    private final DayCurrencyInventoryRepository dayCurrencyInventoryRepository;
    private final DayCloseDrawerRepository dayCloseDrawerRepository;
    private final FxTransactionRepository fxTransactionRepository;
    private final CashDrawerRepository cashDrawerRepository;
    private final CashDrawerCurrencyRepository cashDrawerCurrencyRepository;
    private final CashMovementRepository cashMovementRepository;
    private final CurrencyRepository currencyRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public DayCloseService(DayCloseRepository dayCloseRepository,
                          DayCurrencyInventoryRepository dayCurrencyInventoryRepository,
                          DayCloseDrawerRepository dayCloseDrawerRepository,
                          FxTransactionRepository fxTransactionRepository,
                          CashDrawerRepository cashDrawerRepository,
                          CashDrawerCurrencyRepository cashDrawerCurrencyRepository,
                          CashMovementRepository cashMovementRepository,
                          CurrencyRepository currencyRepository,
                          UserRepository userRepository,
                          ModelMapper modelMapper) {
        this.dayCloseRepository = dayCloseRepository;
        this.dayCurrencyInventoryRepository = dayCurrencyInventoryRepository;
        this.dayCloseDrawerRepository = dayCloseDrawerRepository;
        this.fxTransactionRepository = fxTransactionRepository;
        this.cashDrawerRepository = cashDrawerRepository;
        this.cashDrawerCurrencyRepository = cashDrawerCurrencyRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.currencyRepository = currencyRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    public DayCloseResponse startDayClosing(StartDayClosingRequest request, Integer closedById) {
        // Default to today if closeDate is not provided
        LocalDate closeDate = request.getCloseDate() != null ? request.getCloseDate() : LocalDate.now();

        // Check if day closing already exists
        if (dayCloseRepository.findByCloseDate(closeDate).isPresent()) {
            throw new ValidationException("Day closing for date " + closeDate + " already exists");
        }

        User closedBy = userRepository.findById(closedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", closedById));

        // Calculate totals from transactions
        LocalDateTime startOfDay = closeDate.atStartOfDay();
        LocalDateTime endOfDay = closeDate.atTime(LocalTime.MAX);
        List<FxTransaction> transactions = fxTransactionRepository.findByDateRange(startOfDay, endOfDay);

        int totalTransactions = transactions.size();
        BigDecimal totalBuyAmount = transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.BUY)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalSellAmount = transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.SELL)
                .map(FxTransaction::getLocalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalProfit = totalSellAmount.subtract(totalBuyAmount);

        // Get all open drawers for the day
        List<CashDrawer> openDrawers = cashDrawerRepository.findAll().stream()
                .filter(d -> d.getStatus() == org.haba.habafx.enums.DrawerStatus.OPEN)
                .filter(d -> d.getOpenedAt() != null && d.getOpenedAt().toLocalDate().equals(closeDate))
                .collect(Collectors.toList());

        // Validation: Day cannot be closed if any drawer is still open
        if (!openDrawers.isEmpty()) {
            List<String> openDrawerUsers = openDrawers.stream()
                    .map(d -> d.getUser().getName())
                    .collect(Collectors.toList());
            throw new ValidationException(
                String.format("Cannot close day: %d drawer(s) are still open. Please close all drawers first. Open drawers: %s",
                    openDrawers.size(), String.join(", ", openDrawerUsers)));
        }

        // Get all drawers for the day (including closed ones) for reporting
        List<CashDrawer> allDayDrawers = cashDrawerRepository.findAll().stream()
                .filter(d -> d.getOpenedAt() != null && d.getOpenedAt().toLocalDate().equals(closeDate))
                .collect(Collectors.toList());

        BigDecimal totalCashExpected = allDayDrawers.stream()
                .map(this::calculateDrawerBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        DayClose dayClose = new DayClose();
        dayClose.setCloseDate(closeDate);
        dayClose.setClosedBy(closedBy);
        dayClose.setStatus(DayCloseStatus.OPEN);
        dayClose.setTotalTransactions(totalTransactions);
        dayClose.setTotalBuyAmount(totalBuyAmount);
        dayClose.setTotalSellAmount(totalSellAmount);
        dayClose.setTotalProfit(totalProfit);
        dayClose.setTotalCashExpected(totalCashExpected);
        dayClose.setTotalCashActual(BigDecimal.ZERO);

        dayClose = dayCloseRepository.save(dayClose);

        // Create currency inventory entries for all currencies
        List<Currency> currencies = currencyRepository.findAll();
        for (Currency currency : currencies) {
            DayCurrencyInventory inventory = createCurrencyInventory(dayClose, currency, closeDate);
            dayClose.getCurrencyInventories().add(inventory);
        }

        // Create drawer entries for all drawers opened on this day (should all be closed by now)
        for (CashDrawer drawer : allDayDrawers) {
            DayCloseDrawer dayCloseDrawer = createDrawerEntry(dayClose, drawer);
            dayClose.getDrawers().add(dayCloseDrawer);
        }

        dayClose = dayCloseRepository.save(dayClose);

        return mapToResponse(dayClose);
    }

    private DayCurrencyInventory createCurrencyInventory(DayClose dayClose, Currency currency, LocalDate closeDate) {
        // Get opening balance (from previous day closing or zero)
        BigDecimal openingBalance = getOpeningBalanceForCurrency(currency, closeDate);

        // Calculate bought and sold for the day
        LocalDateTime startOfDay = closeDate.atStartOfDay();
        LocalDateTime endOfDay = closeDate.atTime(LocalTime.MAX);
        List<FxTransaction> transactions = fxTransactionRepository.findByDateRange(startOfDay, endOfDay);

        BigDecimal bought = transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.BUY)
                .filter(t -> t.getTradedCurrency().equals(currency))
                .map(FxTransaction::getAmountTraded)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal sold = transactions.stream()
                .filter(t -> t.getSide() == org.haba.habafx.enums.TransactionSide.SELL)
                .filter(t -> t.getTradedCurrency().equals(currency))
                .map(FxTransaction::getAmountTraded)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal systemClosing = openingBalance.add(bought).subtract(sold);

        DayCurrencyInventory inventory = new DayCurrencyInventory();
        inventory.setDayClose(dayClose);
        inventory.setCurrency(currency);
        inventory.setOpeningBalance(openingBalance);
        inventory.setBought(bought);
        inventory.setSold(sold);
        inventory.setSystemClosing(systemClosing);

        return dayCurrencyInventoryRepository.save(inventory);
    }

    private BigDecimal getOpeningBalanceForCurrency(Currency currency, LocalDate closeDate) {
        LocalDate previousDate = closeDate.minusDays(1);
        return dayCloseRepository.findLastClosedDayBefore(previousDate)
                .flatMap(dayClose -> dayCurrencyInventoryRepository.findByDayCloseAndCurrency(dayClose, currency))
                .map(DayCurrencyInventory::getActualClosing)
                .orElse(BigDecimal.ZERO);
    }

    private DayCloseDrawer createDrawerEntry(DayClose dayClose, CashDrawer drawer) {
        DayCloseDrawer dayCloseDrawer = new DayCloseDrawer();
        dayCloseDrawer.setDayClose(dayClose);
        dayCloseDrawer.setDrawer(drawer);
        
        // Calculate total opening balance from all currencies in drawer
        BigDecimal totalOpeningBalance = calculateTotalOpeningBalance(drawer);
        dayCloseDrawer.setOpeningBalance(totalOpeningBalance);
        dayCloseDrawer.setSystemBalance(calculateDrawerBalance(drawer));

        return dayCloseDrawerRepository.save(dayCloseDrawer);
    }

    private BigDecimal calculateTotalOpeningBalance(CashDrawer drawer) {
        List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        return currencies.stream()
                .map(CashDrawerCurrency::getOpeningBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateDrawerBalance(CashDrawer drawer) {
        List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        
        // If drawer is closed, sum all closing balances
        if (drawer.getStatus() == org.haba.habafx.enums.DrawerStatus.CLOSED) {
            return currencies.stream()
                    .map(cdc -> cdc.getClosingBalance() != null ? cdc.getClosingBalance() : cdc.getCurrentBalance())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        // For open drawers, sum current balances from all currencies
        return currencies.stream()
                .map(CashDrawerCurrency::getCurrentBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public DayCloseResponse addDrawerCount(Integer dayCloseId, AddDrawerCountRequest request) {
        DayClose dayClose = dayCloseRepository.findById(dayCloseId)
                .orElseThrow(() -> new ResourceNotFoundException("DayClose", dayCloseId));

        if (dayClose.getStatus() != DayCloseStatus.OPEN) {
            throw new ValidationException("Day closing is not in OPEN status");
        }

        CashDrawer drawer = cashDrawerRepository.findById(request.getDrawerId())
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", request.getDrawerId()));

        DayCloseDrawer dayCloseDrawer = dayCloseDrawerRepository.findByDayCloseAndDrawer(dayClose, drawer)
                .orElseThrow(() -> new ResourceNotFoundException("DayCloseDrawer not found"));

        dayCloseDrawer.setPhysicalCount(request.getPhysicalCount());
        dayCloseDrawer.setNotes(request.getNotes());

        // Calculate variance
        BigDecimal variance = request.getPhysicalCount().subtract(dayCloseDrawer.getSystemBalance());
        dayCloseDrawer.setVariance(variance);

        dayCloseDrawerRepository.save(dayCloseDrawer);

        // Update total cash actual
        updateTotalCashActual(dayClose);

        return mapToResponse(dayClose);
    }

    public DayCloseResponse addCurrencyCount(Integer dayCloseId, AddCurrencyCountRequest request) {
        DayClose dayClose = dayCloseRepository.findById(dayCloseId)
                .orElseThrow(() -> new ResourceNotFoundException("DayClose", dayCloseId));

        if (dayClose.getStatus() != DayCloseStatus.OPEN) {
            throw new ValidationException("Day closing is not in OPEN status");
        }

        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        DayCurrencyInventory inventory = dayCurrencyInventoryRepository.findByDayCloseAndCurrency(dayClose, currency)
                .orElseThrow(() -> new ResourceNotFoundException("DayCurrencyInventory not found"));

        inventory.setActualClosing(request.getActualClosing());
        inventory.setNotes(request.getNotes());

        // Calculate variance
        BigDecimal variance = request.getActualClosing().subtract(inventory.getSystemClosing());
        inventory.setVariance(variance);

        dayCurrencyInventoryRepository.save(inventory);

        return mapToResponse(dayClose);
    }

    public DayCloseResponse completeDayClosing(Integer dayCloseId, CompleteDayClosingRequest request) {
        DayClose dayClose = dayCloseRepository.findById(dayCloseId)
                .orElseThrow(() -> new ResourceNotFoundException("DayClose", dayCloseId));

        if (dayClose.getStatus() != DayCloseStatus.OPEN) {
            throw new ValidationException("Day closing is not in OPEN status");
        }

        // Validate all drawers have been counted
        List<DayCloseDrawer> drawers = dayCloseDrawerRepository.findByDayClose(dayClose);
        for (DayCloseDrawer drawer : drawers) {
            if (drawer.getPhysicalCount() == null) {
                throw new ValidationException("All drawers must be counted before completing day closing");
            }
        }

        // Validate all currencies have been counted (optional - can be done later)
        // For now, we'll allow completion even if currencies aren't counted

        dayClose.setStatus(DayCloseStatus.CLOSED);
        dayClose.setNotes(request.getNotes());
        dayClose.setClosedAt(LocalDateTime.now());

        // Calculate total variance
        BigDecimal totalVariance = dayClose.getTotalCashActual().subtract(dayClose.getTotalCashExpected());
        dayClose.setTotalVariance(totalVariance);

        dayClose = dayCloseRepository.save(dayClose);

        return mapToResponse(dayClose);
    }

    public DayCloseResponse lockDayClosing(Integer dayCloseId) {
        DayClose dayClose = dayCloseRepository.findById(dayCloseId)
                .orElseThrow(() -> new ResourceNotFoundException("DayClose", dayCloseId));

        if (dayClose.getStatus() != DayCloseStatus.CLOSED) {
            throw new ValidationException("Day closing must be CLOSED before it can be LOCKED");
        }

        dayClose.setStatus(DayCloseStatus.LOCKED);
        dayClose = dayCloseRepository.save(dayClose);

        return mapToResponse(dayClose);
    }

    private void updateTotalCashActual(DayClose dayClose) {
        List<DayCloseDrawer> drawers = dayCloseDrawerRepository.findByDayClose(dayClose);
        BigDecimal totalCashActual = drawers.stream()
                .filter(d -> d.getPhysicalCount() != null)
                .map(DayCloseDrawer::getPhysicalCount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        dayClose.setTotalCashActual(totalCashActual);
        dayCloseRepository.save(dayClose);
    }

    public DayCloseResponse getDayCloseById(Integer id) {
        DayClose dayClose = dayCloseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DayClose", id));
        return mapToResponse(dayClose);
    }

    public DayCloseResponse getDayCloseByDate(LocalDate date) {
        DayClose dayClose = dayCloseRepository.findByCloseDate(date)
                .orElseThrow(() -> new ResourceNotFoundException("DayClose for date: " + date));
        return mapToResponse(dayClose);
    }

    public List<DayCloseResponse> getDayClosesByDateRange(LocalDate startDate, LocalDate endDate) {
        return dayCloseRepository.findByCloseDateBetween(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private DayCloseResponse mapToResponse(DayClose dayClose) {
        DayCloseResponse response = modelMapper.map(dayClose, DayCloseResponse.class);
        response.setClosedById(dayClose.getClosedBy().getId());
        response.setClosedByName(dayClose.getClosedBy().getName());

        // Map currency inventories
        List<DayCurrencyInventoryResponse> inventoryResponses = dayCurrencyInventoryRepository
                .findByDayClose(dayClose).stream()
                .map(this::mapInventoryToResponse)
                .collect(Collectors.toList());
        response.setCurrencyInventories(inventoryResponses);

        // Map drawers
        List<DayCloseDrawerResponse> drawerResponses = dayCloseDrawerRepository
                .findByDayClose(dayClose).stream()
                .map(this::mapDrawerToResponse)
                .collect(Collectors.toList());
        response.setDrawers(drawerResponses);

        return response;
    }

    private DayCurrencyInventoryResponse mapInventoryToResponse(DayCurrencyInventory inventory) {
        DayCurrencyInventoryResponse response = modelMapper.map(inventory, DayCurrencyInventoryResponse.class);
        response.setCurrencyId(inventory.getCurrency().getId());
        response.setCurrencyCode(inventory.getCurrency().getCode());
        response.setCurrencyName(inventory.getCurrency().getName());
        return response;
    }

    private DayCloseDrawerResponse mapDrawerToResponse(DayCloseDrawer dayCloseDrawer) {
        DayCloseDrawerResponse response = modelMapper.map(dayCloseDrawer, DayCloseDrawerResponse.class);
        CashDrawer drawer = dayCloseDrawer.getDrawer();
        response.setDrawerId(drawer.getId());
        response.setUserId(drawer.getUser().getId());
        response.setUserName(drawer.getUser().getName());
        
        // For multi-currency drawers, use the first currency or null if no currencies
        List<CashDrawerCurrency> currencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        if (!currencies.isEmpty()) {
            Currency firstCurrency = currencies.get(0).getCurrency();
            response.setCurrencyId(firstCurrency.getId());
            response.setCurrencyCode(firstCurrency.getCode());
        } else {
            // No currencies - set to null (may need to handle this case differently)
            response.setCurrencyId(null);
            response.setCurrencyCode("MULTI");
        }
        return response;
    }
}

