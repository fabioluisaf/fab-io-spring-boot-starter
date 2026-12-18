package com.fabioluisaf.starter.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class VersaoNaInicializacaoTest {

  @Test
  void registraONomeEAVersaoNoLog(final CapturedOutput saida) {
    new VersaoNaInicializacao("gerenciador-gastos", new ApiProperties("2.2.0", null))
        .registrarVersao();

    assertThat(saida).contains("gerenciador-gastos versão 2.2.0");
  }

  @Test
  void registraAVersaoPadraoQuandoNaoInformada(final CapturedOutput saida) {
    new VersaoNaInicializacao("alongamentos", new ApiProperties(null, null)).registrarVersao();

    assertThat(saida).contains("alongamentos versão 0.0.0.0--nao_informada");
  }
}
