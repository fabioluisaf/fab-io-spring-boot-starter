package com.fabioluisaf.starter.erro;

import com.fabioluisaf.starter.resposta.ApiResponsePresenter;
import com.fabioluisaf.starter.resposta.RespostaAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = RespostaAutoConfiguration.class)
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnProperty(prefix = "api.erros", name = "enabled", matchIfMissing = true)
public class ErroAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  NegocioExceptionHandler negocioExceptionHandler(ApiResponsePresenter presenter) {
    return new NegocioExceptionHandler(presenter);
  }

  @Bean
  @ConditionalOnMissingBean
  GlobalExceptionHandler globalExceptionHandler(ApiResponsePresenter presenter) {
    return new GlobalExceptionHandler(presenter);
  }
}
