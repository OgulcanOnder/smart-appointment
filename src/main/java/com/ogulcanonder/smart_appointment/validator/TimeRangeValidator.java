package com.ogulcanonder.smart_appointment.validator;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalTime;

public class TimeRangeValidator implements ConstraintValidator<ValidTimeRange, TimeRange> {
    private boolean allowEqual;

    @Override
    public void initialize(ValidTimeRange constraintAnnotation) {
        this.allowEqual = constraintAnnotation.allowEqual();
    }

    @Override
    public boolean isValid(TimeRange value, ConstraintValidatorContext context) {
        LocalTime startTime = value.startTime();
        LocalTime endTime = value.endTime();

        boolean valid = allowEqual ? !endTime.isBefore(startTime) : endTime.isAfter(startTime);
        if (!valid) {
            context.disableDefaultConstraintViolation();
            String validationMessage = startTime.equals(endTime) ? "The start time and end time cannot be the same."
                    : "The end time cannot be earlier than the start time.";
            context.buildConstraintViolationWithTemplate(validationMessage)
                    .addPropertyNode("endTime")
                    .addConstraintViolation();
        }
        return valid;
    }
}
