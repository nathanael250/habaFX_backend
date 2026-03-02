package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateAccountRequest;
import org.haba.habafx.dto.requests.UpdateAccountRequest;
import org.haba.habafx.dto.responses.AccountResponse;
import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.Currency;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.CurrencyRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AccountService {

    private final AccountRepository accountRepository;
    private final CurrencyRepository currencyRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public AccountService(AccountRepository accountRepository,
                         CurrencyRepository currencyRepository,
                         ModelMapper modelMapper) {
        this.accountRepository = accountRepository;
        this.currencyRepository = currencyRepository;
        this.modelMapper = modelMapper;
    }

    public AccountResponse createAccount(CreateAccountRequest request) {
        if (accountRepository.existsByCode(request.getCode())) {
            throw new ValidationException("Account code already exists");
        }

        Account account = modelMapper.map(request, Account.class);

        if (request.getParentId() != null) {
            Account parent = accountRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Account", request.getParentId()));
            account.setParent(parent);
        }

        if (request.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(request.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));
            account.setCurrency(currency);
        }

        account = accountRepository.save(account);
        return mapToResponse(account);
    }

    public AccountResponse getAccountById(Integer id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
        return mapToResponse(account);
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public AccountResponse updateAccount(Integer id, UpdateAccountRequest request) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));

        // Check if code is being changed and if new code already exists
        if (request.getCode() != null && !request.getCode().equals(account.getCode())) {
            if (accountRepository.existsByCodeAndIdNot(request.getCode(), id)) {
                throw new ValidationException("Account code already exists");
            }
            account.setCode(request.getCode());
        }

        // Update fields if provided
        if (request.getName() != null) {
            account.setName(request.getName());
        }
        if (request.getCategory() != null) {
            account.setCategory(request.getCategory());
        }
        if (request.getParentId() != null) {
            Account parent = accountRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent Account", request.getParentId()));
            account.setParent(parent);
        } else if (request.getParentId() == null && account.getParent() != null) {
            // Allow clearing parent by sending null explicitly
            account.setParent(null);
        }
        if (request.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(request.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));
            account.setCurrency(currency);
        } else if (request.getCurrencyId() == null && account.getCurrency() != null) {
            // Allow clearing currency by sending null explicitly
            account.setCurrency(null);
        }
        if (request.getIsPostable() != null) {
            account.setIsPostable(request.getIsPostable());
        }
        if (request.getIsActive() != null) {
            account.setIsActive(request.getIsActive());
        }

        account = accountRepository.save(account);
        return mapToResponse(account);
    }

    public Account getEntityById(Integer id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account", id));
    }

    private AccountResponse mapToResponse(Account account) {
        AccountResponse response = modelMapper.map(account, AccountResponse.class);
        if (account.getParent() != null) {
            response.setParentId(account.getParent().getId());
            response.setParentCode(account.getParent().getCode());
        }
        if (account.getCurrency() != null) {
            response.setCurrencyId(account.getCurrency().getId());
            response.setCurrencyCode(account.getCurrency().getCode());
        }
        return response;
    }
}


