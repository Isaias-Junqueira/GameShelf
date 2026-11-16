# Texto para publicação no LinkedIn

## Texto da publicação

Mais um passo concluído no desenvolvimento da minha API REST GameShelf.

Depois de configurar o PostgreSQL e criar o primeiro CRUD de estúdios, implementei um tratamento centralizado de erros com `@RestControllerAdvice` e `@ExceptionHandler`, do Spring Boot.

Na prática, aprendi que uma API não deve apenas funcionar quando recebe dados corretos. Ela também precisa responder de forma previsível quando:

- um recurso não existe;
- o JSON enviado é inválido;
- um campo obrigatório está vazio;
- um parâmetro tem formato incorreto;
- o método HTTP não é permitido;
- ocorre uma falha inesperada no servidor.

Para isso, criei um formato padronizado de resposta com timestamp, status HTTP, tipo do erro, mensagem, rota e erros específicos dos campos. Também mantive os detalhes internos protegidos: a API registra o erro inesperado no log, mas não devolve stack trace, SQL, senha ou informações da infraestrutura para o cliente.

O que mais fez sentido para mim foi perceber a separação de responsabilidades:

`Controller` recebe a requisição, `Service` concentra a regra de negócio, `Repository` conversa com o banco e o `ExceptionHandler` transforma falhas em respostas HTTP coerentes.

Ainda estou construindo o projeto por etapas, mas já consigo enxergar melhor como uma API REST é estruturada e por que tratamento de erros, validação e segurança fazem parte da qualidade do software.

Próximo passo: criar o CRUD de jogos e relacioná-lo aos estúdios existentes.

## Código demonstrado

O código principal desta etapa está em:

```text
src\main\java\com\gameshelf\exception\ApiError.java
src\main\java\com\gameshelf\exception\ApiExceptionHandler.java
src\main\java\com\gameshelf\exception\StudioNotFoundException.java
```

Exemplo resumido:

```java
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(StudioNotFoundException.class)
    public ResponseEntity<ApiError> handleStudioNotFound(
            StudioNotFoundException exception,
            HttpServletRequest request
    ) {
        ApiError error = new ApiError(
                Instant.now(),
                HttpStatus.NOT_FOUND.value(),
                "Not Found",
                exception.getMessage(),
                request.getRequestURI(),
                Map.of()
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
}
```

Esse trecho é apenas uma demonstração. O código completo permanece no repositório, e a senha do PostgreSQL deve continuar somente nas variáveis de ambiente locais.
