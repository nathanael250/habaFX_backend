package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.BankAccountStatus;

@Converter(autoApply = true)
public class BankAccountStatusConverter extends CaseInsensitiveEnumConverter<BankAccountStatus> {
    public BankAccountStatusConverter() {
        super(BankAccountStatus.class);
    }
}

