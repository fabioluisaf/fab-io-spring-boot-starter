package com.fabioluisaf.starter.erro;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class NegocioException extends RuntimeException {

  private final HttpStatus status;

  protected NegocioException(HttpStatus status, String codigo) {
    super(codigo);
    this.status = status;
  }
}
