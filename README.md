# GameShelf

API REST para catálogo e gerenciamento de jogos e estúdios, desenvolvida com Java e Spring Boot.

O projeto está sendo construído em etapas para praticar criação de APIs, arquitetura em camadas, persistência com PostgreSQL, validação, testes e documentação.

## Status atual

O backend inicial e os CRUDs principais foram implementados:

- projeto Maven criado com Spring Boot;
- Java 25 configurado;
- Spring Boot 4.1.1;
- Maven Wrapper incluído;
- aplicação principal criada;
- endpoint de verificação criado;
- CRUD de `Studio` e `Game`;
- relacionamento `Game`–`Studio`;
- validação com DTOs;
- tratamento de erros com `ProblemDetail`;
- cadastro e login com Spring Security, sessão HTTP e proteção CSRF;
- biblioteca de jogos e estúdios isolada por conta;
- testes automatizados de service e controller.

Endpoint disponível:

```text
GET http://localhost:8080/api/health
```

Resposta esperada:

```text
GameShelf API is running!
```

### Cadastro e autenticacao

Antes do primeiro cadastro local, inicie o Mailpit pela pasta do backend:

```powershell
docker compose up -d mailpit
```

O painel local de mensagens fica em `http://localhost:8025`. No Angular, abra
**Create account** e informe username, e-mail e senha. Nomes de usuario aceitam
3–30 letras, numeros, `_` e `-`; senhas devem ter 12–72 caracteres. A senha e
armazenada como hash PBKDF2. O cadastro envia um link de confirmacao, valido
por 24 horas; somente depois de confirma-lo a pessoa consegue entrar. O reenvio
do link tem intervalo minimo de um minuto por conta.

A conta `demo` continua disponivel. Ao iniciar pelo script, informe a senha do
PostgreSQL e defina uma senha demo com pelo menos 12 caracteres. Ela fica
somente na memoria do processo e atualiza a senha da conta demo no banco a cada
inicializacao. Registros existentes sem proprietario sao atribuidos a `demo`
durante o bootstrap; nao salve senhas no codigo ou no Git.

Contas criadas antes da inclusao de e-mail podem informar um endereco na tela
**Have an older account without email?** (`/recover-account`), usando o username
e a senha atuais. O sistema envia a confirmacao e conserva a biblioteca. A conta
`demo` nao precisa de confirmacao.

Para desenvolvimento, o Mailpit recebe as mensagens localmente sem envia-las
pela internet. Para outro servidor SMTP, configure no ambiente do backend
`MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SMTP_AUTH`,
`MAIL_SMTP_STARTTLS` e `MAIL_FROM`; ajuste `GAMESHELF_FRONTEND_URL` para o
endereco publicado do Angular. Nunca coloque credenciais no frontend, em
`application.properties` ou no Git.

Os endpoints `POST /api/auth/register`, `/api/auth/verify-email`,
`/api/auth/verification/resend` e `/api/auth/legacy-email` atendem o ciclo de
confirmacao. Login continua usando `POST /api/auth/login`; os endpoints de
escrita exigem CSRF e os demais `/api/**` exigem uma sessao autenticada.

### CRUD de estúdios e jogos

Os endpoints de estudios estao disponiveis em `/api/studios`:

```text
POST   /api/studios
GET    /api/studios
GET    /api/studios/{id}
PUT    /api/studios/{id}
DELETE /api/studios/{id}
```

Exemplo de cadastro:

```json
{
  "name": "Team Cherry",
  "country": "Austrália"
}
```

O backend de estúdios e jogos está implementado. A interface Angular será
desenvolvida em um projeto frontend separado.

O CRUD de jogos está disponível em `/api/games` e exige um `studioId` existente:

```text
POST   /api/games
GET    /api/games
GET    /api/games/{id}
PUT    /api/games/{id}
DELETE /api/games/{id}
```

Exemplo de cadastro:

```json
{
  "title": "Hollow Knight",
  "releaseYear": 2017,
  "studioId": 1
}
```

## Tecnologias

- Java 25
- Spring Boot 4.1.1
- Spring Web
- Spring Data JPA
- PostgreSQL
- Bean Validation
- Maven
- JUnit e Spring Boot Test
- Postman para testar a API

