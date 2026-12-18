package com.fabioluisaf.starter.resposta;

import com.fasterxml.jackson.annotation.JsonInclude;

public record ApiResponse<T>(
	T dados,
	String versao,

	@JsonInclude(JsonInclude.Include.NON_NULL)
	DadosPage paginacao
) {
}
