package org.haba.habafx.services;

import org.haba.habafx.dto.requests.CreateExpenseRequest;
import org.haba.habafx.dto.requests.UpdateExpenseRequest;
import org.haba.habafx.dto.responses.ExpenseResponse;
import org.haba.habafx.entities.*;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.exceptions.ValidationException;
import org.haba.habafx.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ExpenseService {

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private ExpenseCategoryRepository expenseCategoryRepository;

    @Autowired
    private CurrencyRepository currencyRepository;

    @Autowired
    private CashDrawerRepository cashDrawerRepository;

    @Autowired
    private BankAccountRepository bankAccountRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JournalEntryService journalEntryService;

    public List<ExpenseResponse> getAllExpenses() {
        return expenseRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ExpenseResponse getExpenseById(Integer id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
        return mapToResponse(expense);
    }

    public List<ExpenseResponse> getExpensesByDate(LocalDate date) {
        return expenseRepository.findByExpenseDate(date).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ExpenseResponse> getExpensesByDateRange(LocalDate startDate, LocalDate endDate) {
        return expenseRepository.findByExpenseDateBetween(startDate, endDate).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ExpenseResponse createExpense(CreateExpenseRequest request, Integer createdById) {
        ExpenseCategory category = expenseCategoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Expense Category", request.getCategoryId()));

        Currency currency = currencyRepository.findById(request.getCurrencyId())
                .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));

        User createdBy = userRepository.findById(createdById)
                .orElseThrow(() -> new ResourceNotFoundException("User", createdById));

        Expense expense = new Expense();
        expense.setCategory(category);
        expense.setCurrency(currency);
        expense.setAmount(request.getAmount());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setPaymentMethod(request.getPaymentMethod());
        expense.setCreatedBy(createdBy);

        // Set drawer if payment method is CASH
        if (request.getDrawerId() != null) {
            CashDrawer drawer = cashDrawerRepository.findById(request.getDrawerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cash Drawer", request.getDrawerId()));
            expense.setDrawer(drawer);
        }

        // Set bank account if payment method is BANK_TRANSFER
        if (request.getBankAccountId() != null) {
            BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bank Account", request.getBankAccountId()));
            expense.setBankAccount(bankAccount);
        }

        expense = expenseRepository.save(expense);

        // Create journal entry and mark as posted (no draft)
        JournalEntry entry = journalEntryService.createExpenseEntry(expense, createdBy);
        expense.setEntry(entry);
        expense = expenseRepository.save(expense);
        return mapToResponse(expense);
    }

    public ExpenseResponse updateExpense(Integer id, UpdateExpenseRequest request) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));

        if (request.getCategoryId() != null) {
            ExpenseCategory category = expenseCategoryRepository.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Expense Category", request.getCategoryId()));
            expense.setCategory(category);
        }

        if (request.getCurrencyId() != null) {
            Currency currency = currencyRepository.findById(request.getCurrencyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Currency", request.getCurrencyId()));
            expense.setCurrency(currency);
        }

        if (request.getAmount() != null) {
            expense.setAmount(request.getAmount());
        }

        if (request.getDescription() != null) {
            expense.setDescription(request.getDescription());
        }

        if (request.getExpenseDate() != null) {
            expense.setExpenseDate(request.getExpenseDate());
        }

        if (request.getPaymentMethod() != null) {
            expense.setPaymentMethod(request.getPaymentMethod());
        }

        if (request.getDrawerId() != null) {
            CashDrawer drawer = cashDrawerRepository.findById(request.getDrawerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Cash Drawer", request.getDrawerId()));
            expense.setDrawer(drawer);
        }

        if (request.getBankAccountId() != null) {
            BankAccount bankAccount = bankAccountRepository.findById(request.getBankAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Bank Account", request.getBankAccountId()));
            expense.setBankAccount(bankAccount);
        }

        expense = expenseRepository.save(expense);
        return mapToResponse(expense);
    }

    public void deleteExpense(Integer id) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", id));
        expenseRepository.delete(expense);
    }

    private ExpenseResponse mapToResponse(Expense expense) {
        ExpenseResponse response = new ExpenseResponse();
        response.setId(expense.getId());
        response.setCategoryId(expense.getCategory().getId());
        response.setCategoryName(expense.getCategory().getName());
        response.setAmount(expense.getAmount());
        response.setCurrencyId(expense.getCurrency().getId());
        response.setCurrencyCode(expense.getCurrency().getCode());
        response.setDescription(expense.getDescription());
        response.setExpenseDate(expense.getExpenseDate());
        response.setPaymentMethod(expense.getPaymentMethod());
        response.setCreatedById(expense.getCreatedBy().getId());
        response.setCreatedByName(expense.getCreatedBy().getName());
        response.setCreatedAt(expense.getCreatedAt());

        if (expense.getDrawer() != null) {
            response.setDrawerId(expense.getDrawer().getId());
        }

        if (expense.getBankAccount() != null) {
            response.setBankAccountId(expense.getBankAccount().getId());
        }

        if (expense.getEntry() != null) {
            response.setEntryId(expense.getEntry().getId());
        }

        return response;
    }
}