## Pré-requisitos

- JDK 25 instalado;
- IntelliJ IDEA;
- PostgreSQL, quando a etapa de persistência for iniciada;
- Git, para versionamento.

O Maven não precisa estar instalado globalmente. O projeto possui Maven Wrapper.

Confirme o Java:

```powershell
java -version
javac -version
```

## Como executar

### Pelo IntelliJ IDEA

1. Abra a pasta do projeto no IntelliJ.
2. Confirme o JDK 25 em **File > Project Structure > Project SDK**.
3. Aguarde o IntelliJ importar o `pom.xml`.
4. Abra `src/main/java/com/gameshelf/GameshelfApplication.java`.
5. Execute o método `main` pelo botão verde.
6. Aguarde a mensagem de inicialização no console.

### Pelo terminal

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Use o script para iniciar o servidor com as credenciais locais solicitadas:

```powershell
.\scripts\run-dev.ps1
```

O script solicita a senha PostgreSQL e a senha da conta demo, se ainda nao
estiverem definidas no processo. Use `Ctrl+C` para parar o servidor.

Para executar os testes:

```powershell
.\mvnw.cmd test
```

Com a aplicação em execução, acesse `http://localhost:8080/api/health` no navegador ou faça requisições ao CRUD pelo Postman. O navegador é apropriado para os endpoints `GET`; para `POST`, `PUT` e `DELETE`, use Postman, Insomnia ou `curl`.

## Estrutura atual

```text
src/
├── main/
│   ├── java/com/gameshelf/
│   │   ├── GameshelfApplication.java
│   │   └── controller/
│   │       └── HealthController.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/gameshelf/
        └── GameshelfApplicationTests.java
```

`GameshelfApplication` inicia o Spring Boot. `HealthController` recebe `GET /api/health` e devolve uma resposta simples para confirmar que a aplicação está funcionando.

## Interface gráfica

O projeto atual é um **backend**, não uma aplicação HTML. O Spring Boot inicia um servidor HTTP e disponibiliza endpoints; ele não cria automaticamente uma tela gráfica.

Neste momento, a API pode ser usada por:

- navegador, para endpoints GET simples;
- Postman;
- outro frontend web;
- aplicativo mobile ou desktop.

Quando o CRUD estiver pronto, poderemos criar uma interface gráfica separada. As opções principais serão:

1. **Frontend separado com React ou Angular**: melhor opção para uma interface moderna e desacoplada.
2. **HTML, CSS e JavaScript simples**: opção mais direta para aprender o consumo da API.
3. **Thymeleaf dentro do Spring Boot**: opção para renderizar páginas pelo próprio backend.

A escolha do frontend será feita depois que os endpoints principais estiverem implementados. A API continuará sendo a camada responsável pelos dados e regras de negócio.

## Funcionalidades planejadas

### Estúdios

- cadastrar estúdio;
- listar estúdios;
- buscar estúdio por ID;
- atualizar estúdio;
- excluir estúdio.

### Jogos

- cadastrar jogo;
- listar jogos;
- buscar jogo por ID;
- atualizar jogo;
- excluir jogo.

O cadastro e a atualização de jogos verificam se o estúdio informado existe. Um
estúdio inexistente gera `404 Not Found`.

### Relacionamentos e regras

- um estúdio pode possuir vários jogos;
- cada jogo pertence a um estúdio;
- um jogo só pode ser associado a um estúdio existente;
- dados inválidos devem ser rejeitados;
- erros devem retornar respostas HTTP coerentes.

### Evoluções

- gêneros de jogos;
- filtros e paginação;
- tratamento global de exceções;
- testes de regras e endpoints;
- documentação da API;
- interface gráfica.

## Ordem de implementação

O projeto será desenvolvido em etapas pequenas. Cada etapa deve ser executada, testada e revisada antes do início da próxima.

### Etapa 1 — Inicialização

- confirmar Java 25 e IntelliJ IDEA;
- configurar o projeto Maven com Spring Boot;
- executar `GameshelfApplication`;
- confirmar que a aplicação inicia sem erros.

