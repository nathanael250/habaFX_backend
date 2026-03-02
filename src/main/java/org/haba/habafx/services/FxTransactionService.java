package org.haba.habafx.services;

import org.haba.habafx.dto.requests.BuyCurrencyRequest;
import org.haba.habafx.dto.requests.SellCurrencyRequest;
import org.haba.habafx.dto.responses.FxTransactionResponse;
import org.haba.habafx.entities.*;
import org.haba.habafx.enums.TransactionSide;
import org.haba.habafx.exceptions.DrawerNotOpenException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.*;
import org.haba.habafx.utils.RateCalculator;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FxTransactionService {

    private final FxTransactionRepository fxTransactionRepository;
    private final ExchangeRateService exchangeRateService;
    private final CashDrawerService cashDrawerService;
    private final JournalEntryService journalEntryService;
    private final CashMovementService cashMovementService;
    private final CurrencyRepository currencyRepository;
    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final DebtorService debtorService;
    private final DebtorRepository debtorRepository;
    private final CreditorService creditorService;
    private final ModelMapper modelMapper;

    @Autowired
    public FxTransactionService(FxTransactionRepository fxTransactionRepository,
                               ExchangeRateService exchangeRateService,
                               CashDrawerService cashDrawerService,
                               JournalEntryService journalEntryService,
                               CashMovementService cashMovementService,
                               CurrencyRepository currencyRepository,
                               ClientRepository clientRepository,
                               UserRepository userRepository,
                               DebtorService debtorService,
                               DebtorRepository debtorRepository,
                               CreditorService creditorService,
                               ModelMapper modelMapper) {
        this.fxTransactionRepository = fxTransactionRepository;
        this.exchangeRateService = exchangeRateService;
        this.cashDrawerService = cashDrawerService;
        this.journalEntryService = journalEntryService;
        this.cashMovementService = cashMovementService;
        this.currencyRepository = currencyRepository;
        this.clientRepository = clientRepository;
        this.userRepository = userRepository;
        this.debtorService = debtorService;
        this.debtorRepository = debtorRepository;
        this.creditorService = creditorService;
        this.modelMapper = modelMapper;
    }

    public FxTransactionResponse buyCurrency(BuyCurrencyRequest request, Integer cashierId) {
        Integer clientId = resolveClientId(request.getClientId(), request.getClientInfo());
        return processTransaction(clientId, request.getTradedCurrencyId(),
                request.getLocalCurrencyId(), request.getAmountTraded(), 
                request.getPaidAmount(), request.getDueDate(),
                TransactionSide.BUY, cashierId);
    }

    public FxTransactionResponse sellCurrency(SellCurrencyRequest request, Integer cashierId) {
        Integer clientId = resolveClientId(request.getClientId(), request.getClientInfo());
        return processTransaction(clientId, request.getTradedCurrencyId(),
                request.getLocalCurrencyId(), request.getAmountTraded(),
                request.getPaidAmount(), request.getDueDate(),
                TransactionSide.SELL, cashierId);
    }

    /**
     * Resolves client ID from either existing clientId or creates new client from clientInfo
     */
    private Integer resolveClientId(Integer clientId, Object clientInfo) {
        // If clientId is provided, use it
        if (clientId != null) {
            return clientId;
        }

        // If clientInfo is provided, create new client
        if (clientInfo != null) {
            Client client = createClientFromInfo(clientInfo);
            return client.getId();
        }

        // Neither provided - validation error
        throw new ValidationException("Either clientId or clientInfo must be provided");
    }

    /**
     * Creates a new client from client information
     */
    private Client createClientFromInfo(Object clientInfo) {
        Client client = new Client();

        // Use reflection or handle based on type
        if (clientInfo instanceof BuyCurrencyRequest.ClientInfo) {
            BuyCurrencyRequest.ClientInfo info = (BuyCurrencyRequest.ClientInfo) clientInfo;
            client.setFullName(info.getFullName());
            client.setIdType(info.getIdType());
            client.setIdNumber(info.getIdNumber());
            client.setPhone(info.getPhone());
            client.setNationality(info.getNationality());
        } else if (clientInfo instanceof SellCurrencyRequest.ClientInfo) {
            SellCurrencyRequest.ClientInfo info = (SellCurrencyRequest.ClientInfo) clientInfo;
            client.setFullName(info.getFullName());
            client.setIdType(info.getIdType());
            client.setIdNumber(info.getIdNumber());
            client.setPhone(info.getPhone());
            client.setNationality(info.getNationality());
        } else {
            throw new ValidationException("Invalid client information format");
        }

        // Check if client already exists
        if (clientRepository.existsByIdTypeAndIdNumber(client.getIdType(), client.getIdNumber())) {
            // Return existing client instead of creating duplicate
            return clientRepository.findByIdTypeAndIdNumber(client.getIdType(), client.getIdNumber())
                    .orElseThrow(() -> new ValidationException("Client with this ID already exists"));
        }

        return clientRepository.save(client);
    }

    private FxTransactionResponse processTransaction(Integer clientId, Integer tradedCurrencyId,
                                                    Integer localCurrencyId, BigDecimal amountTraded,
                                                    BigDecimal paidAmount, java.time.LocalDate dueDate,
                                                    TransactionSide side, Integer cashierId) {
        // Validate entities
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));

        Currency tradedCurrency = currencyRepository.findById(tradedCurrencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Traded Currency", tradedCurrencyId));

        Currency localCurrency = currencyRepository.findById(localCurrencyId)
                .orElseThrow(() -> new ResourceNotFoundException("Local Currency", localCurrencyId));

        User cashier = userRepository.findById(cashierId)
                .orElseThrow(() -> new ResourceNotFoundException("Cashier", cashierId));

        // Get active exchange rate
        ExchangeRate exchangeRate = exchangeRateService.getActiveRateForCurrency(tradedCurrency);

        // Calculate local amount based on side
        BigDecimal rateApplied = (side == TransactionSide.BUY) ? exchangeRate.getBuyRate() : exchangeRate.getSellRate();
        BigDecimal localAmount = RateCalculator.calculateLocalAmount(amountTraded, rateApplied);
        
        // Round amounts based on currency decimals
        BigDecimal roundedAmountTraded = org.haba.habafx.utils.CurrencyUtils.round(amountTraded, tradedCurrency.getDecimals());
        BigDecimal roundedLocalAmount = org.haba.habafx.utils.CurrencyUtils.round(localAmount, localCurrency.getDecimals());

        // Handle payment: if paidAmount is null, default to full payment
        if (paidAmount == null) {
            paidAmount = roundedLocalAmount;
        } else {
            // Round paid amount to local currency decimals
            paidAmount = org.haba.habafx.utils.CurrencyUtils.round(paidAmount, localCurrency.getDecimals());
        }

        // Validate payment amount
        if (paidAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Paid amount cannot be negative");
        }
        if (paidAmount.compareTo(roundedLocalAmount) > 0) {
            throw new ValidationException("Paid amount cannot exceed transaction amount");
        }

        // Calculate balance (using rounded amounts)
        BigDecimal balanceAmount = roundedLocalAmount.subtract(paidAmount);

        // CREDIT VALIDATION: If partial payment, validate credit permissions
        if (balanceAmount.compareTo(BigDecimal.ZERO) > 0) {
            if (client.getCreditAllowed() == null || !client.getCreditAllowed()) {
                throw new ValidationException("Client is not allowed credit. Full payment required.");
            }

            // Check credit limit
            if (client.getCreditLimit() != null) {
                // Calculate current outstanding balance for this client
                BigDecimal currentOutstanding = calculateClientOutstandingBalance(client, localCurrency);
                BigDecimal newOutstanding = currentOutstanding.add(balanceAmount);
                
                if (newOutstanding.compareTo(client.getCreditLimit()) > 0) {
                    throw new ValidationException(
                        String.format("Credit limit exceeded. Current outstanding: %s, New balance: %s, Limit: %s",
                            currentOutstanding, newOutstanding, client.getCreditLimit()));
                }
            }

            // Calculate due date if not provided
            if (dueDate == null) {
                if (client.getPaymentTermsDays() != null && client.getPaymentTermsDays() > 0) {
                    dueDate = java.time.LocalDate.now().plusDays(client.getPaymentTermsDays());
                } else {
                    dueDate = java.time.LocalDate.now().plusDays(7); // Default 7 days
                }
            }
        }

        // Validate cashier has open drawer for both currencies (only if payment is made)
        org.haba.habafx.entities.CashDrawerCurrency localDrawerCurrency = null;
        org.haba.habafx.entities.CashDrawerCurrency tradedDrawerCurrency = null;
        org.haba.habafx.entities.CashDrawer drawer = null;
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            try {
                localDrawerCurrency = cashDrawerService.getOpenDrawerCurrencyForUser(cashierId, localCurrencyId);
                drawer = localDrawerCurrency.getDrawer();
                // Also get drawer currency for traded currency
                tradedDrawerCurrency = cashDrawerService.getOpenDrawerCurrencyForUser(cashierId, tradedCurrencyId);
            } catch (DrawerNotOpenException e) {
                throw new ValidationException("Cashier must have an open drawer for both currencies to process FX transaction");
            }
        }

        // Create transaction (using rounded amounts)
        FxTransaction transaction = new FxTransaction();
        transaction.setCashier(cashier);
        transaction.setClient(client);
        transaction.setTradedCurrency(tradedCurrency);
        transaction.setLocalCurrency(localCurrency);
        transaction.setSide(side);
        transaction.setAmountTraded(roundedAmountTraded); // Use rounded traded amount
        transaction.setLocalAmount(roundedLocalAmount); // Use rounded local amount
        transaction.setRateApplied(rateApplied);
        transaction.setExchangeRate(exchangeRate);
        transaction.setStatus(org.haba.habafx.enums.TransactionStatus.POSTED);
        transaction.setPaidAmount(paidAmount); // Already rounded
        transaction.setBalanceAmount(balanceAmount);
        transaction.setDueDate(dueDate);

        transaction = fxTransactionRepository.save(transaction);

        // Update drawer balances and create cash movements for BOTH currencies
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0 && drawer != null && localDrawerCurrency != null && tradedDrawerCurrency != null) {
            // Use already rounded amounts
            BigDecimal roundedPaidAmount = paidAmount; // Already rounded above
            BigDecimal roundedTradedAmount = roundedAmountTraded; // Already rounded above
            
            // ============================================
            // LOCAL CURRENCY SIDE (RWF)
            // ============================================
            // BUY: bureau pays local currency (OUT/decrease)
            // SELL: bureau receives local currency (IN/increase)
            boolean localIsIncrease = (side == TransactionSide.SELL);
            cashDrawerService.updateDrawerCurrencyBalance(localDrawerCurrency, roundedPaidAmount, localIsIncrease);
            
            // Create cash movement for local currency
            org.haba.habafx.dto.requests.CashMovementRequest localMovementRequest = new org.haba.habafx.dto.requests.CashMovementRequest();
            localMovementRequest.setDrawerId(drawer.getId());
            localMovementRequest.setCurrencyId(localCurrencyId);
            localMovementRequest.setMovementType(org.haba.habafx.enums.CashMovementType.TRANSACTION);
            localMovementRequest.setAmount(roundedPaidAmount); // Store absolute amount (direction in note)
            localMovementRequest.setReferenceType("FX_TRANSACTION");
            localMovementRequest.setReferenceId(transaction.getId());
            localMovementRequest.setNote("FX " + side + " - " + localCurrency.getCode() + " " + (localIsIncrease ? "IN" : "OUT") + ": " + roundedPaidAmount);
            cashMovementService.createCashMovement(localMovementRequest, cashierId);
            
            // ============================================
            // TRADED CURRENCY SIDE (EUR, USD, etc.)
            // ============================================
            // BUY: bureau receives traded currency (IN/increase)
            // SELL: bureau pays traded currency (OUT/decrease)
            boolean tradedIsIncrease = (side == TransactionSide.BUY);
            cashDrawerService.updateDrawerCurrencyBalance(tradedDrawerCurrency, roundedTradedAmount, tradedIsIncrease);
            
            // Create cash movement for traded currency
            org.haba.habafx.dto.requests.CashMovementRequest tradedMovementRequest = new org.haba.habafx.dto.requests.CashMovementRequest();
            tradedMovementRequest.setDrawerId(drawer.getId());
            tradedMovementRequest.setCurrencyId(tradedCurrencyId);
            tradedMovementRequest.setMovementType(org.haba.habafx.enums.CashMovementType.TRANSACTION);
            tradedMovementRequest.setAmount(roundedTradedAmount); // Store absolute amount (direction in note)
            tradedMovementRequest.setReferenceType("FX_TRANSACTION");
            tradedMovementRequest.setReferenceId(transaction.getId());
            tradedMovementRequest.setNote("FX " + side + " - " + tradedCurrency.getCode() + " " + (tradedIsIncrease ? "IN" : "OUT") + ": " + roundedTradedAmount);
            cashMovementService.createCashMovement(tradedMovementRequest, cashierId);
        }

        // Create automatic journal entry
        journalEntryService.createJournalEntryForTransaction(transaction, cashier);

        // Create Debtor/Creditor automatically if there's outstanding balance
        if (balanceAmount.compareTo(BigDecimal.ZERO) > 0) {
            if (side == TransactionSide.BUY) {
                // Client owes money - create Debtor
                org.haba.habafx.dto.requests.CreateDebtorRequest debtorRequest = new org.haba.habafx.dto.requests.CreateDebtorRequest();
                debtorRequest.setClientName(client.getFullName()); // Store client name directly
                debtorRequest.setAmount(balanceAmount);
                debtorRequest.setCurrencyId(localCurrencyId);
                debtorRequest.setReason("Credit sale from FX transaction");
                debtorRequest.setDescription("Outstanding balance from FX transaction #" + transaction.getId());
                debtorRequest.setDueDate(dueDate);
                debtorService.createDebtor(debtorRequest, cashierId);
            } else {
                // Bureau owes client - create Creditor
                org.haba.habafx.dto.requests.CreateCreditorRequest creditorRequest = new org.haba.habafx.dto.requests.CreateCreditorRequest();
                creditorRequest.setName(client.getFullName());
                creditorRequest.setContactInfo(client.getPhone() != null ? client.getPhone() : "");
                creditorRequest.setAmount(balanceAmount);
                creditorRequest.setCurrencyId(localCurrencyId);
                creditorRequest.setReason("Credit purchase from FX transaction");
                creditorRequest.setDescription("Outstanding balance from FX transaction #" + transaction.getId());
                creditorRequest.setDueDate(dueDate);
                creditorService.createCreditor(creditorRequest, cashierId);
            }
        }

        return mapToResponse(transaction);
    }

    /**
     * Calculates the current outstanding balance for a client in a specific currency
     */
    private BigDecimal calculateClientOutstandingBalance(Client client, Currency currency) {
        // Get all unpaid/partial debtors for this client (by name) and currency
        List<org.haba.habafx.entities.Debtor> debtors = debtorRepository.findByClientName(client.getFullName()).stream()
                .filter(d -> d.getCurrency().getId().equals(currency.getId()))
                .filter(d -> d.getStatus() != org.haba.habafx.enums.ArApStatus.PAID)
                .collect(java.util.stream.Collectors.toList());

        return debtors.stream()
                .map(d -> d.getAmount().subtract(d.getPaidAmount() != null ? d.getPaidAmount() : BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public FxTransactionResponse getTransactionById(Integer id) {
        FxTransaction transaction = fxTransactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FxTransaction", id));
        return mapToResponse(transaction);
    }

    public List<FxTransactionResponse> getAllTransactions() {
        return fxTransactionRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<FxTransactionResponse> getTransactionsByCashier(Integer cashierId) {
        User cashier = userRepository.findById(cashierId)
                .orElseThrow(() -> new ResourceNotFoundException("Cashier", cashierId));
        return fxTransactionRepository.findByCashier(cashier).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private FxTransactionResponse mapToResponse(FxTransaction transaction) {
        FxTransactionResponse response = modelMapper.map(transaction, FxTransactionResponse.class);
        response.setCashierId(transaction.getCashier().getId());
        response.setCashierName(transaction.getCashier().getName());
        response.setClientId(transaction.getClient().getId());
        response.setClientName(transaction.getClient().getFullName());
        response.setTradedCurrencyId(transaction.getTradedCurrency().getId());
        response.setTradedCurrencyCode(transaction.getTradedCurrency().getCode());
        response.setLocalCurrencyId(transaction.getLocalCurrency().getId());
        response.setLocalCurrencyCode(transaction.getLocalCurrency().getCode());
        response.setExchangeRateId(transaction.getExchangeRate().getId());
        return response;
    }
}


