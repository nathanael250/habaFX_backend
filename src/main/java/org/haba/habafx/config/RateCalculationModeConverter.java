package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.RateCalculationMode;

@Converter(autoApply = true)
public class RateCalculationModeConverter extends CaseInsensitiveEnumConverter<RateCalculationMode> {
    public RateCalculationModeConverter() {
        super(RateCalculationMode.class);
    }
}

