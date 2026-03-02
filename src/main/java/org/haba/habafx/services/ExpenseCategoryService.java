package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateExpenseCategoryRequest;
import org.haba.habafx.dto.responses.ExpenseCategoryResponse;
import org.haba.habafx.entities.Account;
import org.haba.habafx.entities.ExpenseCategory;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.AccountRepository;
import org.haba.habafx.repositories.ExpenseCategoryRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExpenseCategoryService {
    private final ExpenseCategoryRepository expenseCategoryRepository;
    private final AccountRepository accountRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public ExpenseCategoryService(ExpenseCategoryRepository expenseCategoryRepository,
                                 AccountRepository accountRepository,
                                 ModelMapper modelMapper) {
        this.expenseCategoryRepository = expenseCategoryRepository;
        this.accountRepository = accountRepository;
        this.modelMapper = modelMapper;
    }

    public ExpenseCategoryResponse createExpenseCategory(CreateExpenseCategoryRequest request) {
        if (expenseCategoryRepository.existsByName(request.getName())) {
            throw new ValidationException("Expense category with this name already exists");
        }

        Account account = accountRepository.findById(request.getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account", request.getAccountId()));

        ExpenseCategory category = new ExpenseCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setAccount(account);
        category.setIsActive(request.getIsActive() != null ? request.getIsActive() : true);

        category = expenseCategoryRepository.save(category);
        return mapToResponse(category);
    }

    public ExpenseCategoryResponse getExpenseCategoryById(Integer id) {
        ExpenseCategory category = expenseCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseCategory", id));
        return mapToResponse(category);
    }

    public List<ExpenseCategoryResponse> getAllExpenseCategories() {
        return expenseCategoryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ExpenseCategoryResponse> getActiveExpenseCategories() {
        return expenseCategoryRepository.findByIsActiveTrue().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ExpenseCategory getEntityById(Integer id) {
        return expenseCategoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ExpenseCategory", id));
    }

    private ExpenseCategoryResponse mapToResponse(ExpenseCategory category) {
        ExpenseCategoryResponse response = modelMapper.map(category, ExpenseCategoryResponse.class);
        response.setAccountId(category.getAccount().getId());
        response.setAccountCode(category.getAccount().getCode());
        response.setAccountName(category.getAccount().getName());
        return response;
    }
}

