package com.fabioluisaf.starter.erro;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = CodigoDeTeste.Validador.class)
@interface CodigoDeTeste {

  String message() default "CODIGO_PERSONALIZADO";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};

  class Validador implements ConstraintValidator<CodigoDeTeste, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext contexto) {
      return valor == null || !valor.equals("invalido");
    }
  }
}
