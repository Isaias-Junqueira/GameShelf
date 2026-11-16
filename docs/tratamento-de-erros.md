# Tratamento de erros com Spring Boot

## Código implementado

O arquivo responsável pelo tratamento centralizado é:

```text
src\main\java\com\gameshelf\exception\ApiExceptionHandler.java
```

O formato comum das respostas fica em:

```text
src\main\java\com\gameshelf\exception\ApiError.java
```

```java
public record ApiError(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fields
) {
}
```

`ApiError` é um DTO de resposta. Ele não é uma entidade do banco e não deve conter senha, token, stack trace ou detalhes internos do PostgreSQL.

O handler é ativado por:

```java
@RestControllerAdvice
public class ApiExceptionHandler {
```

Cada método trata um tipo de exceção:

```java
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
```

Nesse caso, o service lança `StudioNotFoundException` quando o ID não existe. O `@ExceptionHandler` intercepta a exceção e transforma o problema em uma resposta HTTP `404`.

O tratamento de validação coleta os erros dos campos:

```java
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<ApiError> handleValidation(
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

    ApiError error = new ApiError(
            Instant.now(),
            HttpStatus.BAD_REQUEST.value(),
            "Validation Error",
            "Invalid request data",
            request.getRequestURI(),
            fields
    );

    return ResponseEntity.badRequest().body(error);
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
  "timestamp": "2026-11-16T15:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Studio not found: 999",
  "path": "/api/studios/999",
  "fields": {}
}
```

Para dados inválidos:

```json
{
  "timestamp": "2026-11-16T15:00:00Z",
  "status": 400,
  "error": "Validation Error",
  "message": "Invalid request data",
  "path": "/api/studios",
  "fields": {
    "name": "name is required"
  }
}
```

Os timestamps acima são apenas exemplos. Não são credenciais nem dados reais do ambiente.

## Alternativas

`@RestControllerAdvice` com `@ExceptionHandler` é apropriado para o tamanho e o objetivo atual do GameShelf. `ProblemDetail`, padrão RFC 7807 disponível nas versões atuais do Spring, é uma boa evolução quando a API precisar seguir um formato padronizado entre vários serviços. `ResponseEntityExceptionHandler` ajuda a personalizar vários erros padrão do Spring. Spring Boot Actuator complementa health checks e métricas, mas não substitui esse tratamento de erros.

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
