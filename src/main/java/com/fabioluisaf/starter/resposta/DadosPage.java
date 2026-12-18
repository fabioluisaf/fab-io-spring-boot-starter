package com.fabioluisaf.starter.resposta;

public record DadosPage(
	int pagina,
	int tamanho,
	long totalElementos,
	int totalPaginas
) {
}
