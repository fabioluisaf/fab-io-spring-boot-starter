package com.fabioluisaf.starter;

import static org.assertj.core.api.Assertions.assertThat;

import com.fabioluisaf.starter.config.ApiProperties;
import com.fabioluisaf.starter.config.ConfigAutoConfiguration;
import com.fabioluisaf.starter.config.VersaoNaInicializacao;
import com.fabioluisaf.starter.erro.ErroAutoConfiguration;
import com.fabioluisaf.starter.erro.GlobalExceptionHandler;
import com.fabioluisaf.starter.erro.NegocioExceptionHandler;
import com.fabioluisaf.starter.identidade.FixoProvedorIdentidade;
import com.fabioluisaf.starter.identidade.IdentidadeAutoConfiguration;
import com.fabioluisaf.starter.identidade.IdentidadeProperties;
import com.fabioluisaf.starter.identidade.ProvedorIdentidade;
import com.fabioluisaf.starter.identidade.TailscaleProvedorIdentidade;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import com.fabioluisaf.starter.resposta.RespostaAutoConfiguration;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

class AutoConfigurationTest {

  private static final AutoConfigurations TODAS =
      AutoConfigurations.of(
          ConfigAutoConfiguration.class,
          RespostaAutoConfiguration.class,
          ErroAutoConfiguration.class,
          IdentidadeAutoConfiguration.class);

  private final WebApplicationContextRunner web =
      new WebApplicationContextRunner().withConfiguration(TODAS);

  @Test
  void sobeTudoComOsPadroes() {
    web.run(contexto -> {
      assertThat(contexto).hasSingleBean(ApiResponsePresenter.class);
      assertThat(contexto).hasSingleBean(GlobalExceptionHandler.class);
      assertThat(contexto).hasSingleBean(NegocioExceptionHandler.class);
      assertThat(contexto).hasSingleBean(VersaoNaInicializacao.class);
      assertThat(contexto.getBean(ProvedorIdentidade.class))
          .isInstanceOf(TailscaleProvedorIdentidade.class);
      assertThat(contexto.getBean(ApiProperties.class).versao())
          .isEqualTo(ApiProperties.VERSAO_NAO_INFORMADA);
      assertThat(contexto.getBean(Clock.class).getZone()).isEqualTo(ZoneId.of("America/Sao_Paulo"));
    });
  }

  @Test
  void leAsPropriedadesComPrefixoApi() {
    web.withPropertyValues(
            "api.versao=2.9.2",
            "api.fuso-horario=UTC",
            "api.identidade.provedor=fixo",
            "api.identidade.permitidos=Ana@Exemplo.com,bia@exemplo.com",
            "api.identidade.fixo.sujeito=dev@local",
            "api.identidade.dono-dados-legados=propriedade-de-um-app")
        .run(contexto -> {
          assertThat(contexto.getBean(ApiProperties.class).versao()).isEqualTo("2.9.2");
          assertThat(contexto.getBean(Clock.class).getZone()).isEqualTo(ZoneId.of("UTC"));
          assertThat(contexto.getBean(ProvedorIdentidade.class))
              .isInstanceOf(FixoProvedorIdentidade.class);
          assertThat(contexto.getBean(IdentidadeProperties.class).permitidos())
              .containsExactly("ana@exemplo.com", "bia@exemplo.com");
        });
  }

  @Test
  void provedorFixoSemSujeitoImpedeASubida() {
    web.withPropertyValues("api.identidade.provedor=fixo")
        .run(contexto -> assertThat(contexto).hasFailed());
  }

  @Test
  void erroEIdentidadeDesligamPorPropriedade() {
    web.withPropertyValues("api.erros.enabled=false", "api.identidade.enabled=false")
        .run(contexto -> {
          assertThat(contexto).doesNotHaveBean(GlobalExceptionHandler.class);
          assertThat(contexto).doesNotHaveBean(NegocioExceptionHandler.class);
          assertThat(contexto).doesNotHaveBean(ProvedorIdentidade.class);
          assertThat(contexto).hasSingleBean(ApiResponsePresenter.class);
        });
  }

  @Test
  void beanDoAppTemPreferencia() {
    final var relogio = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC);
    final ProvedorIdentidade provedor = request -> Optional.empty();

    web.withBean(Clock.class, () -> relogio)
        .withBean(ProvedorIdentidade.class, () -> provedor)
        .run(contexto -> {
          assertThat(contexto.getBean(Clock.class)).isSameAs(relogio);
          assertThat(contexto.getBean(ProvedorIdentidade.class)).isSameAs(provedor);
        });
  }

  @Test
  void foraDeAppWebSobemSoConfigERespostas() {
    new ApplicationContextRunner()
        .withConfiguration(TODAS)
        .run(contexto -> {
          assertThat(contexto).hasSingleBean(ApiResponsePresenter.class);
          assertThat(contexto).doesNotHaveBean(GlobalExceptionHandler.class);
          assertThat(contexto).doesNotHaveBean(ProvedorIdentidade.class);
        });
  }
}
