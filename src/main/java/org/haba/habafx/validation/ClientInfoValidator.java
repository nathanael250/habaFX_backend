package org.haba.habafx.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.haba.habafx.dto.requests.BuyCurrencyRequest;
import org.haba.habafx.dto.requests.SellCurrencyRequest;

public class ClientInfoValidator implements ConstraintValidator<ValidClientInfo, Object> {

    @Override
    public void initialize(ValidClientInfo constraintAnnotation) {
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) {
            return false;
        }

        Integer clientId = null;
        Object clientInfo = null;

        if (value instanceof BuyCurrencyRequest) {
            BuyCurrencyRequest request = (BuyCurrencyRequest) value;
            clientId = request.getClientId();
            clientInfo = request.getClientInfo();
        } else if (value instanceof SellCurrencyRequest) {
            SellCurrencyRequest request = (SellCurrencyRequest) value;
            clientId = request.getClientId();
            clientInfo = request.getClientInfo();
        }

        // Either clientId or clientInfo must be provided, but not both
        boolean hasClientId = clientId != null;
        boolean hasClientInfo = clientInfo != null;

        if (!hasClientId && !hasClientInfo) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Either clientId or clientInfo must be provided")
                    .addConstraintViolation();
            return false;
        }

        if (hasClientId && hasClientInfo) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("Cannot provide both clientId and clientInfo. Use one or the other")
                    .addConstraintViolation();
            return false;
        }

        return true;
    }
}

