# GameShelf — resumo de aprendizado

## Visão rápida

O GameShelf é um projeto de estudo para demonstrar o desenvolvimento completo
de uma aplicação Java com backend e frontend separados:

```text
Angular (frontend)
        |
        | HTTP REST
        v
Spring Boot (backend)
        |
        v
PostgreSQL
```

Objetivo: gerenciar jogos e estúdios. Um jogo possui título, ano de lançamento
e está associado a um estúdio. O projeto pratica CRUD, JPA, validação,
arquitetura em camadas, testes, tratamento de erros e consumo da API por Angular.

## Estado atual

- backend Spring Boot 4.1.1 com Java 25;
- PostgreSQL 17 com banco `gameshelf`;
- CRUD de estúdios implementado;
- CRUD de jogos implementado;
- relacionamento `Game -> Studio`;
- DTOs, validação e `ProblemDetail`;
- CORS preparado para `http://localhost:4200`;
- Angular 22 standalone em projeto separado;
- rotas, layout e serviços HTTP preparados;
- integração visual dos dados ainda em implementação.

## Como resolver a conexão PostgreSQL sem trocar a senha

Quando o Spring mostra:

```text
password authentication failed for user "postgres"
```

a causa mais provável é que `DB_PASSWORD` não existe no terminal que iniciou
a aplicação. A senha do pgAdmin continua válida. Não há necessidade de alterá-la
para executar o projeto.

No terminal do IntelliJ, use o script criado para solicitar a senha existente
sem armazená-la no código:

```powershell
cd C:\Users\netoi\IdeaProjects\GameShelf
.\scripts\run-dev.ps1
```

Digite a senha já configurada no PostgreSQL. Ela permanece somente na memória
da execução atual.

Se preferir iniciar diretamente pelo Maven:

```powershell
cd C:\Users\netoi\IdeaProjects\GameShelf
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = Read-Host "Senha existente do PostgreSQL"
.\mvnw.cmd spring-boot:run
```

Não use a senha em `application.properties`, no README, no Git ou em mensagens.

Uma execução bem-sucedida mostra:

```text
Started GameshelfApplication
Tomcat started on port 8080
```

`BUILD SUCCESS` pode aparecer antes disso e significa apenas compilação.
Ele não prova que o banco autenticou ou que o contexto Spring iniciou.

## Terminal behavior

The development script runs Maven in the foreground. This is the correct
behavior for a server process:

- the terminal remains busy while Spring Boot is running;
- the prompt is not displayed until the server stops;
- `Ctrl+C` stops Maven and Spring Boot;
- the script prints `GameShelf has stopped.` after the server exits;
- a prompt such as `PS C:\Users\...>` appears again in IntelliJ;
- `Invoke-RestMethod` fails when the server is stopped or not listening.

The script uses UTF-8 page 65001 and JVM options for English and UTF-8:

```text
-Dfile.encoding=UTF-8
-Duser.language=en
-Duser.country=US
```

## O que estou construindo

O GameShelf é uma API REST para cadastrar jogos e os estúdios responsáveis por eles. O backend foi criado com Java, Spring Boot, Spring Data JPA e PostgreSQL.

Neste momento, o projeto possui:

- endpoint de saúde em `GET /api/health`;
- banco PostgreSQL chamado `gameshelf`;
- persistência JPA;
- CRUD completo de estúdios e jogos;
- validação de entrada;
- tratamento global com `ProblemDetail`;
- testes automatizados de service e controller.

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

## Relacionamento entre Game e Studio

Um estúdio pode ter vários jogos, mas cada jogo pertence a um único estúdio.
O relacionamento fica na entidade `Game`:

```java
@ManyToOne(fetch = FetchType.LAZY, optional = false)
@JoinColumn(name = "studio_id", nullable = false)
private Studio studio;
```

O cliente não envia a entidade inteira. Ele envia apenas o ID do estúdio:

```json
{
  "title": "Hollow Knight",
  "releaseYear": 2017,
  "studioId": 1
}
```

O `GameService` consulta o `StudioRepository` antes de salvar. Se o estúdio
não existir, lança `StudioNotFoundException` e a API responde `404`.

## DTOs de Game

`GameRequest` valida título, ano e estúdio:

```java
public record GameRequest(
        @NotBlank String title,
        @NotNull @Min(1950) @Max(2100) Integer releaseYear,
        @NotNull Long studioId
) {}
```

`GameResponse` devolve o ID do jogo e um resumo do estúdio, sem expor
diretamente as entidades JPA:

```json
{
  "id": 1,
  "title": "Hollow Knight",
  "releaseYear": 2017,
  "studioId": 1,
  "studioName": "Team Cherry"
}
```

## ProblemDetail

O tratamento global está em `ApiExceptionHandler` e usa `ProblemDetail`, padrão
de detalhes de problemas HTTP suportado pelo Spring Boot 4:

```json
{
  "type": "https://gameshelf.dev/problems/validation-error",
  "title": "Validation error",
  "status": 400,
  "detail": "Invalid request data",
  "instance": "/api/studios",
  "fields": {
    "name": "name is required"
  }
}
```

O formato é útil para o Angular porque permite tratar todos os erros de maneira
uniforme. Erros inesperados são registrados no log, mas stack trace, SQL e
credenciais não são enviados ao cliente.

## Testes automatizados

Execute:

```powershell
.\mvnw.cmd test
```

Os testes de service usam Mockito e validam as regras sem banco. Os testes de
controller usam `MockMvc` e verificam status HTTP, JSON, validação e
`ProblemDetail`. O teste de contexto usa repositories simulados porque os
testes unitários não devem depender de credenciais locais.

## Configuração do PostgreSQL

O servidor local deve ouvir em `localhost:5432` e o banco `gameshelf` deve
existir. A aplicação lê:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gameshelf
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

No PowerShell:

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = Read-Host "Senha do PostgreSQL"
.\mvnw.cmd spring-boot:run
```

Nunca coloque a senha no `application.properties` ou no Git.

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

O backend de estúdios e jogos está implementado. A próxima evolução é criar o
projeto frontend Angular, consumir `/api/studios` e `/api/games`, e apresentar
formulários, tabelas, edição, exclusão e mensagens baseadas em `ProblemDetail`.

## Frontend Angular — progresso

### Passo 1 — projeto Angular criado

Projeto separado do backend:

```text
C:\Users\netoi\IdeaProjects\gameshelf-frontend
```

Configuração criada:

- Angular 22;
- projeto standalone;
- Angular routing;
- SCSS;
- Node.js 24;
- npm 12;
- execução em `http://localhost:4200`.

