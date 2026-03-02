package org.haba.habafx.config;

import jakarta.persistence.AttributeConverter;

/**
 * Base class for case-insensitive enum converters.
 * Converts Java enum (UPPERCASE) to database (lowercase) and vice versa.
 */
public abstract class CaseInsensitiveEnumConverter<T extends Enum<T>> implements AttributeConverter<T, String> {
    
    private final Class<T> enumClass;

    protected CaseInsensitiveEnumConverter(Class<T> enumClass) {
        this.enumClass = enumClass;
    }

    @Override
    public String convertToDatabaseColumn(T attribute) {
        if (attribute == null) {
            return null;
        }
        return attribute.name().toLowerCase();
    }

    @Override
    public T convertToEntityAttribute(String dbData) {
        if (dbData == null) {
            return null;
        }
        try {
            // Try exact match first (uppercase)
            return Enum.valueOf(enumClass, dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            // If that fails, try case-insensitive search
            for (T enumValue : enumClass.getEnumConstants()) {
                if (enumValue.name().equalsIgnoreCase(dbData)) {
                    return enumValue;
                }
            }
            throw new IllegalArgumentException("Unknown enum value: " + dbData + " for enum class: " + enumClass.getName());
        }
    }
}

