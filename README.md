# fab-io-spring-boot-starter

Classes comuns aos backs do Fab.io: formato das respostas, tratamento de erros, identidade (Tailscale) e configuração básica. Basta pôr a dependência no `pom.xml` para tudo ser registrado sozinho.

## O que vem

| Pacote | Conteúdo | Auto-configuração |
|---|---|---|
| `config` | `ApiProperties` (`api.versao`, `api.fuso-horario`), `Clock` no fuso da aplicação, log da versão ao subir | `ConfigAutoConfiguration` |
| `resposta` | `ApiResponse`, `DadosPage`, `ErroResponse`, `ErroValidacao`, `ApiResponsePresenter` | `RespostaAutoConfiguration` |
| `erro` | `NegocioException`, `NegocioExceptionHandler`, `GlobalExceptionHandler` | `ErroAutoConfiguration` |
| `identidade` | `ProvedorIdentidade`, `IdentidadeExterna`, provedores `tailscale` e `fixo`, `IdentidadeProperties` | `IdentidadeAutoConfiguration` |
| `persistencia` | `EntidadeBase` (id UUID, igualdade pelo id) | — |
| `imagem` | `TipoImagem.detectar(bytes)`: PNG, JPEG, GIF ou WEBP pela assinatura | — |

Todo bean da lib cede lugar a um bean do mesmo tipo declarado pelo app.

## Propriedades

| Propriedade | Padrão | Para quê |
|---|---|---|
| `api.versao` | `0.0.0.0--nao_informada` | Versão devolvida em toda resposta e escrita no log ao subir |
| `api.fuso-horario` | `America/Sao_Paulo` | Fuso do `Clock` da aplicação |
| `api.identidade.provedor` | `tailscale` | `tailscale` (cabeçalhos do `tailscale serve`) ou `fixo` (desenvolvimento) |
| `api.identidade.permitidos` | vazio (aceita todos) | Logins aceitos, separados por vírgula |
| `api.identidade.fixo.sujeito` / `.nome` | — | Usuário do provedor `fixo` (o sujeito é obrigatório) |
| `api.erros.enabled` | `true` | Liga os handlers de erro |
| `api.identidade.enabled` | `true` | Liga o provedor de identidade |

O log da versão usa o `spring.application.name`.

## Erros de validação

O código de cada erro de validação vem da mensagem da anotação quando ela já é um código (`MAIUSCULAS_COM_UNDERSCORE`). Assim, cada app cria as próprias validações sem mexer na lib:

```java
@AssertTrue(message = "INTERVALO_INVALIDO")
```

Sem mensagem própria, as anotações padrão viram `CAMPO_OBRIGATORIO`, `CAMPO_NAO_PODE_FICAR_VAZIO`, `ABAIXO_DO_MINIMO`, `TAMANHO_INVALIDO` etc. O resto vira `ERRO_DE_VALIDACAO`.

## Como usar num back

No `pom.xml`:

```xml
<repositories>
	<repository>
		<id>github</id>
		<url>https://maven.pkg.github.com/fabioluisaf/fab-io-spring-boot-starter</url>
	</repository>
</repositories>

<dependency>
	<groupId>com.fabioluisaf</groupId>
	<artifactId>fab-io-spring-boot-starter</artifactId>
	<version>1.0.0</version>
</dependency>
```

O GitHub Packages pede login até para baixar pacote público. No `~/.m2/settings.xml`, com um token (classic) que tenha `read:packages`:

```xml
<settings>
	<servers>
		<server>
			<id>github</id>
			<username>fabioluisaf</username>
			<password>TOKEN</password>
		</server>
	</servers>
</settings>
```

## Publicar uma versão

1. Atualizar o `CHANGELOG.md` e fazer o commit.
2. Criar e enviar a tag `X.Y.Z`.
3. Actions > **Publicar** > Run workflow > Use workflow from > Tags > a tag.

No `pom.xml` do repositório a versão fica `X.Y.Z-SNAPSHOT`; o workflow publica com a versão da tag. Para testar nos backs antes de publicar, `./mvnw install` coloca a versão SNAPSHOT no `~/.m2` local.
