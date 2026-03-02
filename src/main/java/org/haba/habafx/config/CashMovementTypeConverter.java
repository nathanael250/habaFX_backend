package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.CashMovementType;

@Converter(autoApply = true)
public class CashMovementTypeConverter extends CaseInsensitiveEnumConverter<CashMovementType> {
    public CashMovementTypeConverter() {
        super(CashMovementType.class);
    }
}

