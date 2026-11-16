# GameShelf — resumo de aprendizado

## O que estou construindo

O GameShelf é uma API REST para cadastrar jogos e os estúdios responsáveis por eles. O backend foi criado com Java, Spring Boot, Spring Data JPA e PostgreSQL.

Neste momento, o projeto possui:

- endpoint de saúde em `GET /api/health`;
- banco PostgreSQL chamado `gameshelf`;
- persistência JPA;
- CRUD completo de estúdios;
- validação de entrada;
- tratamento de estúdio não encontrado;
- testes automatizados do contexto Spring.

## O que é uma API REST

API é uma interface que permite que sistemas conversem. REST organiza essa comunicação usando HTTP e recursos.

No GameShelf, o recurso principal atual é `studios`:

| HTTP | Endpoint | Objetivo |
|---|---|---|
| POST | `/api/studios` | criar |
| GET | `/api/studios` | listar |
| GET | `/api/studios/{id}` | consultar um registro |
| PUT | `/api/studios/{id}` | atualizar |
| DELETE | `/api/studios/{id}` | excluir |

O navegador é adequado para testar `GET`, mas Postman, Insomnia ou `curl` são mais adequados para `POST`, `PUT` e `DELETE`.

## O que é uma entidade

Uma entidade é uma classe Java que representa um registro persistido no banco de dados. `Studio` é uma entidade porque possui `@Entity`, um identificador (`id`) e campos que correspondem a colunas.

```java
@Entity
@Table(name = "studios")
public class Studio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
}
```

O Hibernate/JPA transforma essa classe em uma tabela e sincroniza objetos Java com registros do PostgreSQL.

## Como o CRUD foi dividido

```text
Controller -> Service -> Repository -> PostgreSQL
```

- **Entity:** modelo persistido, como `Studio`.
- **DTO:** objeto usado para entrada e saída da API; evita expor diretamente a entidade.
- **Controller:** recebe HTTP e devolve respostas.
- **Service:** concentra regras de negócio e coordena as operações.
- **Repository:** acessa o banco usando `JpaRepository`.
- **Exception handler:** transforma exceções em respostas HTTP coerentes.

Essa separação facilita manutenção, testes e evolução.

## Pontos importantes para lembrar

1. **Valide a entrada:** `@NotBlank`, `@Size` e `@Valid` protegem a API contra dados inválidos.
2. **Não coloque senha no código:** use `DB_USERNAME` e `DB_PASSWORD` como variáveis de ambiente.
3. **Use códigos HTTP corretos:** `201` para criação, `200` para consultas, `204` para exclusão e `404` quando o recurso não existe.
4. **Não coloque regra de negócio no controller:** o controller deve ser fino; regras ficam no service.
5. **Não exponha entidades sem necessidade:** use DTOs para controlar o formato público da API.
6. **Trate erros explicitamente:** uma busca inexistente deve gerar uma resposta clara, não um retorno vazio ambíguo.
7. **Teste a aplicação:** execute `.\mvnw.cmd test` antes de considerar uma alteração concluída.
8. **Faça mudanças pequenas:** implemente, teste e revise cada etapa antes da próxima.

## Comandos úteis

Executar os testes:

```powershell
.\mvnw.cmd test
```

Executar e abrir o navegador automaticamente:

```powershell
.\scripts\run-dev.ps1
```

O script pergunta a senha, inicia a aplicação, espera `/api/health` responder e abre o endpoint no navegador. Para encerrar, use `Ctrl+C`.

## Próxima evolução

O próximo recurso será `Game`. Cada jogo terá um relacionamento com um `Studio` existente. Antes de salvar um jogo, o service deverá verificar se o estúdio informado existe.