O frontend não é colocado dentro do projeto Maven. Ele deve permanecer separado
do backend GameShelf, que continua executando em `http://localhost:8080`.

### Passo 2 — configuração inicial

Foi habilitado o `HttpClient` em `app.config.ts`:

```typescript
provideHttpClient()
```

Também removemos o template inicial do Angular e deixamos `app.html` com
`router-outlet`. Os estilos globais foram preparados com tema escuro.

O backend ainda precisa permitir a origem do Angular por CORS. A origem de
desenvolvimento será `http://localhost:4200`.

### Configuração CORS do backend

Criamos `src/main/java/com/gameshelf/config/WebConfig.java` com
`WebMvcConfigurer`:

```java
registry.addMapping("/api/**")
        .allowedOrigins("http://localhost:4200")
        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
        .allowedHeaders("*")
        .allowCredentials(false)
        .maxAge(3600);
```

CORS é necessário porque Angular e Spring Boot usam origens diferentes:

```text
Angular:  http://localhost:4200
Spring:   http://localhost:8080
```

Essa configuração permite apenas o frontend local durante o desenvolvimento.
Para produção, substitua `http://localhost:4200` pela URL real do frontend;
não use `*` para `allowedOrigins` juntamente com cookies ou credenciais.

### Passo 3 — modelos TypeScript

Os modelos representam os DTOs devolvidos pelo Spring Boot:

```typescript
export interface Studio {
  id: number;
  name: string;
  country: string;
}

export interface StudioRequest {
  name: string;
  country: string;
}
```

```typescript
export interface Game {
  id: number;
  title: string;
  releaseYear: number;
  studioId: number;
  studioName: string;
}

export interface GameRequest {
  title: string;
  releaseYear: number;
  studioId: number;
}
```

### Passo 4 — serviços HTTP

Os próximos arquivos serão os serviços que encapsulam as operações HTTP:

```text
src/app/features/studios/studio.service.ts
src/app/features/games/game.service.ts
```

O padrão será:

```text
Componente Angular
       |
       v
Service Angular
       |
       v
HttpClient
       |
       v
Spring Boot
       |
       v
PostgreSQL
```

Os serviços não devem manipular a tela. Sua responsabilidade é enviar
requisições, receber respostas e propagar erros para os componentes.

### Ajuste nos modelos

Foi corrigido `studioName: String` para `studioName: string`. Em TypeScript,
`string` representa o tipo primitivo correto usado pelo JSON recebido.

### Serviços Angular criados

`StudioService` e `GameService` usam `HttpClient` e encapsulam as cinco
operações REST esperadas pelo backend:

- `findAll`;
- `findById`;
- `create`;
- `update`;
- `delete`.

Os arquivos foram criados em:

```text
src/app/features/studios/studio.service.ts
src/app/features/games/game.service.ts
```

Eles ainda não exibem dados na tela. A responsabilidade deles é apenas
comunicar o Angular com a API Spring Boot. A próxima etapa será configurar
CORS no backend e criar as páginas standalone de estúdios e jogos.

### Componentes standalone gerados

Criamos os componentes base das duas áreas principais:

```text
src/app/features/studios/studios/studios.ts
src/app/features/games/games/games.ts
```

Os arquivos HTML e SCSS correspondentes também foram gerados. Os componentes
estão vazios neste momento e ainda não fazem chamadas HTTP.

Os arquivos de teste padrão foram gerados pelo Angular:

```text
src/app/features/studios/studios/studios.spec.ts
src/app/features/games/games/games.spec.ts
```

Não existem marcadores reais de conflito (`<<<<<<<`, `=======` ou `>>>>>>>`)
nos arquivos. O build Angular confirma que os componentes foram gerados e
compilam corretamente.

## Checkpoint de consolidação

### Resumo do que foi construído

No backend, o projeto já possui:

- Java 25 e Spring Boot 4.1.1;
- Maven Wrapper;
- Spring Web, JPA, Validation e PostgreSQL;
- PostgreSQL em `localhost:5432`;
- entidade `Studio`;
- entidade `Game`;
- relacionamento muitos-para-um entre `Game` e `Studio`;
- DTOs de requisição e resposta;
- repositories, services e controllers;
- CRUD de estúdios;
- CRUD de jogos;
- validação com Bean Validation;
- `ProblemDetail` para respostas padronizadas;
- CORS para o Angular em `http://localhost:4200`;
- testes unitários e testes HTTP de controller/service.

No frontend, o projeto já possui:

- Angular 22 standalone;
- Node.js 24 e npm;
- SCSS e tema escuro inicial;
- modelos `Studio` e `Game`;
- `StudioService` e `GameService`;
- `HttpClient` configurado;
- rotas `/studios` e `/games`;
- lazy loading;
- layout com barra lateral;
- páginas temporárias de Estúdios e Jogos;
- build Angular validado.

Arquitetura atual:

```text
Angular
  -> HttpClient
  -> Controllers REST
  -> Services
  -> Repositories JPA
  -> PostgreSQL
```

### Revisão de boas práticas

**Backend — pontos positivos**

- controller usa responsabilidade pequena;
- service concentra regras de negócio;
- DTO evita retornar entidade JPA diretamente;
- constructor injection é usado;
- `@Transactional` separa leitura e escrita;
- `open-in-view=false` evita sessão JPA aberta no controller;
- a senha não é publicada no código;
- exceções são convertidas em `ProblemDetail`;
- CORS permite apenas a origem local do Angular.

**Backend — melhorias futuras**

- os testes precisam incluir integração real com PostgreSQL;
- o log inesperado pode usar SLF4J no lugar de `java.util.logging`;
- respostas do handler podem verificar `problem == null` antes de adicionar propriedades;
- o tamanho máximo dos textos pode ser alinhado com o tamanho das colunas;
- nomes únicos de estúdios podem ser definidos como regra adicional;
- um perfil de teste separado pode substituir mocks no contexto Spring.

**Frontend — pontos positivos**

- projeto separado do backend;
- interfaces representam os DTOs;
- serviços centralizam o HTTP;
- rotas usam lazy loading;
- imports e builds standalone estão organizados;
- os arquivos HTTP possuem tratamento futuro para `Observable`.

