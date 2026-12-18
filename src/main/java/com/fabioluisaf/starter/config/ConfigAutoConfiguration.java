package com.fabioluisaf.starter.config;

import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(ApiProperties.class)
public class ConfigAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  Clock relogio(ApiProperties apiProperties) {
    return Clock.system(apiProperties.fusoHorario());
  }

  @Bean
  @ConditionalOnMissingBean
  VersaoNaInicializacao versaoNaInicializacao(
      @Value("${spring.application.name:application}") String nomeAplicacao,
      ApiProperties apiProperties) {
    return new VersaoNaInicializacao(nomeAplicacao, apiProperties);
  }
}
