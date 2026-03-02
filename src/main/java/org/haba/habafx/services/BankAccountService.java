package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateBankAccountRequest;
import org.haba.habafx.dto.responses.BankAccountResponse;
import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.BankAccount;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.entities.User;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.BankAccountRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.haba.habafx.repositories.UserRepository;
import org.haba.habafx.services.JournalEntryService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BankAccountService {
    private final BankAccountRepository bankAccountRepository;
    private final AccountRepository accountRepository;
    private final CurrencyRepository currencyRepository;
    private final UserRepository userRepository;
    private final JournalEntryService journalEntryService;
    private final ModelMapper modelMapper;

    @Autowired
    public BankAccountService(BankAccountRepository bankAccountRepository,
                             AccountRepository accountRepository,
                             CurrencyRepository currencyRepository,
                             UserRepository userRepository,
                             JournalEntryService journalEntryService,
                             ModelMapper modelMapper) {
        this.bankAccountRepository = bankAccountRepository;
        this.accountRepository = accountRepository;
        this.currencyRepository = currencyRepository;
        this.userRepository = userRepository;
        this.journalEntryService = journalEntryService;
        this.modelMapper = modelMapper;
    }

    public BankAccountResponse createBankAccount(CreateBankAccountRequest request, Integer createdById) {
        if (bankAccountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new ValidationException("Bank account number already exists");
        }

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", request.getAccountId()));

        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        BankAccount bankAccount = new BankAccount();
        bankAccount.setAccount(account);
        bankAccount.setBankName(request.getBankName());
        bankAccount.setBranch(request.getBranch());
        bankAccount.setAccountNumber(request.getAccountNumber());
        bankAccount.setAccountType(request.getAccountType());
        bankAccount.setCurrency(currency);
        bankAccount.setOpeningBalance(request.getOpeningBalance());
        bankAccount.setCurrentBalance(request.getOpeningBalance());

        bankAccount = bankAccountRepository.save(bankAccount);

        // Create journal entry for opening balance if > 0
        if (request.getOpeningBalance() != null && request.getOpeningBalance().compareTo(BigDecimal.ZERO) > 0) {
            User createdBy = userRepository.findById(createdById)
                    .orElseThrow(() -> new ResourceNotFoundException("User", createdById));
            journalEntryService.createBankAccountOpeningBalanceEntry(bankAccount, request.getOpeningBalance(), createdBy);
        }

        return mapToResponse(bankAccount);
    }

    public BankAccountResponse getBankAccountById(Integer id) {
        BankAccount bankAccount = bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", id));
        return mapToResponse(bankAccount);
    }

    public List<BankAccountResponse> getAllBankAccounts() {
        return bankAccountRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<BankAccountResponse> getActiveBankAccounts() {
        return bankAccountRepository.findByStatus(org.haba.habafx.enums.BankAccountStatus.ACTIVE).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public BankAccount getEntityById(Integer id) {
        return bankAccountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", id));
    }

    public void updateBalance(Integer bankAccountId, java.math.BigDecimal amount, boolean isDebit) {
        BankAccount bankAccount = bankAccountRepository.findById(bankAccountId)
                .orElseThrow(() -> new ResourceNotFoundException("BankAccount", bankAccountId));

        if (isDebit) {
            bankAccount.setCurrentBalance(bankAccount.getCurrentBalance().add(amount));
        } else {
            bankAccount.setCurrentBalance(bankAccount.getCurrentBalance().subtract(amount));
        }

        bankAccountRepository.save(bankAccount);
    }

    private BankAccountResponse mapToResponse(BankAccount bankAccount) {
        BankAccountResponse response = modelMapper.map(bankAccount, BankAccountResponse.class);
        response.setAccountId(bankAccount.getAccount().getId());
        response.setAccountCode(bankAccount.getAccount().getCode());
        response.setAccountName(bankAccount.getAccount().getName());
        response.setCurrencyId(bankAccount.getCurrency().getId());
        response.setCurrencyCode(bankAccount.getCurrency().getCode());
        return response;
    }
}

