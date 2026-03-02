package org.haba.habafx.services;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.haba.habafx.dto.requests.CreateDebtorRequest;
import org.haba.habafx.dto.requests.PayDebtorRequest;
import org.haba.habafx.dto.responses.DebtorResponse;
import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.BankAccount;
import org.haba.habafx.entities.CashDrawer;
import org.haba.habafx.entities.CashDrawerCurrency;
import org.haba.habafx.entities.CashMovement;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.Debtor;
import org.haba.habafx.entities.JournalEntry;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.ArApStatus;
import org.haba.habafx.enums.CashMovementType;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.DebtorRepository;
import org.haba.habafx.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DebtorService {

    @Autowired
    private DebtorRepository debtorRepository;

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

    public List<DebtorResponse> getAllDebtors() {
        return debtorRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public DebtorResponse getDebtorById(Integer id) {
        Debtor debtor = debtorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Debtor", id));
        return mapToResponse(debtor);
    }

    public DebtorResponse createDebtor(CreateDebtorRequest request, Integer createdById) {
        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdById));

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", request.getAccountId()));

        Debtor debtor = new Debtor();
        debtor.setClientName(request.getClientName());
        debtor.setCurrency(currency);
        debtor.setAccount(account);
        debtor.setAmount(request.getAmount());
        debtor.setReason(request.getReason());
        debtor.setDescription(request.getDescription());
        debtor.setDueDate(request.getDueDate());
        debtor.setStatus(ArApStatus.UNPAID);
        debtor.setPaidAmount(BigDecimal.ZERO);
        debtor.setCreatedBy(createdBy);

        debtor = debtorRepository.save(debtor);

        // Create journal entry automatically
        JournalEntry journalEntry = journalEntryService.createDebtorEntry(debtor, account, createdBy);
        debtor.setEntry(journalEntry);
        debtor = debtorRepository.save(debtor);

        return mapToResponse(debtor);
    }

    public void deleteDebtor(Integer id) {
        Debtor debtor = debtorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Debtor", id));
        debtorRepository.delete(debtor);
    }

    public DebtorResponse payDebtor(Integer id, PayDebtorRequest request, Integer userId) {
        Debtor debtor = debtorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Debtor", id));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        // Calculate outstanding amount
        BigDecimal currentPaid = debtor.getPaidAmount() != null ? debtor.getPaidAmount() : BigDecimal.ZERO;
        BigDecimal outstandingAmount = debtor.getAmount().subtract(currentPaid);

        // Validate payment amount
        if (request.getPaymentAmount().compareTo(outstandingAmount) > 0) {
            throw new ValidationException(
                String.format("Payment amount (%,.2f) cannot exceed outstanding amount (%,.2f)",
                    request.getPaymentAmount(), outstandingAmount));
        }

        // Round payment amount based on currency decimals
        BigDecimal roundedPaymentAmount = org.haba.habafx.utils.CurrencyUtils.round(
            request.getPaymentAmount(), debtor.getCurrency().getDecimals());

        // Update paid amount
        BigDecimal newPaidAmount = currentPaid.add(roundedPaymentAmount);
        debtor.setPaidAmount(newPaidAmount);

        // Update status
        if (newPaidAmount.compareTo(debtor.getAmount()) >= 0) {
            debtor.setStatus(ArApStatus.PAID);
        } else {
            debtor.setStatus(ArApStatus.PARTIAL);
        }

        // Update cash drawer balance if paid from drawer
        if (request.getDrawerId() != null) {
            CashDrawer drawer = cashDrawerRepository.findById(request.getDrawerId())
                .orElseThrow(() -> new ResourceNotFoundException("CashDrawer", request.getDrawerId()));

            Integer currencyId = debtor.getCurrency().getId();
            
            // Get drawer currency for this currency
            CashDrawerCurrency drawerCurrency = 
                cashDrawerCurrencyRepository.findByDrawerAndCurrency(drawer, debtor.getCurrency())
                    .orElseThrow(() -> new ResourceNotFoundException(
                        "CashDrawerCurrency not found for Drawer: " + drawer.getId()
                            + ", Currency: " + currencyId));
            
            // Increase drawer balance (receiving payment)
            cashDrawerService.updateDrawerCurrencyBalance(drawerCurrency, roundedPaymentAmount, true);
            
            // Create cash movement record
            CashMovement cashMovement = new CashMovement();
            cashMovement.setDrawer(drawer);
            cashMovement.setMovementType(CashMovementType.AR);
            cashMovement.setReferenceType("DEBTOR_PAYMENT");
            cashMovement.setReferenceId(debtor.getId());
            cashMovement.setAmount(roundedPaymentAmount);
            cashMovement.setNote("Payment received from " + debtor.getClientName() + 
                (request.getNotes() != null ? " - " + request.getNotes() : ""));
            cashMovement.setCreatedBy(user);
            cashMovementRepository.save(cashMovement);
        }

        // Update bank account balance if paid from bank
        if (request.getBankAccountId() != null) {
            BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", request.getBankAccountId()));
            
            // Increase bank account balance (receiving payment)
            BigDecimal newBalance = bankAccount.getCurrentBalance().add(roundedPaymentAmount);
            bankAccount.setCurrentBalance(newBalance);
            bankAccountRepository.save(bankAccount);
        }

        // Create journal entry for payment
        JournalEntry paymentEntry = journalEntryService.createDebtorPaymentEntry(
            debtor, roundedPaymentAmount, request.getDrawerId(), request.getBankAccountId(), user);
        debtor.setPaymentEntry(paymentEntry);

        debtor = debtorRepository.save(debtor);
        return mapToResponse(debtor);
    }

    private DebtorResponse mapToResponse(Debtor debtor) {
        DebtorResponse response = new DebtorResponse();
        response.setId(debtor.getId());
        response.setClientName(debtor.getClientName());
        response.setAmount(debtor.getAmount());
        response.setCurrencyId(debtor.getCurrency().getId());
        response.setCurrencyCode(debtor.getCurrency().getCode());
        if (debtor.getAccount() != null) {
            response.setAccountId(debtor.getAccount().getId());
            response.setAccountCode(debtor.getAccount().getCode());
            response.setAccountName(debtor.getAccount().getName());
        }
        response.setReason(debtor.getReason());
        response.setDescription(debtor.getDescription());
        response.setStatus(debtor.getStatus());
        response.setDueDate(debtor.getDueDate());
        response.setPaidAmount(debtor.getPaidAmount() != null ? debtor.getPaidAmount() : BigDecimal.ZERO);
        response.setOutstandingAmount(debtor.getAmount().subtract(
                debtor.getPaidAmount() != null ? debtor.getPaidAmount() : BigDecimal.ZERO));
        response.setCreatedById(debtor.getCreatedBy().getId());
        response.setCreatedByName(debtor.getCreatedBy().getName());
        response.setCreatedAt(debtor.getCreatedAt());
        response.setUpdatedAt(debtor.getUpdatedAt());

        if (debtor.getEntry() != null) {
            response.setEntryId(debtor.getEntry().getId());
        }
        if (debtor.getPaymentEntry() != null) {
            response.setPaymentEntryId(debtor.getPaymentEntry().getId());
        }

        return response;
    }
}
