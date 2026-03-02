package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateCreditorRequest;
import org.haba.habafx.dto.requests.PayCreditorRequest;
import org.haba.habafx.dto.responses.CreditorResponse;
import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.BankAccount;
import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.CashDrawerCurrency;
import org.haba.habafx.entities.CashMovement;
import org.haba.habafx.entities.Creditor;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.JournalEntry;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.CashMovementType;
import org.haba.habafx.enums.ArApStatus;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.CreditorRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CreditorService {

    @Autowired
    private CreditorRepository creditorRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private org.haba.habafx.services.CashDrawerService cashDrawerService;

    @Autowired
    private org.haba.habafx.repositories.CashDrawerCurrencyRepository cashDrawerCurrencyRepository;

    @Autowired
    private org.haba.habafx.repositories.CashMovementRepository cashMovementRepository;

    @Autowired
    private org.haba.habafx.repositories.BankAccountRepository bankAccountRepository;

    @Autowired
    private org.haba.habafx.repositories.CashDrawerRepository cashDrawerRepository;

    public List<CreditorResponse> getAllCreditors() {
        return creditorRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CreditorResponse getCreditorById(Integer id) {
        Creditor creditor = creditorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Creditor", id));
        return mapToResponse(creditor);
    }

    public CreditorResponse createCreditor(CreateCreditorRequest request, Integer createdById) {
        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdById));

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", request.getAccountId()));

        Creditor creditor = new Creditor();
        creditor.setName(request.getName());
        creditor.setContactInfo(request.getContactInfo());
        creditor.setCurrency(currency);
        creditor.setAccount(account);
        creditor.setAmount(request.getAmount());
        creditor.setReason(request.getReason());
        creditor.setDescription(request.getDescription());
        creditor.setDueDate(request.getDueDate());
        creditor.setStatus(ArApStatus.UNPAID);
        creditor.setPaidAmount(BigDecimal.ZERO);
        creditor.setCreatedBy(createdBy);

        creditor = creditorRepository.save(creditor);

        // Create journal entry automatically
        JournalEntry journalEntry = journalEntryService.createCreditorEntry(creditor, account, createdBy);
        creditor.setEntry(journalEntry);
        creditor = creditorRepository.save(creditor);

        return mapToResponse(creditor);
    }

    public void deleteCreditor(Integer id) {
        Creditor creditor = creditorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Creditor", id));
        creditorRepository.delete(creditor);
    }

    public CreditorResponse payCreditor(Integer id, PayCreditorRequest request, Integer userId) {
        Creditor creditor = creditorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Creditor", id));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        // Calculate outstanding amount
        BigDecimal currentPaid = creditor.getPaidAmount() != null ? creditor.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal outstandingAmount = creditor.getAmount().subtract(currentPaid);

        // Validate payment amount
        if (request.getPaymentAmount().compareTo(outstandingAmount) > 0) {
            throw new ValidationException(
                String.format("Payment amount (%,.2f) cannot exceed outstanding amount (%,.2f)",
                    request.getPaymentAmount(), outstandingAmount));
        }

        // Round payment amount based on currency decimals
        BigDecimal roundedPaymentAmount = org.haba.habafx.utils.CurrencyUtils.round(
            request.getPaymentAmount(), creditor.getCurrency().getDecimals());

        // Update paid amount
        BigDecimal newPaidAmount = currentPaid.add(roundedPaymentAmount);
        creditor.setPaidAmount(newPaidAmount);

        // Update status
        if (newPaidAmount.compareTo(creditor.getAmount()) >= 0) {
            creditor.setStatus(ArApStatus.PAID);
        } else {
            creditor.setStatus(ArApStatus.PARTIAL);
        }

        // Update cash drawer balance if paid from drawer
        if (request.getDrawerId() != null) {
            CashDrawer drawer = cashDrawerRepository.findById(request.getDrawerId())
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", request.getDrawerId()));

            Integer currencyId = creditor.getCurrency().getId();
            
            // Get drawer currency for this currency
            CashDrawerCurrency drawerCurrency = 
                cashDrawerCurrencyRepository.findByDrawerAndCurrency(drawer, creditor.getCurrency())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "CashDrawerCurrency not found for Drawer: " + drawer.getId()
                            + ", Currency: " + currencyId));
            
            // Decrease drawer balance (paying out)
            cashDrawerService.updateDrawerCurrencyBalance(drawerCurrency, roundedPaymentAmount, false);
            
            // Create cash movement record
            CashMovement cashMovement = new CashMovement();
            cashMovement.setDrawer(drawer);
            cashMovement.setMovementType(CashMovementType.AP);
            cashMovement.setReferenceType("CREDITOR_PAYMENT");
            cashMovement.setReferenceId(creditor.getId());
            cashMovement.setAmount(roundedPaymentAmount);
            cashMovement.setNote("Payment to " + creditor.getName() + 
                (request.getNotes() != null ? " - " + request.getNotes() : ""));
            cashMovement.setCreatedBy(user);
            cashMovementRepository.save(cashMovement);
        }

        // Update bank account balance if paid from bank
        if (request.getBankAccountId() != null) {
            BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", request.getBankAccountId()));
            
            // Decrease bank account balance (paying out)
            BigDecimal newBalance = bankAccount.getCurrentBalance().subtract(roundedPaymentAmount);
            bankAccount.setCurrentBalance(newBalance);
            bankAccountRepository.save(bankAccount);
        }

        // Create journal entry for payment
        JournalEntry paymentEntry = journalEntryService.createCreditorPaymentEntry(
            creditor, roundedPaymentAmount, request.getDrawerId(), request.getBankAccountId(), user);
        creditor.setPaymentEntry(paymentEntry);

        creditor = creditorRepository.save(creditor);
        return mapToResponse(creditor);
    }

    private CreditorResponse mapToResponse(Creditor creditor) {
        CreditorResponse response = new CreditorResponse();
        response.setId(creditor.getId());
        response.setName(creditor.getName());
        response.setContactInfo(creditor.getContactInfo());
        response.setAmount(creditor.getAmount());
        response.setCurrencyId(creditor.getCurrency().getId());
        response.setCurrencyCode(creditor.getCurrency().getCode());
        if (creditor.getAccount() != null) {
            response.setAccountId(creditor.getAccount().getId());
            response.setAccountCode(creditor.getAccount().getCode());
            response.setAccountName(creditor.getAccount().getName());
        }
        response.setReason(creditor.getReason());
        response.setDescription(creditor.getDescription());
        response.setStatus(creditor.getStatus());
        response.setDueDate(creditor.getDueDate());
        response.setPaidAmount(creditor.getPaidAmount() != null ? creditor.getPaidAmount() : BigDecimal.ZERO);
        response.setOutstandingAmount(creditor.getAmount().subtract(
                creditor.getPaidAmount() != null ? creditor.getPaidAmount() : BigDecimal.ZERO));
        response.setCreatedById(creditor.getCreatedBy().getId());
        response.setCreatedByName(creditor.getCreatedBy().getName());
        response.setCreatedAt(creditor.getCreatedAt());
        response.setUpdatedAt(creditor.getUpdatedAt());

        if (creditor.getEntry() != null) {
            response.setEntryId(creditor.getEntry().getId());
        }
        if (creditor.getPaymentEntry() != null) {
            response.setPaymentEntryId(creditor.getPaymentEntry().getId());
        }

        return response;
    }
}
