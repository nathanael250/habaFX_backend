package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.AccountCategory;

@Converter(autoApply = true)
public class AccountCategoryConverter extends CaseInsensitiveEnumConverter<AccountCategory> {
    public AccountCategoryConverter() {
        super(AccountCategory.class);
    }
}

