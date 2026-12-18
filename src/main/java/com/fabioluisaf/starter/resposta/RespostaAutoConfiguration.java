package com.fabioluisaf.starter.resposta;

import com.fabioluisaf.starter.config.ApiProperties;
import com.fabioluisaf.starter.config.ConfigAutoConfiguration;
import java.time.Clock;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(after = ConfigAutoConfiguration.class)
public class RespostaAutoConfiguration {

  @Bean
  @ConditionalOnMissingBean
  ApiResponsePresenter apiResponsePresenter(ApiProperties apiProperties, Clock relogio) {
    return new ApiResponsePresenter(apiProperties, relogio);
  }
}
