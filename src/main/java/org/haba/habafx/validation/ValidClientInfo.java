package org.haba.habafx.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ClientInfoValidator.class)
@Documented
public @interface ValidClientInfo {
    String message() default "Either clientId or clientInfo must be provided";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}

