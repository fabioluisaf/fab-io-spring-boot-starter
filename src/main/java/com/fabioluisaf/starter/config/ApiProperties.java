package com.fabioluisaf.starter.config;

import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "api")
public record ApiProperties(String versao, ZoneId fusoHorario) {

  public static final String VERSAO_NAO_INFORMADA = "0.0.0.0--nao_informada";
  public static final ZoneId FUSO_HORARIO_PADRAO = ZoneId.of("America/Sao_Paulo");

  public ApiProperties {
    if (versao == null || versao.isBlank()) {
      versao = VERSAO_NAO_INFORMADA;
    }

    if (fusoHorario == null) {
      fusoHorario = FUSO_HORARIO_PADRAO;
    }
  }
}
