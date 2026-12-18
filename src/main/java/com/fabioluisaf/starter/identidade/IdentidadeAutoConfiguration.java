package com.fabioluisaf.starter.identidade;

import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "api.identidade", name = "enabled", matchIfMissing = true)
@EnableConfigurationProperties(IdentidadeProperties.class)
public class IdentidadeAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(
      prefix = "api.identidade",
      name = "provedor",
      havingValue = TailscaleProvedorIdentidade.PROVEDOR,
      matchIfMissing = true)
  ProvedorIdentidade tailscaleProvedorIdentidade() {
    return new TailscaleProvedorIdentidade();
  }

  @Bean
  @ConditionalOnMissingBean
  @ConditionalOnProperty(
      prefix = "api.identidade",
      name = "provedor",
      havingValue = FixoProvedorIdentidade.PROVEDOR)
  ProvedorIdentidade fixoProvedorIdentidade(IdentidadeProperties properties) {
    return new FixoProvedorIdentidade(properties);
  }
}
