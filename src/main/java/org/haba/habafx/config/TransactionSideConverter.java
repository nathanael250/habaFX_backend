package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.TransactionSide;

@Converter(autoApply = true)
public class TransactionSideConverter extends CaseInsensitiveEnumConverter<TransactionSide> {
    public TransactionSideConverter() {
        super(TransactionSide.class);
    }
}

