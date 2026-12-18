# Changelog

## 1.1.0
- Spring Boot atualizado de 4.1.3 para 4.2.1. Os backs que usam esta versão precisam estar no Spring Boot 4.2.

## 1.0.0
- Primeira versão, com as classes que se repetiam no gerenciador de gastos e no alongamentos: respostas, erros, identidade (Tailscale e fixo), `ApiProperties` com o fuso horário, `EntidadeBase` e `TipoImagem`.
- O código de um erro de validação vem da mensagem de qualquer anotação, quando ela já é um código (antes, só do `@AssertTrue`).
- `TipoImagem.detectar` devolve `Optional`: cada app escolhe os tipos que aceita e o próprio código de erro.
