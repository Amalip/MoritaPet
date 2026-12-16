package com.moritasoft.morita_pet_crm_api.utils.validation;

import com.moritasoft.morita_pet_crm_api.utils.ApiMessages;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = {})
@Target({
    ElementType.FIELD,
    ElementType.METHOD,
    ElementType.PARAMETER,
    ElementType.ANNOTATION_TYPE,
    ElementType.TYPE_USE
})
@Retention(RetentionPolicy.RUNTIME)
@NotBlank(message = ApiMessages.PHONE_REQUIRED)
@Size(max = 30, message = ApiMessages.PHONE_TOO_LONG)
@Pattern(
    regexp = "^\\+?[1-9]\\d{7,14}$",
    message = ApiMessages.PHONE_INVALID
)
public @interface PhoneNumber {
    String message() default ApiMessages.PHONE_GENERIC;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
} 