**Frontend — melhorias futuras**

- substituir a URL fixa `http://localhost:8080` por environment;
- adicionar `environment.ts` e `environment.development.ts`;
- mostrar loading, sucesso e erro nas páginas;
- interpretar `ProblemDetail.fields` em formulários;
- cancelar ou ignorar requisições obsoletas quando necessário;
- adicionar testes dos componentes e serviços.

## Próximo passo recomendado

A próxima etapa é integrar dados reais na tela de Estúdios:

1. injetar `StudioService`;
2. chamar `findAll()` ao iniciar o componente;
3. mostrar loading;
4. mostrar a tabela de estúdios;
5. tratar erro HTTP;
6. adicionar cadastro;
7. adicionar edição;
8. adicionar exclusão;
9. repetir o padrão na tela de Jogos.

Antes dessa integração, o projeto já passou pelas verificações atuais:

- backend: `.\\mvnw.cmd test -q` passou;
- frontend: `npm run build` passou.

### Passo 5 — rotas e layout

As rotas standalone foram configuradas em `app.routes.ts`:

```text
/            -> redireciona para /studios
/studios     -> página de estúdios
/games       -> página de jogos
qualquer rota -> redireciona para /studios
```

Os componentes são carregados por lazy loading:

```typescript
loadComponent: () =>
  import('./features/studios/studios/studios')
    .then((module) => module.Studios)
```

O layout global possui uma barra lateral com navegação para Estúdios e Jogos.
As páginas têm estados vazios temporários, aguardando a integração com
`StudioService` e `GameService`.

O tema visual atual usa fundo escuro, cards, bordas discretas e navegação
responsiva. O build do Angular passou após a criação das rotas e do layout.

### Passo 6 — primeira integração real da página de Estúdios

`StudioService.findAll()` agora usa a URL configurada em environment:

```text
http://localhost:8080/api/studios
```

`studios.ts` usa `inject`, `OnInit` e `subscribe` para:

- iniciar o carregamento;
- receber `Studio[]`;
- guardar uma mensagem de erro;
- finalizar o estado de carregamento.

Como o projeto Angular usa change detection zoneless, `studios`, `loading` e
`errorMessage` foram convertidos em `signal()`. Alterar arrays e estados com
`.set()` garante que o template seja atualizado após a resposta assíncrona do
`HttpClient`.

`studios.html` apresenta três estados claros:

- carregando;
- erro;
- vazio ou lista de estúdios.

O primeiro modelo visual usa cards com nome do estúdio e país. Nenhum
formulário, edição ou exclusão foi implementado nesta etapa.

O próximo incremento será o cadastro de estúdios, usando Reactive Forms e
`StudioService.create()`. Somente depois serão adicionados edição e exclusão.

## Modelo de progresso dos jogos

A primeira versão do gerenciador usará um status simples:

- `NOT_PLAYED` — Não jogado;
- `PLAYING` — Jogando;
- `COMPLETED` — Concluído.

Esse campo será incluído no backend antes da interface de jogos. A opção evita
horas, notas e imagens no MVP e mantém o projeto pequeno.

## Sessão separada — estabilização antes da integração Angular

### Diagnóstico do erro `Unexpected error while processing request`

A aplicação registrou:

```text
Unexpected error while processing request
```

Esse texto significa que o Spring entrou no handler genérico
`@ExceptionHandler(Exception.class)`. O mesmo handler é usado como última
defesa; ele não identifica a causa real por si só. O erro não será resolvido
tratando apenas o texto na tela.

O próximo procedimento é reproduzir a chamada que falhou e olhar imediatamente
o stack trace completo no IntelliJ. A linha anterior ao handler geralmente
mostrará se a causa foi:

- PostgreSQL indisponível;
- senha ou usuário JDBC incorreto;
- banco `gameshelf` inexistente;
- transação ou constraint do Hibernate;
- lazy loading fora de transação;
- JSON incompatível;
- CORS;
- um método ou parâmetro inválido.

O log genérico foi aprimorado para registrar o método HTTP e a rota:

```java
LOGGER.error(
    "Unexpected error while processing {} {}",
    request.getMethod(),
    request.getRequestURI(),
    exception
);
```

O cliente continua recebendo apenas uma resposta `500` genérica. Detalhes
internos ficam no log do servidor.

### Próxima decisão de arquitetura

Antes de criar telas Angular, conclua a etapa manual do backend:

1. iniciar PostgreSQL;
2. iniciar o Spring com a senha existente;
3. testar `GET /api/health`;
4. testar `GET /api/studios`;
5. criar um estúdio pelo Postman ou PowerShell;
6. testar `GET`, `PUT` e `DELETE`;
7. criar um jogo;
8. confirmar o relacionamento;
9. só então conectar o Angular.

Essa divisão evita usar CORS, TypeScript e Reactividade Angular para diagnosticar
um problema que pode estar no banco ou no backend.

### Checklist para o erro antigo

No terminal do IntelliJ:

```powershell
Set-Location C:\Users\netoi\IdeaProjects\GameShelf
.\scripts\run-dev.ps1
```

Informe a senha existente no PostgreSQL.

Confirme no navegador:

```text
http://localhost:8080/api/health
```

Confirme no Postman ou PowerShell:

```text
GET http://localhost:8080/api/studios
```

Se a resposta for `[]`, o backend está acessando o banco. Se houver `500`,
copie a seção `Caused by:` completa do IntelliJ, não apenas a primeira linha.

Exemplo de confirmação no PowerShell:

```powershell
Invoke-RestMethod -Method Get `
  -Uri "http://localhost:8080/api/studios"
