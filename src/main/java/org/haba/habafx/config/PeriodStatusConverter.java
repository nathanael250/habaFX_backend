package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.PeriodStatus;

@Converter(autoApply = true)
public class PeriodStatusConverter extends CaseInsensitiveEnumConverter<PeriodStatus> {
    public PeriodStatusConverter() {
        super(PeriodStatus.class);
    }
}

