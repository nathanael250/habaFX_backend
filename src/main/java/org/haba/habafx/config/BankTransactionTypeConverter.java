package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.BankTransactionType;

@Converter(autoApply = true)
public class BankTransactionTypeConverter extends CaseInsensitiveEnumConverter<BankTransactionType> {
    public BankTransactionTypeConverter() {
        super(BankTransactionType.class);
    }
}