```

Não use o console do navegador como única ferramenta de diagnóstico. Ele pode
mostrar CORS ou outra mensagem enquanto a causa real está no console do IntelliJ.

### Como evitar o erro

1. Não testar o frontend enquanto o backend não iniciou.
2. Validar banco e credencial antes de criar registros.
3. Usar `@Valid` em todos os DTOs de entrada.
4. Usar exceções específicas para recursos inexistentes.
5. Usar `@Transactional` nos services.
6. Preservar `open-in-view=false`.
7. Carregar o relacionamento necessário dentro da transação.
8. Tratar `ProblemDetail` no cliente.
9. Nunca enviar senha ou stack trace ao Angular.
10. Escrever um teste para cada exceção conhecida.

### Como identificar o próximo `500`

Procure no IntelliJ, nesta ordem:

```text
Caused by:
SQLException
PSQLException
HibernateException
DataIntegrityViolationException
LazyInitializationException
NullPointerException
```

Depois associe a causa ao método chamado:

| Sintoma | Causa provável | Próxima ação |
|---|---|---|
| FATAL password authentication failed | Senha/usuário errado | configurar `DB_PASSWORD` no mesmo terminal |
| FATAL database gameshelf does not exist | Banco não criado | criar `gameshelf` no pgAdmin |
| Connection refused | PostgreSQL parado ou porta incorreta | iniciar serviço e verificar porta 5432 |
| DataIntegrityViolationException | Constraint violada | revisar dados e regras únicas |
| StudioNotFoundException | Estúdio inexistente | validar `studioId` |
| LazyInitializationException | Relação carregada fora da transação | revisar service/repository |
| Could not determine dialect | JDBC não acessível | voltar ao datasource e à autenticação |

### Próximos passos Angular, somente depois do backend estável

Aprenda esta ordem, sem adicionar bibliotecas novas:

1. `StudioService.findAll()` devolve `Observable<Studio[]>`.
2. `studios.ts` usa `inject`, `ngOnInit` e `subscribe`.
3. `studios.html` usa `@if` e `@for`.
4. Adicione estados `loading`, `error` e `studios`.
5. Substitua `studios.html` por uma tabela ou cards.
6. Adicione reactive forms.
7. Trate `HttpErrorResponse` e `ProblemDetail`.
8. Adicione PUT e DELETE.
9. Repita o padrão em Jogos.

Código mínimo para leitura:

```typescript
export class Studios implements OnInit {
  private readonly studioService = inject(StudioService);

  readonly studios = signal<Studio[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal('');

  ngOnInit(): void {
    this.studioService.findAll().subscribe({
      next: (studios) => {
        this.studios.set(studios);
        this.loading.set(false);
      },
      error: () => {
        this.errorMessage.set('Could not load studios.');
        this.loading.set(false);
      },
    });
  }
}
```

Como este projeto usa Angular zoneless, o estado usado pelo template deve usar
signals. Portanto, prefira `studios()`, `loading()` e `errorMessage()` no
template e `signal.set()`/`signal.update()` no componente. O exemplo antigo de
estado mutável comum não deve ser copiado para esta aplicação.

Template mínimo:

```html
@if (loading()) {
  <p>Loading...</p>
}

@if (errorMessage()) {
  <p role="alert">{{ errorMessage() }}</p>
}

@for (studio of studios(); track studio.id) {
  <p>{{ studio.name }} - {{ studio.country }}</p>
}
```

Não mostre o `detail` interno de `ProblemDetail` como erro inesperado. Para
erros conhecidos, o Angular pode mostrar `title` ou `fields`; para `500`,
mostre uma mensagem genérica e registre o evento no console se necessário.

## Próxima fase — estratégia de testes automatizados

Os testes atuais já cobrem parte do backend, mas a melhor evolução não é
trocar todos os testes por um único tipo. O ideal é uma pirâmide:

```text
Mais rápidos
  Unit tests de Service
  Controller tests com MockMvc
  Integration tests com PostgreSQL real/Testcontainers
Menos rápidos
```

### 1. Testes unitários do Service

Usar JUnit 5 com Mockito.

Cobrir:

- criar estúdio;
- criar jogo com estúdio existente;
- rejeitar jogo com estúdio inexistente;
- buscar recurso existente;
- lançar `StudioNotFoundException`;
- lançar `GameNotFoundException`;
- atualizar;
- excluir.

Esses testes não usam Docker nem PostgreSQL e são rápidos.

### 2. Testes do Controller

Usar `@WebMvcTest` ou `MockMvc`.

Cobrir:

- códigos HTTP;
- JSON de entrada;
- JSON de saída;
- validação de DTO;
- respostas `ProblemDetail`;
- rota inexistente;
- JSON inválido;
- método HTTP não permitido.

A recomendação oficial do Spring é usar o mecanismo de teste que corresponde
à camada testada, em vez de iniciar o contexto completo para toda classe.

### 3. Testes de integração com PostgreSQL

Para o banco real, a melhor escolha é **Testcontainers**.

Requisitos:

- Docker Desktop instalado;
- Docker Engine em execução;
- dependências de testcontainers no Maven;
- imagem PostgreSQL fixa, por exemplo `postgres:17-alpine`.

Exemplo conceitual:

```java
@Testcontainers
@SpringBootTest
class StudioRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:17-alpine");
}
```

Com `@ServiceConnection`, o Spring Boot configura automaticamente o datasource
do container. Isso evita copiar a URL, o usuário e a senha da máquina local.

Dependências Maven recomendadas:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-testcontainers</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>postgresql</artifactId>
    <scope>test</scope>
</dependency>

<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>junit-jupiter</artifactId>
    <scope>test</scope>
</dependency>
```

### Por que não usar H2 neste projeto

H2 pode ser útil para aprender Spring Data, mas PostgreSQL e H2 podem diferir
em:

- constraints;
- dialect SQL;
- geração de esquema;
- tipos;
- validação de relacionamentos;
- comportamento de transações;
- integração específica do PostgreSQL.

Como o projeto é publicado como exemplo profissional, Testcontainers oferece
mais confiança porque o teste usa o mesmo banco definido no ambiente real.

### Perfis de teste

Criar:

```text
src/test/resources/application-test.properties
```

Com:

```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.open-in-view=false
spring.jpa.show-sql=false
```

Não guardar usuário ou senha reais nesse arquivo. `@ServiceConnection`
fornece os dados temporários do container.

### Ordem de implementação dos testes

1. revisar os testes existentes;
2. remover dependência de credenciais locais;
3. manter testes unitários de service;
4. adicionar testes `MockMvc`;
5. instalar Docker Desktop;
6. adicionar Testcontainers;
7. testar repositories reais;
8. testar fluxo Studio -> Game;
9. executar toda a suíte por `.\mvnw.cmd test`;
10. executar o build sem Docker separado apenas quando necessário.

### Execução atual

Comandos:

```powershell
.\mvnw.cmd test
.\mvnw.cmd clean test
```