### Etapa 2 — Primeiro endpoint

- entender `GameshelfApplication`;
- criar e testar `HealthController`;
- validar `GET /api/health`.

### Etapa 3 — Persistência

- instalar e iniciar o PostgreSQL;
- criar o banco `gameshelf`;
- configurar as variáveis `DB_USERNAME` e `DB_PASSWORD`;
- ativar a conexão com o banco;
- confirmar que a aplicação inicia usando PostgreSQL.

### Etapa 4 — CRUD de estúdios

- criar a entidade `Studio`;
- criar `StudioRepository`;
- criar `StudioService`;
- criar `StudioController`;
- implementar cadastro, listagem, busca, atualização e exclusão;
- testar os endpoints de estúdio.

### Etapa 5 — Jogos e relacionamento

- criar a entidade `Game`;
- relacionar cada jogo a um `Studio`;
- impedir associações com estúdios inexistentes;
- criar o repository, service e controller de jogos;
- implementar o CRUD de jogos.

**Status:** concluída no backend.

### Etapa 6 — Entrada e saída de dados

- criar DTOs de requisição e resposta;
- adicionar validação com Bean Validation;
- evitar a exposição direta das entidades JPA;
- revisar os códigos HTTP retornados.

**Status:** DTOs e validações aplicados a estúdios e jogos.

### Etapa 7 — Erros e qualidade

- criar exceções específicas;
- adicionar tratamento global com `@RestControllerAdvice`;
- criar testes para regras de negócio;
- criar testes para os endpoints principais.

**Status:** `ProblemDetail` e testes unitários/HTTP implementados. Testes de
integração com PostgreSQL continuam como uma etapa específica de ambiente.

### Etapa 8 — Evolução do projeto

- adicionar gêneros;
- adicionar filtros e paginação;
- documentar a API;
- criar exemplos de requisições;
- criar a interface gráfica;
- preparar o README final para publicação no GitHub.

## Banco de dados

O driver do PostgreSQL está declarado no `pom.xml` e a conexão utiliza variáveis de ambiente para manter a senha fora do código.

Quando o PostgreSQL for configurado, serão utilizadas variáveis de ambiente para evitar credenciais no código:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gameshelf
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
```

No Windows, configure as variáveis antes de executar a aplicação:

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "sua senha do PostgreSQL"
.\mvnw.cmd spring-boot:run
```

Não publique senhas, tokens ou outras credenciais no GitHub.

Para validar a conexão local:

```powershell
Test-NetConnection localhost -Port 5432
```

O resultado `TcpTestSucceeded: True` confirma que o serviço está ouvindo. Crie
o banco `gameshelf` no pgAdmin e configure `DB_USERNAME` e `DB_PASSWORD` apenas
na sessão do terminal ou na configuração de execução do IntelliJ.

## Testes automatizados

Execute toda a suíte com:

```powershell
.\mvnw.cmd test
```

Os testes cobrem regras do `StudioService` e `GameService`, rotas HTTP do
`StudioController`, validação de DTOs, respostas `ProblemDetail` e o contexto
Spring. Os testes unitários não dependem da senha do PostgreSQL.

## Respostas de erro

Os erros usam `ProblemDetail`, com `type`, `title`, `status`, `detail` e
`instance`. Erros de validação também possuem a propriedade `fields`, permitindo
que o futuro frontend Angular destaque os campos inválidos.

## Gerar um projeto pelo Spring Initializr

O projeto já foi gerado pelo Spring Initializr e não é necessário gerar outro agora. Para consultar ou criar uma nova base, acesse:

<https://start.spring.io/>

Configuração utilizada:

- Project: Maven;
- Language: Java;
- Spring Boot: 4.1.1;
- Group: `com.gameshelf`;
- Artifact: `gameshelf`;
- Packaging: Jar;
- Java: 25.

Dependências:

- Spring Web;
- Spring Data JPA;
- PostgreSQL Driver;
- Validation;
- Spring Boot DevTools;
- Spring Boot Starter Test.

## Licença

Projeto de estudo desenvolvido para aprendizado de Java, Spring Boot e construção de APIs REST.
