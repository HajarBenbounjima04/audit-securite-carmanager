package com.alan.binu.domain;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.event.ValidatingRepositoryEventListener;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;

@Configuration
public class CarValidationConfiguration implements RepositoryRestConfigurer {

  private final CarBeanValidator carBeanValidator;

  public CarValidationConfiguration(CarBeanValidator carBeanValidator) {
    this.carBeanValidator = carBeanValidator;
  }

  @Bean(name = "beforeSaveCarValidator")
  public CarBeanValidator beforeSaveCarValidator(CarBeanValidator validator) {
    return validator;
  }

  @Override
  public void configureValidatingRepositoryEventListener(
      ValidatingRepositoryEventListener listener) {
    listener.addValidator("beforeCreate", carBeanValidator);
    listener.addValidator("beforeSave", carBeanValidator);
  }
}
