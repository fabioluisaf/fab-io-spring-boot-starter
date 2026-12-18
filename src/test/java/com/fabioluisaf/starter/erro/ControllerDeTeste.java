package com.fabioluisaf.starter.erro;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.data.core.TypeInformation;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class ControllerDeTeste {

  @GetMapping("/negocio")
  void negocio() {
    throw new ConflitoDeTeste();
  }

  @GetMapping("/inexistente")
  void inexistente() {
    throw new EntityNotFoundException();
  }

  @GetMapping("/inesperado")
  void inesperado() {
    throw new IllegalStateException("detalhe sensivel");
  }

  @GetMapping("/ordenacao")
  void ordenacao() {
    throw new PropertyReferenceException("inexistente", TypeInformation.of(Corpo.class), List.of());
  }

  @GetMapping("/itens/{id}")
  String item(@PathVariable Integer id) {
    return "ok";
  }

  @PostMapping("/corpo")
  void corpo(@Valid @RequestBody Corpo corpo) {}

  record Corpo(
      @NotBlank String nome,
      @NotNull @Min(1) Integer quantidade,
      @Size(max = 3) String sigla,
      @CodigoDeTeste String codigo,
      LocalDate data,
      boolean confirmado) {

    @AssertTrue(message = "CONFIRMACAO_OBRIGATORIA")
    boolean isConfirmacaoValida() {
      return confirmado;
    }

    @AssertTrue(message = "uma frase qualquer")
    boolean isFraseValida() {
      return !"frase".equals(nome);
    }
  }

  static class ConflitoDeTeste extends NegocioException {

    ConflitoDeTeste() {
      super(HttpStatus.CONFLICT, "CONFLITO_DE_TESTE");
    }
  }
}
