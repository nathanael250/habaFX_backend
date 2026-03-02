package org.haba.habafx.exceptions;

public class PeriodLockedException extends BusinessException {
    public PeriodLockedException(String period) {
        super(String.format("Accounting period %s is locked and cannot be modified", period));
    }
}


