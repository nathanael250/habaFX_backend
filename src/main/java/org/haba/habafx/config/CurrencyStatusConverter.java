package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.CurrencyStatus;

/**
 * Converter for CurrencyStatus enum to handle case-insensitive database values.
 * Database may have lowercase values like "active" while Java enum uses "ACTIVE".
 */
@Converter(autoApply = true)
public class CurrencyStatusConverter extends CaseInsensitiveEnumConverter<CurrencyStatus> {
    public CurrencyStatusConverter() {
        super(CurrencyStatus.class);
    }
}

