package com.fabioluisaf.starter.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@Slf4j
@RequiredArgsConstructor
public class VersaoNaInicializacao {

  private final String nomeAplicacao;
  private final ApiProperties apiProperties;

  @EventListener(ApplicationReadyEvent.class)
  public void registrarVersao() {
    log.info("{} versão {}", nomeAplicacao, apiProperties.versao());
  }
}
