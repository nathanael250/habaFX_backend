package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.DayCloseStatus;

@Converter(autoApply = true)
public class DayCloseStatusConverter extends CaseInsensitiveEnumConverter<DayCloseStatus> {
    public DayCloseStatusConverter() {
        super(DayCloseStatus.class);
    }
}

