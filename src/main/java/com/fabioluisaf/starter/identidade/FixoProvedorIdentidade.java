package com.fabioluisaf.starter.identidade;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import java.util.Optional;

public class FixoProvedorIdentidade implements ProvedorIdentidade {

  public static final String PROVEDOR = "fixo";

  private final Optional<IdentidadeExterna> identidade;

  public FixoProvedorIdentidade(IdentidadeProperties properties) {
    final var sujeito = properties.fixo().sujeito();

    if (sujeito == null || sujeito.isBlank()) {
      throw new IllegalStateException(
          "Defina api.identidade.fixo.sujeito para usar o provedor de identidade fixo");
    }

    final var normalizado = sujeito.trim().toLowerCase(Locale.ROOT);
    final var nome = properties.fixo().nome();

    identidade =
        Optional.of(
            new IdentidadeExterna(
                PROVEDOR, normalizado, nome == null || nome.isBlank() ? normalizado : nome.trim()));
  }

  @Override
  public Optional<IdentidadeExterna> identificar(HttpServletRequest request) {
    return identidade;
  }
}
