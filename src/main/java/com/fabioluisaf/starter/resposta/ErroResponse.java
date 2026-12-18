package com.fabioluisaf.starter.resposta;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

public record ErroResponse(
    int status,
    String mensagem,
    String caminho,
    Instant instante,
    @JsonInclude(JsonInclude.Include.NON_EMPTY) List<ErroValidacao> errosValidacao) {}
