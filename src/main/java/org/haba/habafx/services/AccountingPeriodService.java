package org.haba.habafx.services;

import org.haba.habafx.dto.responses.AccountingPeriodResponse;
import org.haba.habafx.entities.AccountingPeriod;
import org.haba.habafx.entities.User;
import org.haba.habafx.enums.PeriodStatus;
import org.haba.habafx.exceptions.BusinessException;
import org.haba.habafx.exceptions.PeriodLockedException;
import org.haba.habafx.exceptions.ResourceNotFoundException;
import org.haba.habafx.repositories.AccountingPeriodRepository;
import org.haba.habafx.repositories.UserRepository;
import org.haba.habafx.utils.PeriodUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AccountingPeriodService {

    private final AccountingPeriodRepository periodRepository;
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;

    @Autowired
    public AccountingPeriodService(AccountingPeriodRepository periodRepository,
                                   UserRepository userRepository,
                                   ModelMapper modelMapper) {
        this.periodRepository = periodRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    public AccountingPeriodResponse createOrGetPeriod(String period) {
        if (!PeriodUtils.isValidPeriod(period)) {
            throw new BusinessException("Invalid period format. Expected YYYY-MM");
        }

        return periodRepository.findByPeriod(period)
                .map(this::mapToResponse)
                .orElseGet(() -> {
                    AccountingPeriod newPeriod = new AccountingPeriod();
                    newPeriod.setPeriod(period);
                    newPeriod.setStatus(PeriodStatus.OPEN);
                    newPeriod = periodRepository.save(newPeriod);
                    return mapToResponse(newPeriod);
                });
    }

    public AccountingPeriodResponse lockPeriod(String period, Integer lockedById) {
        AccountingPeriod accountingPeriod = periodRepository.findByPeriod(period)
                .orElseThrow(() -> new ResourceNotFoundException("AccountingPeriod with period " + period + " not found"));

        if (accountingPeriod.getStatus() == PeriodStatus.LOCKED) {
            throw new BusinessException("Period is already locked");
        }

        User lockedBy = userRepository.findById(lockedById)
                .orElseThrow(() -> new ResourceNotFoundException("User", lockedById));

        accountingPeriod.setStatus(PeriodStatus.LOCKED);
        accountingPeriod.setLockedBy(lockedBy);
        accountingPeriod.setLockedAt(LocalDateTime.now());

        accountingPeriod = periodRepository.save(accountingPeriod);
        return mapToResponse(accountingPeriod);
    }

    public void validatePeriodNotLocked(String period) {
        AccountingPeriod accountingPeriod = periodRepository.findByPeriod(period)
                .orElse(null); // Period might not exist yet, which is OK

        if (accountingPeriod != null && accountingPeriod.getStatus() == PeriodStatus.LOCKED) {
            throw new PeriodLockedException(period);
        }
    }

    public AccountingPeriodResponse getPeriodByPeriod(String period) {
        AccountingPeriod accountingPeriod = periodRepository.findByPeriod(period)
                .orElseThrow(() -> new ResourceNotFoundException("AccountingPeriod with period " + period + " not found"));
        return mapToResponse(accountingPeriod);
    }

    public List<AccountingPeriodResponse> getAllPeriods() {
        return periodRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<AccountingPeriodResponse> getOpenPeriods() {
        return periodRepository.findByStatus(PeriodStatus.OPEN).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private AccountingPeriodResponse mapToResponse(AccountingPeriod period) {
        AccountingPeriodResponse response = modelMapper.map(period, AccountingPeriodResponse.class);
        if (period.getLockedBy() != null) {
            response.setLockedById(period.getLockedBy().getId());
            response.setLockedByName(period.getLockedBy().getName());
        }
        return response;
    }
}


