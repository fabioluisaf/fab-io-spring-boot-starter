package com.fabioluisaf.starter.resposta;

import com.fabioluisaf.starter.config.ApiProperties;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RequiredArgsConstructor
public class ApiResponsePresenter {

  private final ApiProperties apiProperties;
  private final Clock relogio;

  public <T> ApiResponse<T> apresentar(T dados) {
    return new ApiResponse<>(dados, apiProperties.versao(), null);
  }

  public <T> ResponseEntity<ApiResponse<T>> apresentarCriado(UUID id, T dados) {
    final var localizacao =
        ServletUriComponentsBuilder.fromCurrentRequestUri()
            .path("/{id}")
            .buildAndExpand(id)
            .toUri();

    return ResponseEntity.created(localizacao).body(apresentar(dados));
  }

  public ApiResponse<ErroResponse> apresentarErro(
      HttpStatusCode status, String codigo, String caminho) {
    return apresentarErro(status, codigo, caminho, List.of());
  }

  public ApiResponse<ErroResponse> apresentarErro(
      HttpStatusCode status, String codigo, String caminho, List<ErroValidacao> errosValidacao) {
    return apresentar(
        new ErroResponse(status.value(), codigo, caminho, Instant.now(relogio), errosValidacao));
  }

  public <T> ApiResponse<List<T>> apresentarPagina(Page<T> pagina) {
    final var paginacao =
        new DadosPage(
            pagina.getNumber(),
            pagina.getSize(),
            pagina.getTotalElements(),
            pagina.getTotalPages());

    return new ApiResponse<>(pagina.getContent(), apiProperties.versao(), paginacao);
  }
}
