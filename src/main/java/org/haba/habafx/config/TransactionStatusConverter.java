package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.TransactionStatus;

@Converter(autoApply = true)
public class TransactionStatusConverter extends CaseInsensitiveEnumConverter<TransactionStatus> {
    public TransactionStatusConverter() {
        super(TransactionStatus.class);
    }
}