O primeiro executa a suíte existente. O segundo limpa classes geradas antes
de recompilar e executar os testes.

### Próximos passos frontend

Somente depois do backend estar estável:

1. ambiente Angular por `environment.ts`;
2. tela de listagem de estúdios;
3. estado de carregamento;
4. estado vazio;
5. estado de erro;
6. formulário reativo;
7. cadastro;
8. edição;
9. exclusão;
10. repetir para jogos.

### Fontes oficiais consultadas

- Spring Framework `@ExceptionHandler`:
  https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html
- Spring MVC REST error responses / `ProblemDetail`:
  https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html
- Spring Data JPA: repositories and CRUD:
  https://docs.spring.io/spring-data/jpa/reference/repositories/core-concepts.html
- Angular HTTP client:
  https://angular.dev/guide/http
- Angular standalone components:
  https://angular.dev/guide/components
- Angular template control flow:
  https://angular.dev/guide/templates/control-flow
- Angular reactive forms:
  https://angular.dev/guide/forms/reactive-forms

## Plano de execucao — MVP Angular sem ampliar o escopo

Esta secao registra a proxima etapa de trabalho. **Ela e um guia; os exemplos
abaixo ainda precisam ser implementados no frontend.** A prioridade e terminar
o CRUD de estudios e depois repetir o mesmo padrao para jogos, usando a API que
ja existe. Nao e necessario criar novos campos, alterar o banco, instalar
bibliotecas ou iniciar uma integracao diferente.

### Objetivo e limites do MVP

Ao final, pela interface Angular sera possivel:

1. consultar os estudios que estao salvos no PostgreSQL;
2. cadastrar um estudio;
3. editar o nome e o pais de um estudio;
4. excluir um estudio quando a API permitir;
5. repetir as operacoes para jogos, selecionando um estudio existente;
6. atualizar a pagina e confirmar que os dados continuam persistidos.

Fora do escopo por enquanto: imagens, progresso, horas jogadas, notas,
autenticacao, perfis, compartilhamento, pesquisa avancada e novos campos de
status. O status `NOT_PLAYED`/`PLAYING`/`COMPLETED` ainda nao faz parte do
contrato atual da API; nao o inclua no formulario Angular ate que exista uma
decisao e implementacao correspondente no backend.

### Onde abrir cada projeto e como iniciar

Os projetos continuam separados:

| Tarefa | Aplicacao | IDE |
|---|---|---|
| Iniciar PostgreSQL e o backend Spring Boot | `C:\Users\netoi\IdeaProjects\GameShelf` | IntelliJ IDEA |
| Implementar a interface Angular | `C:\Users\netoi\IdeaProjects\gameshelf-frontend` | VS Code |

No **IntelliJ**, abra o projeto backend. Inicie o PostgreSQL, abra o terminal
integrado e execute:

```powershell
cd C:\Users\netoi\IdeaProjects\GameShelf
.\scripts\run-dev.ps1
```

Informe a senha PostgreSQL que ja funciona no seu ambiente quando o script
solicitar. Mantenha esse terminal aberto. Confirme no log que a aplicacao
iniciou e esta ouvindo na porta `8080`; `BUILD SUCCESS` sozinho nao confirma
que o servidor iniciou.

No **VS Code**, abra a pasta do frontend, use um segundo terminal integrado e
execute:

```powershell
cd C:\Users\netoi\IdeaProjects\gameshelf-frontend
npm start
```

Abra `http://localhost:4200`. O backend precisa continuar executando para que
as chamadas HTTP funcionem.

Antes de mexer na tela, faca uma verificacao pequena no terminal do VS Code:

```powershell
Invoke-RestMethod -Method Get -Uri "http://localhost:8080/api/studios"
```

Uma resposta `[]` e valida: significa que a API respondeu e ainda nao ha
estudios cadastrados. Se houver erro de conexao, confira primeiro o terminal
do IntelliJ e o endereco/porta; nao comece alterando CORS ou a senha sem
evidencia de que esse e o problema.

### Contrato que o Angular deve respeitar

O CRUD de estudios ja existe no backend:

| Operacao | HTTP | URL | Sucesso esperado |
|---|---|---|---|
| Listar estudios | GET | `/api/studios` | `200` e uma lista |
| Consultar um estudio | GET | `/api/studios/{id}` | `200` e um estudio |
| Criar estudio | POST | `/api/studios` | `201` e o estudio criado |
| Editar estudio | PUT | `/api/studios/{id}` | `200` e o estudio atualizado |
| Excluir estudio | DELETE | `/api/studios/{id}` | `204` sem corpo |

Exemplo de corpo aceito para criacao e edicao:

```json
{
  "name": "Example Studio",
  "country": "Canada"
}
```

`name` e `country` sao obrigatorios. O backend limita `name` a 120 caracteres
e `country` a 80. A resposta tambem inclui `id`. Esses formatos ja estao
representados por `Studio` e `StudioRequest` em
`src/app/core/models/studio.model.ts`; nao duplique os tipos dentro do
componente.

O `StudioService` ja implementa `findAll`, `findById`, `create`, `update` e
`delete`. A tela deve chamar esse servico, nao construir URLs nem usar
`HttpClient` diretamente no template.

### Etapa A — confirmar e manter a listagem de estudios

No **VS Code**, arquivos principais:

```text
src/app/features/studios/studios/studios.ts
src/app/features/studios/studios/studios.html
src/app/features/studios/studios/studios.scss
src/app/features/studios/studio.service.ts
```

A pagina atual ja carrega estudios e mostra carregamento, erro, estado vazio
ou cards. Ela usa signals, importante porque o projeto Angular esta em modo
zoneless. Mantenha o padrao:

```typescript
readonly studios = signal<Studio[]>([]);
readonly loading = signal(true);
readonly errorMessage = signal('');
```

Para carregar novamente a lista depois de uma mudanca, extraia a chamada para
um metodo `loadStudios()`. Esse metodo deve limpar o erro anterior, ativar o
carregamento e atualizar os signals tanto em sucesso quanto em erro. Evite
copiar a mesma chamada HTTP em varios lugares.

Ao concluir esta etapa, confirme no navegador:

- aparece `No studios yet` quando a API devolve `[]`;
- aparece cada estudio depois de ser criado pela API;
- recarregar a pagina chama novamente `GET /api/studios`;
- um backend desligado mostra uma mensagem de erro em vez de ficar carregando
  indefinidamente.

