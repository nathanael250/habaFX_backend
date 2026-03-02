package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.IdType;

@Converter(autoApply = true)
public class IdTypeConverter extends CaseInsensitiveEnumConverter<IdType> {
    public IdTypeConverter() {
        super(IdType.class);
    }
}

