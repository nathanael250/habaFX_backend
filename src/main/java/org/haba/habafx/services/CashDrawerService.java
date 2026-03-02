package org.haba.habafx.services;

import org.haba.habafx.dto.requests.AdjustDrawerRequest;
import org.haba.habafx.dto.requests.CloseDrawerRequest;
import org.haba.habafx.dto.requests.OpenCashDrawerRequest;
import org.haba.habafx.dto.requests.TransferDrawerRequest;
import org.haba.habafx.dto.responses.CashDrawerResponse;
import org.haba.habafx.dto.responses.DrawerOpeningSuggestionResponse;
import org.haba.habafx.entities.*;
import org.haba.habafx.enums.DrawerStatus;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.DrawerNotOpenException;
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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class CashDrawerService {

    private final CashDrawerRepository cashDrawerRepository;
    private final CashDrawerCurrencyRepository cashDrawerCurrencyRepository;
    private final CashMovementRepository cashMovementRepository;
    private final CurrencyRepository currencyRepository;
    private final UserRepository userRepository;
    private final VaultBalanceService vaultBalanceService;
    private final DrawerFloatService drawerFloatService;
    private final JournalEntryService journalEntryService;
    private final AccountRepository accountRepository;
    private final CashMovementService cashMovementService;
    private final ModelMapper modelMapper;

    @Autowired
    public CashDrawerService(CashDrawerRepository cashDrawerRepository,
                            CashDrawerCurrencyRepository cashDrawerCurrencyRepository,
                            CashMovementRepository cashMovementRepository,
                            CurrencyRepository currencyRepository,
                            UserRepository userRepository,
                            VaultBalanceService vaultBalanceService,
                            DrawerFloatService drawerFloatService,
                            JournalEntryService journalEntryService,
                            AccountRepository accountRepository,
                            CashMovementService cashMovementService,
                            ModelMapper modelMapper) {
        this.cashDrawerRepository = cashDrawerRepository;
        this.cashDrawerCurrencyRepository = cashDrawerCurrencyRepository;
        this.cashMovementRepository = cashMovementRepository;
        this.currencyRepository = currencyRepository;
        this.userRepository = userRepository;
        this.vaultBalanceService = vaultBalanceService;
        this.drawerFloatService = drawerFloatService;
        this.journalEntryService = journalEntryService;
        this.accountRepository = accountRepository;
        this.cashMovementService = cashMovementService;
        this.modelMapper = modelMapper;
    }

    /**
     * Get opening suggestions for a drawer.
     * Calculates vault balances, default floats, and previous day closing (if carry-forward enabled).
     */
    public DrawerOpeningSuggestionResponse getOpeningSuggestions(Integer userId, Boolean carryForwardEnabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        List<Currency> currencies = currencyRepository.findAll();
        List<DrawerOpeningSuggestionResponse.CurrencySuggestion> suggestions = new ArrayList<>();

        // Get previous day closing if carry-forward is enabled
        Map<Integer, BigDecimal> previousDayClosing = new java.util.HashMap<>();
        if (Boolean.TRUE.equals(carryForwardEnabled)) {
            Optional<CashDrawer> lastDrawer = cashDrawerRepository.findLatestClosedDrawerByUser(user);
            if (lastDrawer.isPresent()) {
                List<CashDrawerCurrency> lastCurrencies = cashDrawerCurrencyRepository.findByDrawer(lastDrawer.get());
                for (CashDrawerCurrency cdc : lastCurrencies) {
                    if (cdc.getClosingBalance() != null) {
                        previousDayClosing.put(cdc.getCurrency().getId(), cdc.getClosingBalance());
                    }
                }
            }
        }

        // Get vault balances and default floats
        Map<Integer, BigDecimal> vaultBalances = vaultBalanceService.getAllVaultBalances();
        Map<Integer, BigDecimal> defaultFloats = drawerFloatService.getAllDefaultFloats();

        for (Currency currency : currencies) {
            Integer currencyId = currency.getId();
            BigDecimal vaultBalance = vaultBalances.getOrDefault(currencyId, BigDecimal.ZERO);
            BigDecimal defaultFloat = defaultFloats.getOrDefault(currencyId, BigDecimal.ZERO);
            BigDecimal previousClosing = previousDayClosing.getOrDefault(currencyId, null);

            DrawerOpeningSuggestionResponse.CurrencySuggestion suggestion = 
                new DrawerOpeningSuggestionResponse.CurrencySuggestion();
            suggestion.setCurrencyId(currencyId);
            suggestion.setCurrencyCode(currency.getCode());
            suggestion.setVaultBalance(vaultBalance);
            suggestion.setDefaultFloat(defaultFloat);
            suggestion.setPreviousDayClosing(previousClosing);

            // Calculate suggested opening
            BigDecimal suggestedOpening;
            if (Boolean.TRUE.equals(carryForwardEnabled) && previousClosing != null) {
                suggestedOpening = previousClosing;
            } else {
                suggestedOpening = drawerFloatService.calculateSuggestedOpening(currencyId, vaultBalance);
            }

            suggestion.setSuggestedOpening(suggestedOpening);
            suggestions.add(suggestion);
        }

        DrawerOpeningSuggestionResponse response = new DrawerOpeningSuggestionResponse();
        response.setUserId(userId);
        response.setUserName(user.getName());
        response.setSuggestions(suggestions);
        response.setCarryForwardEnabled(carryForwardEnabled);

        return response;
    }

    /**
     * Open drawer with multiple currencies.
     * Validates vault balances and creates journal entries for vault -> drawer transfer.
     */
    public CashDrawerResponse openDrawer(OpenCashDrawerRequest request, Integer userId, Integer initiatedByUserId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        User initiatedBy = userRepository.findById(initiatedByUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User", initiatedByUserId));

        // Check if user already has an open drawer
        cashDrawerRepository.findByUserAndStatus(user, DrawerStatus.OPEN)
                .ifPresent(drawer -> {
                    throw new BusinessException("You already have an open drawer");
                });

        if (request.getCurrencies() == null || request.getCurrencies().isEmpty()) {
            throw new ValidationException("At least one currency is required");
        }

        // If user has non-zero carry-forward from last closed drawer, reject new float assignment.
        // Style A requires adjustments through explicit cash movements (top-up / return excess), not re-assignment.
        Map<Integer, BigDecimal> carryForwardBalances = new java.util.HashMap<>();
        cashDrawerRepository.findLatestClosedDrawerByUser(user).ifPresent(previousDrawer -> {
            List<CashDrawerCurrency> previousCurrencies = cashDrawerCurrencyRepository.findByDrawer(previousDrawer);
            for (CashDrawerCurrency previousCurrency : previousCurrencies) {
                BigDecimal closing = previousCurrency.getClosingBalance() != null
                        ? previousCurrency.getClosingBalance()
                        : previousCurrency.getCurrentBalance();
                if (closing != null && closing.compareTo(BigDecimal.ZERO) > 0) {
                    carryForwardBalances.put(previousCurrency.getCurrency().getId(), closing);
                }
            }
        });
        boolean hasCarryForward = !carryForwardBalances.isEmpty();
        if (hasCarryForward) {
            String carryForwardSummary = carryForwardBalances.entrySet().stream()
                    .map(e -> e.getKey() + "=" + e.getValue())
                    .collect(Collectors.joining(", "));
            throw new BusinessException(
                    "Float assignment rejected: cashier has non-zero carry-forward balances (" + carryForwardSummary + "). " +
                            "Use cash movement for top-up/return excess.");
        }

        java.util.Set<Integer> seenCurrencyIds = new java.util.HashSet<>();
        Map<Integer, BigDecimal> requestedOpenings = new java.util.HashMap<>();

        // Validate all currencies and amounts
        for (OpenCashDrawerRequest.CurrencyOpening currencyOpening : request.getCurrencies()) {
            if (!seenCurrencyIds.add(currencyOpening.getCurrencyId())) {
                throw new ValidationException("Duplicate currency in opening request: " + currencyOpening.getCurrencyId());
            }

            Currency currency = currencyRepository.findById(currencyOpening.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency", currencyOpening.getCurrencyId()));
            requestedOpenings.put(currencyOpening.getCurrencyId(), currencyOpening.getOpeningBalance());

            if (currencyOpening.getOpeningBalance().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ValidationException("Opening balance must be greater than zero for " + currency.getCode());
            }

            // Validate opening balance doesn't exceed vault balance
            BigDecimal vaultBalance = vaultBalanceService.getVaultBalance(currency.getId());
            if (currencyOpening.getOpeningBalance().compareTo(vaultBalance) > 0) {
                throw new BusinessException(
                    String.format("Opening balance for %s (%,.2f) exceeds vault balance (%,.2f)",
                        currency.getCode(), currencyOpening.getOpeningBalance(), vaultBalance));
            }
        }


        // Create drawer session
        CashDrawer drawer = new CashDrawer();
        drawer.setUser(user);
        drawer.setStatus(DrawerStatus.OPEN);
        drawer.setOpenedAt(LocalDateTime.now());
        drawer.setBusinessDate(java.time.LocalDate.now());  // Set business date to today
        drawer = cashDrawerRepository.save(drawer);

        // Create currency entries
        List<CashDrawerCurrency> createdDrawerCurrencies = new ArrayList<>();
        for (OpenCashDrawerRequest.CurrencyOpening currencyOpening : request.getCurrencies()) {
            Currency currency = currencyRepository.findById(currencyOpening.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency", currencyOpening.getCurrencyId()));

            CashDrawerCurrency drawerCurrency = new CashDrawerCurrency();
            drawerCurrency.setDrawer(drawer);
            drawerCurrency.setCurrency(currency);
            drawerCurrency.setOpeningBalance(currencyOpening.getOpeningBalance());
            drawerCurrency.setCurrentBalance(currencyOpening.getOpeningBalance());
            
            drawerCurrency = cashDrawerCurrencyRepository.save(drawerCurrency);
            drawer.getCurrencies().add(drawerCurrency);
            createdDrawerCurrencies.add(drawerCurrency);
        }

        drawer = cashDrawerRepository.save(drawer);

        // Create one posted multi-line journal entry for the full assignment
        JournalEntry journalEntry = journalEntryService.createDrawerFloatAssignmentEntry(
                drawer, createdDrawerCurrencies, initiatedBy);

        // Create cash movement records (FLOAT_IN) for each currency assignment
        for (CashDrawerCurrency drawerCurrency : createdDrawerCurrencies) {
            CashMovement movement = new CashMovement();
            movement.setDrawer(drawer);
            movement.setMovementType(org.haba.habafx.enums.CashMovementType.FLOAT_IN);
            movement.setReferenceType("DRAWER_FLOAT_ASSIGNMENT");
            movement.setReferenceId(journalEntry.getId());
            movement.setAmount(drawerCurrency.getOpeningBalance());
            movement.setNote("Vault -> Drawer float " + drawerCurrency.getCurrency().getCode());
            movement.setCreatedBy(initiatedBy);
            cashMovementRepository.save(movement);
        }

        String referenceNo = "FLOAT-"
                + drawer.getBusinessDate().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-"
                + String.format("%04d", journalEntry.getId());
        return mapToResponse(drawer, journalEntry.getId(), referenceNo);
    }

    /**
     * Submit drawer for closing (cashier action). Drawer status changes to PENDING_APPROVAL.
     */
    public CashDrawerResponse submitDrawerForClosing(Integer drawerId, Integer userId, CloseDrawerRequest request) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", drawerId));

        // Check if user is super admin or owns the drawer
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (!Boolean.TRUE.equals(user.getIsSuperAdmin()) && !drawer.getUser().getId().equals(userId)) {
            throw new BusinessException("You can only submit your own drawer for closing");
        }

        if (drawer.getStatus() != DrawerStatus.OPEN) {
            throw new BusinessException("Drawer must be OPEN to submit for closing");
        }

        // Get all currencies in the drawer
        List<CashDrawerCurrency> drawerCurrencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        
        if (drawerCurrencies.isEmpty()) {
            throw new ValidationException("Drawer has no currencies to close");
        }

        // If currencies array is empty or null, use current balances as closing balances
        if (request.getCurrencies() == null || request.getCurrencies().isEmpty()) {
            // Auto-submit using current balances
            for (CashDrawerCurrency drawerCurrency : drawerCurrencies) {
                drawerCurrency.setClosingBalance(drawerCurrency.getCurrentBalance());
                cashDrawerCurrencyRepository.save(drawerCurrency);
            }
        } else {
            // Update closing balances from request
            for (CloseDrawerRequest.CurrencyClosing currencyClosing : request.getCurrencies()) {
                if (currencyClosing.getCurrencyId() == null) {
                    throw new ValidationException("Currency ID is required for all currency closings");
                }
                if (currencyClosing.getClosingBalance() == null) {
                    throw new ValidationException("Closing balance is required for currency " + currencyClosing.getCurrencyId());
                }
                
                CashDrawerCurrency drawerCurrency = drawerCurrencies.stream()
                        .filter(dc -> dc.getCurrency().getId().equals(currencyClosing.getCurrencyId()))
                        .findFirst()
                        .orElseThrow(() -> new ValidationException("Currency " + currencyClosing.getCurrencyId() + " not found in drawer"));
                
                if (currencyClosing.getClosingBalance().compareTo(BigDecimal.ZERO) < 0) {
                    throw new ValidationException("Closing balance cannot be negative");
                }
                
                drawerCurrency.setClosingBalance(currencyClosing.getClosingBalance());
                cashDrawerCurrencyRepository.save(drawerCurrency);
            }
        }

        drawer.setStatus(DrawerStatus.PENDING_APPROVAL);
        drawer = cashDrawerRepository.save(drawer);

        return mapToResponse(drawer);
    }

    /**
     * Approve drawer closing (supervisor action). Drawer status changes to CLOSED.
     */
    public CashDrawerResponse approveDrawerClosing(Integer drawerId, Integer supervisorId, String note) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", drawerId));

        if (drawer.getStatus() != DrawerStatus.PENDING_APPROVAL) {
            throw new BusinessException("Drawer must be in PENDING_APPROVAL status to approve");
        }

        drawer.setStatus(DrawerStatus.CLOSED);
        drawer.setClosedAt(LocalDateTime.now());
        drawer = cashDrawerRepository.save(drawer);

        return mapToResponse(drawer);
    }

    /**
     * Reject drawer closing (supervisor action). Drawer status returns to OPEN.
     */
    public CashDrawerResponse rejectDrawerClosing(Integer drawerId, Integer supervisorId, String reason, String note) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", drawerId));

        if (drawer.getStatus() != DrawerStatus.PENDING_APPROVAL) {
            throw new BusinessException("Drawer must be in PENDING_APPROVAL status to reject");
        }

        if (reason == null || reason.trim().isEmpty()) {
            throw new ValidationException("Rejection reason is required");
        }

        // Clear closing balances and return to OPEN
        List<CashDrawerCurrency> drawerCurrencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        for (CashDrawerCurrency drawerCurrency : drawerCurrencies) {
            drawerCurrency.setClosingBalance(null);
            cashDrawerCurrencyRepository.save(drawerCurrency);
        }

        drawer.setStatus(DrawerStatus.OPEN);
        drawer = cashDrawerRepository.save(drawer);

        return mapToResponse(drawer);
    }

    /**
     * Close drawer directly without approval workflow.
     * Super admins can close any drawer, regular users can only close their own.
     */
    public CashDrawerResponse closeDrawer(Integer drawerId, Integer userId, CloseDrawerRequest request) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", drawerId));

        // Check if user is super admin or owns the drawer
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        if (!Boolean.TRUE.equals(user.getIsSuperAdmin()) && !drawer.getUser().getId().equals(userId)) {
            throw new BusinessException("You can only close your own drawer");
        }

        if (drawer.getStatus() == DrawerStatus.CLOSED) {
            throw new BusinessException("Drawer is already closed");
        }

        // Get all currencies in the drawer
        List<CashDrawerCurrency> drawerCurrencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        
        if (drawerCurrencies.isEmpty()) {
            throw new ValidationException("Drawer has no currencies to close");
        }

        // If currencies array is empty or null, use current balances as closing balances
        if (request.getCurrencies() == null || request.getCurrencies().isEmpty()) {
            // Auto-close using current balances
            for (CashDrawerCurrency drawerCurrency : drawerCurrencies) {
                drawerCurrency.setClosingBalance(drawerCurrency.getCurrentBalance());
                cashDrawerCurrencyRepository.save(drawerCurrency);
            }
        } else {
            // Update closing balances from request
            for (CloseDrawerRequest.CurrencyClosing currencyClosing : request.getCurrencies()) {
                if (currencyClosing.getCurrencyId() == null) {
                    throw new ValidationException("Currency ID is required for all currency closings");
                }
                if (currencyClosing.getClosingBalance() == null) {
                    throw new ValidationException("Closing balance is required for currency " + currencyClosing.getCurrencyId());
                }
                
                CashDrawerCurrency drawerCurrency = drawerCurrencies.stream()
                        .filter(dc -> dc.getCurrency().getId().equals(currencyClosing.getCurrencyId()))
                        .findFirst()
                        .orElseThrow(() -> new ValidationException("Currency " + currencyClosing.getCurrencyId() + " not found in drawer"));
                
                if (currencyClosing.getClosingBalance().compareTo(BigDecimal.ZERO) < 0) {
                    throw new ValidationException("Closing balance cannot be negative");
                }
                
                drawerCurrency.setClosingBalance(currencyClosing.getClosingBalance());
                cashDrawerCurrencyRepository.save(drawerCurrency);
            }
        }

        drawer.setStatus(DrawerStatus.CLOSED);
        drawer.setClosedAt(LocalDateTime.now());
        drawer = cashDrawerRepository.save(drawer);

        return mapToResponse(drawer);
    }

    /**
     * Adjust drawer balance (supervisor action).
     */
    public CashDrawerResponse adjustDrawerBalance(Integer drawerId, Integer supervisorId, AdjustDrawerRequest request) {
        CashDrawer drawer = cashDrawerRepository.findById(drawerId)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", drawerId));

        if (drawer.getStatus() != DrawerStatus.OPEN) {
            throw new BusinessException("Drawer must be OPEN to make adjustments");
        }

        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        CashDrawerCurrency drawerCurrency = cashDrawerCurrencyRepository.findByDrawerAndCurrency(drawer, currency)
                .orElseThrow(() -> new ValidationException("Currency " + currency.getCode() + " not found in drawer"));

        // Validate sufficient balance for negative adjustments
        if (request.getAmount().compareTo(BigDecimal.ZERO) < 0) {
            BigDecimal newBalance = drawerCurrency.getCurrentBalance().add(request.getAmount());
            if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
                throw new BusinessException("Insufficient balance. Current: " + drawerCurrency.getCurrentBalance() + 
                    ", Adjustment: " + request.getAmount());
            }
        }

        // Update balance
        drawerCurrency.setCurrentBalance(drawerCurrency.getCurrentBalance().add(request.getAmount()));
        cashDrawerCurrencyRepository.save(drawerCurrency);

        // Create cash movement record
        org.haba.habafx.dto.requests.CashMovementRequest movementRequest = new org.haba.habafx.dto.requests.CashMovementRequest();
        movementRequest.setDrawerId(drawerId);
        movementRequest.setCurrencyId(request.getCurrencyId());
        movementRequest.setMovementType(org.haba.habafx.enums.CashMovementType.ADJUSTMENT);
        movementRequest.setAmount(request.getAmount().abs());
        movementRequest.setReferenceType("ADJUSTMENT");
        movementRequest.setReferenceId(null);
        movementRequest.setNote(String.format("Adjustment: %s - %s - %s", 
            request.getReason(), request.getReference() != null ? request.getReference() : "", 
            request.getNote() != null ? request.getNote() : ""));
        cashMovementService.createCashMovement(movementRequest, supervisorId);

        return mapToResponse(drawer);
    }

    /**
     * Transfer cash between drawers or to/from vault.
     */
    public org.haba.habafx.dto.responses.TransferResponse transferBetweenDrawers(Integer supervisorId, TransferDrawerRequest request) {
        CashDrawer fromDrawer = cashDrawerRepository.findById(request.getFromDrawerId())
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", request.getFromDrawerId()));

        if (fromDrawer.getStatus() != DrawerStatus.OPEN) {
            throw new BusinessException("Source drawer must be OPEN");
        }

        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        CashDrawerCurrency fromDrawerCurrency = cashDrawerCurrencyRepository.findByDrawerAndCurrency(fromDrawer, currency)
                .orElseThrow(() -> new ValidationException("Currency " + currency.getCode() + " not found in source drawer"));

        // Validate sufficient balance
        if (fromDrawerCurrency.getCurrentBalance().compareTo(request.getAmount()) < 0) {
            throw new BusinessException("Insufficient balance in source drawer. Current: " + 
                fromDrawerCurrency.getCurrentBalance() + ", Required: " + request.getAmount());
        }

        // Decrease source drawer balance
        fromDrawerCurrency.setCurrentBalance(fromDrawerCurrency.getCurrentBalance().subtract(request.getAmount()));
        cashDrawerCurrencyRepository.save(fromDrawerCurrency);

        // Create transfer out movement
        org.haba.habafx.dto.requests.CashMovementRequest outMovement = new org.haba.habafx.dto.requests.CashMovementRequest();
        outMovement.setDrawerId(request.getFromDrawerId());
        outMovement.setCurrencyId(request.getCurrencyId());
        outMovement.setMovementType(org.haba.habafx.enums.CashMovementType.TRANSFER_OUT);
        outMovement.setAmount(request.getAmount());
        outMovement.setReferenceType("TRANSFER");
        outMovement.setNote("Transfer to " + (request.getToVault() ? "Vault" : "Drawer " + request.getToDrawerId()) + 
            (request.getNote() != null ? " - " + request.getNote() : ""));
        cashMovementService.createCashMovement(outMovement, supervisorId);

        // Handle destination
        if (Boolean.TRUE.equals(request.getToVault())) {
            // Transfer to vault - create journal entry
            // Note: Vault balance is calculated from journal entries, so we create a journal entry
            // This would typically be handled by a separate service
            // For now, we just record the movement
        } else {
            // Transfer to another drawer
            CashDrawer toDrawer = cashDrawerRepository.findById(request.getToDrawerId())
                    .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", request.getToDrawerId()));

            if (toDrawer.getStatus() != DrawerStatus.OPEN) {
                throw new BusinessException("Destination drawer must be OPEN");
            }

            // Get or create currency entry in destination drawer
            CashDrawerCurrency toDrawerCurrency = cashDrawerCurrencyRepository.findByDrawerAndCurrency(toDrawer, currency)
                    .orElseGet(() -> {
                        CashDrawerCurrency newCurrency = new CashDrawerCurrency();
                        newCurrency.setDrawer(toDrawer);
                        newCurrency.setCurrency(currency);
                        newCurrency.setOpeningBalance(BigDecimal.ZERO);
                        newCurrency.setCurrentBalance(BigDecimal.ZERO);
                        return cashDrawerCurrencyRepository.save(newCurrency);
                    });

            // Increase destination drawer balance
            toDrawerCurrency.setCurrentBalance(toDrawerCurrency.getCurrentBalance().add(request.getAmount()));
            cashDrawerCurrencyRepository.save(toDrawerCurrency);

            // Create transfer in movement
            org.haba.habafx.dto.requests.CashMovementRequest inMovement = new org.haba.habafx.dto.requests.CashMovementRequest();
            inMovement.setDrawerId(request.getToDrawerId());
            inMovement.setCurrencyId(request.getCurrencyId());
            inMovement.setMovementType(org.haba.habafx.enums.CashMovementType.TRANSFER_IN);
            inMovement.setAmount(request.getAmount());
            inMovement.setReferenceType("TRANSFER");
            inMovement.setNote("Transfer from Drawer " + request.getFromDrawerId() + 
                (request.getNote() != null ? " - " + request.getNote() : ""));
            cashMovementService.createCashMovement(inMovement, supervisorId);
        }

        // Create response
        org.haba.habafx.dto.responses.TransferResponse response = new org.haba.habafx.dto.responses.TransferResponse();
        response.setFromDrawerId(request.getFromDrawerId());
        response.setToDrawerId(request.getToDrawerId());
        response.setToVault(request.getToVault());
        response.setCurrencyId(request.getCurrencyId());
        response.setCurrencyCode(currency.getCode());
        response.setAmount(request.getAmount());
        response.setTransferredAt(LocalDateTime.now());
        response.setTransferredBy(userRepository.findById(supervisorId)
                .orElseThrow(() -> new ResourceNotFoundException("User", supervisorId)).getName());
        response.setNote(request.getNote());

        return response;
    }

    /**
     * Get drawer by ID with all currency balances.
     */
    public CashDrawerResponse getDrawerById(Integer id) {
        CashDrawer drawer = cashDrawerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", id));
        return mapToResponse(drawer);
    }

    /**
     * Get all drawers for a user.
     */
    public List<CashDrawerResponse> getUserDrawers(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return cashDrawerRepository.findByUser(user).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all open drawers.
     */
    public List<CashDrawerResponse> getOpenDrawers() {
        return cashDrawerRepository.findByStatus(DrawerStatus.OPEN).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all drawers (all statuses).
     */
    public List<CashDrawerResponse> getAllDrawers() {
        return cashDrawerRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get open drawer for a user and currency.
     * Used by transaction processing.
     */
    public CashDrawerCurrency getOpenDrawerCurrencyForUser(Integer userId, Integer currencyId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        Currency currency = currencyRepository.findById(currencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Currency", currencyId));

        Optional<CashDrawer> drawer = cashDrawerRepository.findByUserAndStatus(user, DrawerStatus.OPEN);
        if (drawer.isEmpty()) {
            throw new DrawerNotOpenException("No open drawer found for user");
        }

        return cashDrawerCurrencyRepository.findByDrawerAndCurrency(drawer.get(), currency)
                .orElseThrow(() -> new DrawerNotOpenException(
                    String.format("No open drawer currency found for %s", currency.getCode())));
    }

    /**
     * Update current balance for a drawer currency.
     * Called when transactions occur.
     */
    public void updateDrawerCurrencyBalance(CashDrawerCurrency drawerCurrency, BigDecimal amount, boolean isIncrease) {
        if (isIncrease) {
            drawerCurrency.setCurrentBalance(drawerCurrency.getCurrentBalance().add(amount));
        } else {
            drawerCurrency.setCurrentBalance(drawerCurrency.getCurrentBalance().subtract(amount));
        }
        cashDrawerCurrencyRepository.save(drawerCurrency);
    }

    /**
     * Map CashDrawer entity to CashDrawerResponse DTO.
     */
    private CashDrawerResponse mapToResponse(CashDrawer drawer) {
        return mapToResponse(drawer, null, null);
    }

    private CashDrawerResponse mapToResponse(CashDrawer drawer, Integer journalEntryId, String referenceNo) {
        CashDrawerResponse response = new CashDrawerResponse();
        response.setId(drawer.getId());
        response.setUserId(drawer.getUser().getId());
        response.setUserName(drawer.getUser().getName());
        response.setStatus(drawer.getStatus());
        response.setOpenedAt(drawer.getOpenedAt());
        response.setClosedAt(drawer.getClosedAt());
        response.setCreatedAt(drawer.getCreatedAt());
        response.setUpdatedAt(drawer.getUpdatedAt());

        // Map currency balances
        List<CashDrawerResponse.CurrencyBalance> currencyBalances = new ArrayList<>();
        List<CashDrawerCurrency> drawerCurrencies = cashDrawerCurrencyRepository.findByDrawer(drawer);
        
        for (CashDrawerCurrency drawerCurrency : drawerCurrencies) {
            CashDrawerResponse.CurrencyBalance balance = new CashDrawerResponse.CurrencyBalance();
            balance.setCurrencyId(drawerCurrency.getCurrency().getId());
            balance.setCurrencyCode(drawerCurrency.getCurrency().getCode());
            balance.setOpeningBalance(drawerCurrency.getOpeningBalance());
            balance.setCurrentBalance(drawerCurrency.getCurrentBalance());
            balance.setClosingBalance(drawerCurrency.getClosingBalance());
            
            // Calculate variance if closing balance exists
            if (drawerCurrency.getClosingBalance() != null) {
                BigDecimal expectedBalance = drawerCurrency.getCurrentBalance();
                BigDecimal variance = drawerCurrency.getClosingBalance().subtract(expectedBalance);
                balance.setExpectedBalance(expectedBalance);
                balance.setVariance(variance);
                
                // Set variance status
                if (variance.compareTo(BigDecimal.ZERO) == 0) {
                    balance.setVarianceStatus("OK");
                } else if (variance.compareTo(BigDecimal.ZERO) < 0) {
                    balance.setVarianceStatus("SHORT");
                } else {
                    balance.setVarianceStatus("OVER");
                }
            }
            
            currencyBalances.add(balance);
        }

        response.setCurrencies(currencyBalances);
        response.setBusinessDate(drawer.getBusinessDate());
        response.setJournalEntryId(journalEntryId);
        response.setReferenceNo(referenceNo);
        return response;
    }

    /**
     * Get current user's open drawer.
     * Returns Optional.empty() if no open drawer exists (not an error condition).
     */
    public java.util.Optional<CashDrawerResponse> getMyOpenDrawer(Integer userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return cashDrawerRepository.findByUserAndStatus(user, DrawerStatus.OPEN)
                .map(this::mapToResponse);
    }

    /**
     * Get all drawers pending approval (status = PENDING_APPROVAL).
     * Used by the approvals endpoint to show what needs supervisor approval.
     */
    public List<CashDrawerResponse> getPendingDrawerApprovals() {
        List<CashDrawer> pendingDrawers = cashDrawerRepository.findByStatus(DrawerStatus.PENDING_APPROVAL);
        return pendingDrawers.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }
}