### Etapa B — criar o primeiro estudio pelo formulario

Use um formulario reativo simples na pagina de Estudios. O formulario e
responsavel por validar os valores; o servico e responsavel pelo HTTP; o
backend continua sendo a autoridade final de validacao.

No componente standalone, importe `ReactiveFormsModule` em `imports` e use
validadores alinhados com o DTO:

```typescript
import { ReactiveFormsModule } from '@angular/forms';
import { FormControl, FormGroup, Validators } from '@angular/forms';

// Dentro do @Component:
imports: [ReactiveFormsModule],

// Dentro da classe:
readonly studioForm = new FormGroup({
  name: new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(120)],
  }),
  country: new FormControl('', {
    nonNullable: true,
    validators: [Validators.required, Validators.maxLength(80)],
  }),
});
readonly saving = signal(false);
```

No `studios.html`, o formulario pode seguir este formato. Mensagens de
validacao so devem aparecer depois que o usuario tocar no campo:

```html
<form [formGroup]="studioForm" (ngSubmit)="saveStudio()">
  <label for="studio-name">Name</label>
  <input id="studio-name" formControlName="name" />
  @if (studioForm.controls.name.touched &&
       studioForm.controls.name.hasError('required')) {
    <p role="alert">Name is required.</p>
  }

  <label for="studio-country">Country</label>
  <input id="studio-country" formControlName="country" />
  @if (studioForm.controls.country.touched &&
       studioForm.controls.country.hasError('required')) {
    <p role="alert">Country is required.</p>
  }

  <button type="submit" [disabled]="saving()">Save studio</button>
</form>
```

A ideia de `saveStudio()` e:

1. se o formulario for invalido, chamar `markAllAsTouched()` e nao enviar;
2. ativar `saving` e limpar a mensagem de erro anterior;
3. enviar `studioForm.getRawValue()` para `studioService.create(...)`;
4. em sucesso, incluir o objeto retornado pela API em `studios`, limpar o
   formulario e desativar `saving`;
5. em erro, manter os valores digitados, mostrar uma mensagem legivel e
   desativar `saving`.

Exemplo do tratamento de sucesso para atualizar a lista sem uma segunda
chamada GET:

```typescript
this.studioService.create(this.studioForm.getRawValue()).subscribe({
  next: (createdStudio) => {
    this.studios.update((current) => [...current, createdStudio]);
    this.studioForm.reset();
    this.saving.set(false);
  },
  error: () => {
    this.errorMessage.set('Could not save the studio. Please try again.');
    this.saving.set(false);
  },
});
```

Esse trecho mostra a ideia, nao substitui os passos de validacao nem a
desativacao do botao durante o envio. Use mensagens em ingles para manter a
interface existente consistente. Nao mostre detalhes internos de excecoes ou
stack traces na tela.

Teste pelo navegador criando um estudio real. Depois atualize a pagina e
confirme que ele veio do banco, nao apenas do estado temporario do Angular.
Confirme tambem que nome e pais vazios nao sao enviados.

### Etapa C — editar estudios

Para manter o formulario pequeno, reutilize o mesmo formulario para criar e
editar. Um signal indica se ha um registro em edicao:

```typescript
readonly editingStudioId = signal<number | null>(null);
```

O botao **Edit** deve preencher o formulario e ativar esse identificador:

```typescript
editStudio(studio: Studio): void {
  this.editingStudioId.set(studio.id);
  this.studioForm.setValue({
    name: studio.name,
    country: studio.country,
  });
}
```

No salvamento, escolha `create(request)` quando o identificador for `null` e
`update(id, request)` quando houver uma edicao. Em ambos os casos, a API
devolve o objeto salvo. Substitua o item correspondente no signal com
`map`, em vez de alterar o objeto existente diretamente:

```typescript
this.studios.update((current) =>
  current.map((studio) =>
    studio.id === savedStudio.id ? savedStudio : studio,
  ),
);
```

Depois de salvar, voltar ao modo de criacao limpa `editingStudioId` e o
formulario. Ofereca tambem **Cancel** para sair da edicao sem enviar uma
requisicao. O texto do botao de submissao pode mudar para `Update studio`
durante a edicao.

Teste: edite nome e pais, salve, confira a resposta visual e atualize a pagina.
Os valores devem continuar atualizados.

### Etapa D — excluir estudios com seguranca

Inclua um botao **Delete** em cada card. Peça confirmacao antes de enviar o
DELETE. Em sucesso, remova somente o item correspondente do signal:

```typescript
this.studios.update((current) =>
  current.filter((studio) => studio.id !== deletedId),
);
```

Em erro, mantenha o item na tela e mostre uma mensagem. Um estudio pode estar
referenciado por jogos; nesse caso, a constraint do banco pode impedir a
exclusao. Nao apague jogos automaticamente e nao adicione cascade delete como
atalho. Se a API rejeitar a operacao, comunique o erro de forma clara e deixe
os dados intactos. Teste primeiro com um estudio sem jogos associados.

### Etapa E — validar e fechar o CRUD de estudios

Antes de considerar a etapa pronta:

- [ ] listar funciona com itens e com lista vazia;
- [ ] formulario vazio mostra validacao e nao chama a API;
- [ ] criar funciona e permanece depois de atualizar a pagina;
- [ ] editar funciona e permanece depois de atualizar a pagina;
- [ ] cancelar edicao nao altera o dado;
- [ ] excluir um estudio sem jogos funciona;
- [ ] erro do servidor aparece sem apagar/ocultar dados existentes;
- [ ] botoes de envio nao permitem cliques repetidos enquanto a requisicao esta
      ativa;
- [ ] nenhuma senha ou segredo foi colocado no Angular, propriedades ou Git.

No **VS Code**, execute:

```powershell
npm run build
npm test
```

O build verifica compilacao e tipos. `npm test` executa os testes Angular; se
o runner abrir em modo interativo, conclua a execucao pelo terminal e confira
o resultado. Adicione testes de componente para os estados principais
(carregando, lista vazia, sucesso e erro) conforme o padrao ja configurado,
sem instalar outro framework.

No **IntelliJ**, execute os testes do backend:

```powershell
.\mvnw.cmd test
```

Se somente o frontend mudou, os testes Java ainda sao uma verificacao de
regressao util. Se o teste falhar, leia a primeira causa real no output e
resolva antes de avancar.

