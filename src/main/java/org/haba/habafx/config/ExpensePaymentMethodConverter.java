package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.ExpensePaymentMethod;

@Converter(autoApply = true)
public class ExpensePaymentMethodConverter extends CaseInsensitiveEnumConverter<ExpensePaymentMethod> {
    public ExpensePaymentMethodConverter() {
        super(ExpensePaymentMethod.class);
    }
}

