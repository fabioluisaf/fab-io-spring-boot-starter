package com.fabioluisaf.starter.erro;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fabioluisaf.starter.config.ApiProperties;
import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

class GlobalExceptionHandlerTest {

  private MockMvc mvc;

  @BeforeEach
  void configurar() {
    final var relogio = Clock.fixed(Instant.parse("2026-12-18T12:00:00Z"), ZoneOffset.UTC);
    final var presenter = new ApiResponsePresenter(new ApiProperties("v1", null), relogio);
    final var validator = new LocalValidatorFactoryBean();

    validator.afterPropertiesSet();

    mvc =
        MockMvcBuilders.standaloneSetup(new ControllerDeTeste())
            .setControllerAdvice(
                new GlobalExceptionHandler(presenter), new NegocioExceptionHandler(presenter))
            .setValidator(validator)
            .build();
  }

  @Test
  void respondeErroDeNegocioComStatusECodigoDaExcecao() throws Exception {
    mvc.perform(get("/negocio"))
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.dados.status").value(409))
        .andExpect(jsonPath("$.dados.mensagem").value("CONFLITO_DE_TESTE"))
        .andExpect(jsonPath("$.dados.caminho").value("/negocio"))
        .andExpect(jsonPath("$.dados.instante").value("2026-12-18T12:00:00Z"))
        .andExpect(jsonPath("$.dados.errosValidacao").doesNotExist())
        .andExpect(jsonPath("$.versao").value("v1"))
        .andExpect(jsonPath("$.paginacao").doesNotExist());
  }

  @Test
  void traduzValidacoesPadraoEUsaMensagemQueJaEhCodigo() throws Exception {
    mvc.perform(
            post("/corpo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"frase","quantidade":0,"sigla":"ABCD","codigo":"invalido","confirmado":false}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ERRO_DE_VALIDACAO"))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'quantidade')].codigo",
                hasItem("ABAIXO_DO_MINIMO")))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'sigla')].codigo",
                hasItem("TAMANHO_INVALIDO")))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'codigo')].codigo",
                hasItem("CODIGO_PERSONALIZADO")))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'confirmacaoValida')].codigo",
                hasItem("CONFIRMACAO_OBRIGATORIA")))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'fraseValida')].codigo",
                hasItem("ERRO_DE_VALIDACAO")));

    mvc.perform(
            post("/corpo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":" ","confirmado":true}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'nome')].codigo",
                hasItem("CAMPO_NAO_PODE_FICAR_VAZIO")))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'quantidade')].codigo",
                hasItem("CAMPO_OBRIGATORIO")));
  }

  @Test
  void dataEmFormatoErradoViraErroDeValidacaoDoCampo() throws Exception {
    mvc.perform(
            post("/corpo")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"nome":"Ana","quantidade":1,"data":"data-invalida","confirmado":true}
                    """))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ERRO_DE_VALIDACAO"))
        .andExpect(
            jsonPath(
                "$.dados.errosValidacao[?(@.campo == 'data')].codigo",
                hasItem("FORMATO_INVALIDO")));
  }

  @Test
  void trataErrosHttpERecursosAusentes() throws Exception {
    mvc.perform(get("/inexistente"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.dados.mensagem").value("RECURSO_NAO_ENCONTRADO"));

    mvc.perform(get("/itens/abc"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("REQUISICAO_INVALIDA"));

    mvc.perform(post("/corpo").contentType(MediaType.APPLICATION_JSON).content("{"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("REQUISICAO_INVALIDA"));

    mvc.perform(patch("/corpo"))
        .andExpect(status().isMethodNotAllowed())
        .andExpect(jsonPath("$.dados.mensagem").value("METODO_HTTP_NAO_PERMITIDO"))
        .andExpect(header().exists("Allow"));

    mvc.perform(post("/corpo").contentType(MediaType.TEXT_PLAIN).content("texto"))
        .andExpect(status().isUnsupportedMediaType())
        .andExpect(jsonPath("$.dados.mensagem").value("TIPO_DE_CONTEUDO_NAO_SUPORTADO"));
  }

  @Test
  void ordenacaoPorCampoInexistenteResponde400() throws Exception {
    mvc.perform(get("/ordenacao"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.dados.mensagem").value("ORDENACAO_INVALIDA"));
  }

  @Test
  void erroInesperadoNaoExpoeDetalhesInternos() throws Exception {
    mvc.perform(get("/inesperado"))
        .andExpect(status().isInternalServerError())
        .andExpect(jsonPath("$.dados.status").value(500))
        .andExpect(jsonPath("$.dados.mensagem").value("ERRO_INTERNO_DO_SERVIDOR"));
  }
}