### Etapa F — CRUD de jogos, somente depois dos estudios

Reaproveite o padrao aprovado, sem refatorar tudo ao mesmo tempo. O contrato
atual do frontend para um jogo e:

```typescript
export interface GameRequest {
  title: string;
  releaseYear: number;
  studioId: number;
}
```

`GameService` ja possui os cinco metodos HTTP. O formulario de jogo precisa de
titulo, ano de lancamento e selecao de um estudio existente. Antes de salvar,
carregue estudios com `StudioService.findAll()`; se a lista estiver vazia,
explique que e preciso cadastrar um estudio primeiro.

Exemplo de uma opcao de select que conserva o ID numerico:

```html
<select formControlName="studioId">
  @for (studio of studios(); track studio.id) {
    <option [ngValue]="studio.id">{{ studio.name }}</option>
  }
</select>
```

Garanta que `releaseYear` e `studioId` sejam enviados como numeros, nao como
texto. Deixe as regras de ano alinhadas com os validadores atuais do backend,
consultando `GameRequest` antes de escolher limites no Angular. A resposta
`Game` contem tambem `studioName`, que pode ser exibido na lista.

Implemente nessa ordem: listar jogos, criar, editar, excluir. Em cada
operacao, mostre carregamento/erro, atualize os signals apenas apos sucesso e
confirme persistencia com recarga da pagina. Ao excluir jogo, confirme a
operacao; nao adicione imagens ou status de progresso nesta etapa.

### Ordem resumida para a proxima sessao

1. **IntelliJ:** iniciar PostgreSQL e Spring Boot.
2. **VS Code:** confirmar `GET /api/studios` e abrir a tela.
3. **VS Code:** concluir formulario de criacao de estudio.
4. **VS Code:** adicionar edicao e cancelamento.
5. **VS Code:** adicionar exclusao e tratar o caso de jogos associados.
6. **VS Code e IntelliJ:** executar build, testes e checklist manual.
7. So apos o CRUD de estudios estar estavel, comecar listagem/cadastro de
   jogos.

Trabalhe em um passo por vez. Depois de cada operacao, teste antes de
acrescentar a proxima. O criterio de pronto e a operacao funcionar pela
interface e continuar correta apos recarregar a pagina.

## Horas jogadas — implementacao local no Angular

A tela **Games** agora permite informar manualmente quantas horas foram
jogadas em cada jogo. Esse recurso e intencionalmente independente da API:
nao foi adicionado campo ao DTO, entidade, controller ou banco PostgreSQL.
O CRUD normal do jogo continua enviando somente `title`, `releaseYear` e
`studioId` para o backend.

### Onde a funcionalidade foi implementada

No projeto frontend, abra pelo **VS Code**:

```text
src/app/features/games/games/games.ts
src/app/features/games/games/games.html
src/app/features/games/games/games.scss
```

- `games.ts` guarda, valida, carrega e persiste as horas.
- `games.html` exibe o total de horas e os controles **Hours**, **Save time**
  e **Clear** em cada card.
- `games.scss` organiza os controles dentro dos cards e adapta o layout para
  telas menores.

### Como os dados sao associados a cada jogo

O componente mantem os valores em um signal com o tipo
`Record<number, number>`:

```typescript
readonly playtimeHours = signal<Record<number, number>>({});
```

A chave e o `id` persistente do jogo retornado pela API; o valor e a
quantidade de horas informada manualmente. Assim, as horas nao dependem da
posicao do card na lista e continuam associadas ao mesmo registro depois de
editar o titulo ou atualizar a pagina.

### Persistencia no navegador

O navegador oferece `localStorage`, que guarda texto por chave. A aplicacao
usa esta chave versionada:

```typescript
private readonly playtimeStorageKey = 'gameshelf.playtime-hours.v1';
```

Antes de exibir a pagina, `loadPlaytime()` le esse valor e converte o JSON
para o signal. Ao salvar, `savePlaytime(gameId)` monta uma copia do registro
e persiste o JSON:

```typescript
const updated = {
  ...this.playtimeHours(),
  [gameId]: hours,
};

localStorage.setItem(this.playtimeStorageKey, JSON.stringify(updated));
this.playtimeHours.set(updated);
```

Um exemplo simplificado do texto guardado pelo navegador:

```json
{
  "3": 12.5,
  "8": 0
}
```

As chaves aparecem como texto no JSON porque esse formato nao possui chaves
numericas; ao carregar, a aplicacao converte cada chave de volta para um ID e
valida que o ID seja positivo e seguro e que as horas sejam numeros finitos
maiores ou iguais a zero. Se os dados estiverem corrompidos, a aplicacao
mostra uma mensagem e nao os substitui silenciosamente.

### Como usar pela interface

1. Inicie o PostgreSQL e o backend normalmente no **IntelliJ** e o Angular
   pelo **VS Code**.
2. Na aplicacao aberta em `http://localhost:4200`, entre em **Games**.
3. Em um card, digite um numero de horas no campo **Hours**. Valores
   fracionarios sao aceitos; por exemplo, `2.5`.
4. Clique em **Save time**. O total exibido no card sera atualizado.
5. Use **Clear** para remover as horas salvas daquele jogo. O valor removido
   equivale a zero horas registradas.

O componente rejeita campo vazio, texto que nao seja um numero, valores
negativos e valores nao finitos. Ele tambem informa se o navegador nao
permitir acesso ou gravacao no `localStorage`, em vez de mostrar uma
confirmacao falsa.

Depois que um DELETE de jogo for confirmado com sucesso pelo backend, a
aplicacao remove tambem as horas associadas a esse ID do armazenamento local.
Se o backend falhar ao excluir o jogo, as horas locais sao mantidas.

### Limites importantes

- As horas sao dados manuais: nao ha cronometro nem contagem automatica.
- Os dados ficam somente no navegador e perfil usados para a aplicacao.
- Outro navegador, outro computador ou uma limpeza dos dados do site nao
  compartilha/conserva esses valores.
- A metrica nao aparece no PostgreSQL, na resposta da API ou em outro
  dispositivo. Isso e esperado, pois o backend nao foi alterado.
- O jogo continua sendo criado, editado e excluido pela API; apenas a metrica
  usa armazenamento local.

