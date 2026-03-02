package org.haba.habafx.config;

import jakarta.persistence.Converter;
import org.haba.habafx.enums.DrawerStatus;

@Converter(autoApply = true)
public class DrawerStatusConverter extends CaseInsensitiveEnumConverter<DrawerStatus> {
    public DrawerStatusConverter() {
        super(DrawerStatus.class);
    }
}

