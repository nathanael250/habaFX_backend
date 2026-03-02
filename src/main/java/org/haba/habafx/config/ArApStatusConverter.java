package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.ArApStatus;

@Converter(autoApply = true)
public class ArApStatusConverter extends CaseInsensitiveEnumConverter<ArApStatus> {
    public ArApStatusConverter() {
        super(ArApStatus.class);
    }
}

