# Tratamento de erros com Spring Boot

## Código implementado

O arquivo responsável pelo tratamento centralizado é:

```text
src\main\java\com\gameshelf\exception\ApiExceptionHandler.java
```

As respostas usam `ProblemDetail`, o formato padronizado de detalhes de problemas
HTTP definido pela RFC 9457 e suportado pelo Spring.

O handler é ativado por:

```java
@RestControllerAdvice
public class ApiExceptionHandler {
```

Cada método trata um tipo de exceção:

```java
@ExceptionHandler(StudioNotFoundException.class)
public ResponseEntity<ProblemDetail> handleStudioNotFound(
        StudioNotFoundException exception,
        HttpServletRequest request
) {
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.NOT_FOUND,
            exception.getMessage()
    );
    problem.setTitle("Studio not found");
    problem.setType(URI.create(
            "https://gameshelf.dev/problems/studio-not-found"
    ));
    problem.setInstance(URI.create(request.getRequestURI()));

    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
}
```

Nesse caso, o service lança `StudioNotFoundException` quando o ID não existe. O `@ExceptionHandler` intercepta a exceção e transforma o problema em uma resposta HTTP `404`.

O tratamento de validação coleta os erros dos campos:

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ProblemDetail> handleValidation(
        MethodArgumentNotValidException exception,
        HttpServletRequest request
) {
    Map<String, String> fields = new LinkedHashMap<>();

    exception.getBindingResult()
            .getFieldErrors()
            .forEach(fieldError ->
                    fields.put(
                            fieldError.getField(),
                            fieldError.getDefaultMessage()
                    )
            );

    ProblemDetail problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "Invalid request data"
    );
    problem.setTitle("Validation error");
    problem.setProperty("fields", fields);

    return ResponseEntity.badRequest().body(problem);
}
```

O controller precisa usar `@Valid` para que esse tratamento seja acionado:

```java
public StudioResponse create(@Valid @RequestBody StudioRequest request) {
    return service.create(request);
}
```

Também são tratados JSON inválido (`400`), parâmetro com tipo inválido (`400`), método HTTP não permitido (`405`), violação de integridade (`409`) e erros inesperados (`500`).

O handler de `Exception.class` registra o erro no log, mas envia ao cliente apenas uma mensagem genérica. Isso evita vazar stack trace, SQL, caminhos de arquivos, credenciais ou detalhes da infraestrutura.

## Exemplos de respostas

Para um estúdio inexistente:

```json
{
  "type": "https://gameshelf.dev/problems/studio-not-found",
  "title": "Studio not found",
  "status": 404,
  "detail": "Studio not found: 999",
  "instance": "/api/studios/999"
}
```

Para dados inválidos:

```json
{
  "type": "https://gameshelf.dev/problems/validation-error",
  "title": "Validation error",
  "status": 400,
  "detail": "Invalid request data",
  "instance": "/api/studios",
  "properties": {
    "fields": {
      "name": "name is required"
    }
  }
}
```

Os timestamps acima são apenas exemplos. Não são credenciais nem dados reais do ambiente.

## Alternativas

`@RestControllerAdvice` com `@ExceptionHandler` é apropriado para o tamanho e o objetivo atual do GameShelf. `ProblemDetail` segue um formato padronizado entre serviços e facilita o consumo
dos erros pelo Angular. `ResponseEntityExceptionHandler` pode ser usado no futuro
para personalizar mais exceções padrão do Spring. Spring Boot Actuator complementa
health checks e métricas, mas não substitui esse tratamento de erros.

## Testes manuais

```text
GET    /api/studios/999999  -> 404
GET    /api/studios/abc     -> 400
POST   /api/studios         -> 400 com nome vazio
POST   /api/studios         -> 400 com JSON inválido
POST   /api/studios         -> 201 com dados válidos
```

O comando automatizado continua sendo:

```powershell
.\mvnw.cmd test
```