Para persistir e sincronizar as horas entre dispositivos no futuro, seria
necessario implementar o campo no backend e no banco. Isso e uma evolucao
separada, nao necessaria para a funcionalidade atual da demonstracao.

## Cadastro, confirmacao de e-mail e bibliotecas isoladas

O cadastro pede nome de usuario, e-mail e senha. Username e e-mail sao
normalizados para minusculas; username aceita de 3 a 30 caracteres (`A-Z`,
`a-z`, numeros, `_` e `-`), e a senha aceita de 12 a 72. A senha original
nunca e persistida: Spring Security usa `Pbkdf2PasswordEncoder`.

Uma conta nova comeca pendente e nao cria sessao. O backend gera um token
aleatorio de uso unico, guarda somente seu SHA-256 e envia por e-mail um link
valido por 24 horas. O frontend apresenta uma confirmacao explicita antes de
enviar o token ao backend (evita confirmar apenas por abrir o link). Depois da
validacao, o token e eliminado, a conta e ativada e a pessoa pode entrar. O
reenvio nao revela se um e-mail existe e tem intervalo minimo de um minuto por
conta. A tentativa de login com senha correta mas e-mail pendente retorna
`403`; senha incorreta continua retornando `401`.

Cada conta possui sua propria biblioteca de jogos e estudios. As contas
anteriores que nao tinham e-mail ficam pendentes, sem apagar usuario ou dados.
Elas podem acessar `/recover-account`, informar username, senha atual e e-mail,
e confirmar o link recebido para manter a mesma biblioteca. A conta `demo` e
confirmada pelo bootstrap e continua usando a senha definida no script.

### Iniciar os dois projetos

No **IntelliJ**, inicie o PostgreSQL se necessario. Em outro terminal do
projeto backend, inicie o servidor local de e-mail de desenvolvimento:

```powershell
docker compose up -d mailpit
```

O Mailpit escuta SMTP em `localhost:1025` e mostra as mensagens em
`http://localhost:8025`; ele nao envia e-mails externos. Depois, rode no
IntelliJ:

```powershell
.\scripts\run-dev.ps1
```

O script solicita a senha do PostgreSQL e uma senha da conta `demo` (12 a 72
caracteres). A senha demo e aplicada a essa conta a cada inicializacao; nao a
coloque no codigo ou no Git. No **VS Code**, inicie o Angular:

```powershell
npm start
```

Abra `http://localhost:4200`, escolha **Create account**, preencha username,
e-mail e senha, e clique no link na caixa de entrada do Mailpit. Na tela de
confirmacao, pressione **Confirm email address** e entao entre em **Sign in**.
O botao **Sign out** encerra a sessao.

Para usar um provedor SMTP real, defina as variaveis de ambiente do processo do
backend: `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`,
`MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM` e
`GAMESHELF_FRONTEND_URL`. Nao adicione credenciais ao codigo, Angular ou Git.
Se o SMTP estiver indisponivel, o cadastro retorna `503` e a transacao nao
mantem uma conta criada sem que a mensagem tenha sido enviada.

### Fluxo de autenticacao e isolamento

1. Angular solicita o token CSRF e verifica uma sessao existente em
   `/api/auth/me`.
2. Cadastro envia username, e-mail e senha a `POST /api/auth/register`. O
   backend armazena o usuario pendente, token hash/expiracao e envia a mensagem
   por SMTP. A senha nao autentica essa sessao antes da verificacao.
3. O link leva a `/verify-email?token=...`. A pagina nao confirma
   automaticamente: a pessoa clica no botao, e Angular envia o token a
   `POST /api/auth/verify-email`. O backend procura o hash, exige que nao tenha
   expirado, confirma o usuario e remove o token.
4. `POST /api/auth/verification/resend` permite pedir outro link. A resposta e
   generica para nao confirmar se um e-mail esta cadastrado; o cooldown e
   controlado no backend. `POST /api/auth/legacy-email` permite associar e
   confirmar e-mail em contas antigas mediante username e senha atuais, sem
   perder o proprietario dos jogos/estudios.
5. Login envia usuario/senha a `POST /api/auth/login`. Spring Security valida
   primeiro a senha PBKDF2; somente depois o backend verifica o estado do
   e-mail e cria a sessao HTTP. O frontend guarda o usuario em memoria e o
   cookie da sessao e HttpOnly.
6. O interceptor Angular envia o cookie da sessao e inclui CSRF em requisicoes
   de escrita. `POST /api/auth/logout` encerra a sessao.
7. Os controllers passam o usuario autenticado aos services. Consultas e
   alteracoes filtram por proprietario, inclusive ao associar um jogo a um
   estudio. Um usuario nao pode consultar nem vincular recursos de outra conta.
8. Username ou e-mail duplicado retorna `409 Conflict` como `ProblemDetail`;
   dados invalidos retornam `400`.

No primeiro inicio apos a mudanca, Hibernate cria a tabela de tokens e as
colunas de e-mail/estado de verificacao. Contas antigas sem email permanecem
com o estado pendente ate completarem `/recover-account`; nenhum dado da
biblioteca e removido. O bootstrap confirma a conta `demo` e atribui a ela os
registros antigos de `studios` e `games` cujo `owner_id` ainda esteja nulo.

### Servico de e-mail local e configuracao SMTP

`compose.yaml` inicia Mailpit somente em loopback, com SMTP em `1025` e painel
em `8025`. A aplicacao usa esses valores por padrao. Para trocar de provedor,
defina `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`,
`MAIL_SMTP_AUTH`, `MAIL_SMTP_STARTTLS`, `MAIL_FROM` e `GAMESHELF_FRONTEND_URL`
no ambiente do backend. O ultimo deve apontar para a origem Angular que deve
receber o link. Nunca exponha senha SMTP no Angular ou no repositorio.

O backend e o limite de seguranca: guards Angular melhoram a navegacao, mas
nao substituem autorizacao no servidor. CORS continua limitado a
`http://localhost:4200` no ambiente local. Antes de publicar o servico,
configure HTTPS, protecao contra tentativas automatizadas e gestao de segredos
apropriada para producao.

Os testes Spring verificam a protecao dos endpoints, sessao, CSRF, e a
normalizacao do usuario/hash de senha no cadastro, a confirmacao do token e o
fluxo de contas antigas. `npm run build` e `npm test -- --watch=false` validam
a interface Angular com login, cadastro, reenvio e confirmacao.
