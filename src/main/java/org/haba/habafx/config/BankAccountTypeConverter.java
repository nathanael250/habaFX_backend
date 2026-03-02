package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.BankAccountType;

@Converter(autoApply = true)
public class BankAccountTypeConverter extends CaseInsensitiveEnumConverter<BankAccountType> {
    public BankAccountTypeConverter() {
        super(BankAccountType.class);
    }
}

