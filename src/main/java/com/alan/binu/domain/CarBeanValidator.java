package com.alan.binu.domain;

import javax.validation.Validator;

import org.springframework.stereotype.Component;
import org.springframework.validation.Errors;

@Component("beforeCreateCarValidator")
public class CarBeanValidator implements org.springframework.validation.Validator {

  private final Validator validator;

  public CarBeanValidator(Validator validator) {
    this.validator = validator;
  }

  @Override
  public boolean supports(Class<?> clazz) {
    return Car.class.isAssignableFrom(clazz);
  }

  @Override
  public void validate(Object target, Errors errors) {
    validator.validate(target).forEach(violation ->
        errors.rejectValue(
            violation.getPropertyPath().toString(),
            violation.getMessageTemplate(),
            violation.getMessage()
        )
    );
  }
}
