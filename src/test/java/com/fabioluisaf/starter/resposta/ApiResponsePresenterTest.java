package com.fabioluisaf.starter.resposta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.fabioluisaf.starter.config.ApiProperties;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class ApiResponsePresenterTest {

  private static final Instant AGORA = Instant.parse("2026-12-18T12:00:00Z");

  private final ApiResponsePresenter presenter =
      new ApiResponsePresenter(
          new ApiProperties("1.2.3", null), Clock.fixed(AGORA, ZoneOffset.UTC));

  @AfterEach
  void limpar() {
    RequestContextHolder.resetRequestAttributes();
  }

  @Test
  void apresentaDadosComVersaoESemPaginacao() {
    final var resposta = presenter.apresentar("dados");

    assertEquals(new ApiResponse<>("dados", "1.2.3", null), resposta);
  }

  @Test
  void apresentaPaginaComOsDadosDaPaginacao() {
    final var pagina = new PageImpl<>(List.of("a", "b"), PageRequest.of(1, 2), 5);

    final var resposta = presenter.apresentarPagina(pagina);

    assertEquals(List.of("a", "b"), resposta.dados());
    assertEquals(new DadosPage(1, 2, 5, 3), resposta.paginacao());
  }

  @Test
  void apresentaErroComInstanteDoRelogio() {
    final var resposta = presenter.apresentarErro(HttpStatus.CONFLICT, "CONFLITO", "/x");

    assertEquals(new ErroResponse(409, "CONFLITO", "/x", AGORA, List.of()), resposta.dados());
  }

  @Test
  void criadoApontaParaORecursoNovo() {
    final var id = UUID.randomUUID();

    RequestContextHolder.setRequestAttributes(
        new ServletRequestAttributes(new MockHttpServletRequest("POST", "/itens")));

    final var resposta = presenter.apresentarCriado(id, "dados");

    assertEquals(HttpStatus.CREATED, resposta.getStatusCode());
    assertEquals("http://localhost/itens/" + id, resposta.getHeaders().getLocation().toString());
    assertNull(resposta.getBody().paginacao());
  }
}
