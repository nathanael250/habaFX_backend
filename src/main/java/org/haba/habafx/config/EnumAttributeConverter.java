package org.haba.habafx.config;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Generic converter for case-insensitive enum mapping.
 * This allows database to have lowercase enum values while Java uses uppercase constants.
 */
@Converter(autoApply = false)
public class EnumAttributeConverter<T extends Enum<T>> implements AttributeConverter<T, String> {
    
    private final Class<T> enumClass;

    public EnumAttributeConverter(Class<T> enumClass) {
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
            // Try exact match first
            return Enum.valueOf(enumClass, dbData.toUpperCase());
        } catch (IllegalArgumentException e) {
            // If exact match fails, try case-insensitive search
            for (T enumValue : enumClass.getEnumConstants()) {
                if (enumValue.name().equalsIgnoreCase(dbData)) {
                    return enumValue;
                }
            }
            throw new IllegalArgumentException("Unknown enum value: " + dbData + " for enum class: " + enumClass.getName());
        }
    }
}

