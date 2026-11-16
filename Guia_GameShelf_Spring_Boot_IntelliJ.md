# GAMESHELF API

### Guia de aprendizagem: Java + Spring Boot + IntelliJ IDEA

### Do primeiro projeto até uma API REST organizada, documentada e pronta para apresentar

### no GitHub e no LinkedIn.

| **Projeto** | API para catálogo e gerenciamento de jogos |
| --- | --- |
| **Tecnologias** | Java 25 • Spring Boot • Spring Web • Spring Data JPA |
| **Persistência** | PostgreSQL • Hibernate |
| **Qualidade** | Bean Validation • JUnit • Spring Boot Test |
| **Ferramentas** | IntelliJ IDEA • Maven • Git • Postman |

Material de estudo — construa em etapas. Não tente implementar tudo de uma vez.

1. **O que vamos construir?**

O GameShelf será uma API REST. Isso significa que outros programas — por exemplo, um site, aplicativo ou ferramenta como Postman — poderão conversar com o nosso sistema por meio de requisições HTTP.

O projeto terá como objetivo organizar informações sobre jogos e os estúdios responsáveis por eles. Você vai praticar orientação a objetos, APIs, persistência em banco de dados, validação, arquitetura em camadas e testes.

### Funcionalidades planejadas

- **Jogos:** cadastrar, listar todos, buscar por ID, editar e excluir.
- **Estúdios:** cadastrar, listar, buscar, editar e excluir.
- **Relacionamento:** associar cada jogo a um estúdio.
- **Gêneros:** permitir que um jogo tenha um ou mais gêneros.
- **Regras:** impedir dados inválidos e impedir associações com estúdios inexistentes.
- **Tratamento de erros:** retornar respostas HTTP coerentes quando algo der errado.
- **Testes e documentação:** demonstrar que a API funciona e explicar como executá-la.

### Escopo inicial: não complique antes da hora

Vamos começar com duas entidades principais: **Game** (jogo) e **Studio** (estúdio). O relacionamento inicial será um-para-muitos: um estúdio pode estar associado a vários jogos; cada jogo pertence a um estúdio. Os gêneros entram depois, como uma evolução do projeto.

Essa escolha mantém o primeiro CRUD compreensível. Depois de dominar o relacionamento inicial, você poderá adicionar a relação muitos-para-muitos dos gêneros.

2. **O que é CRUD?**

CRUD é a sigla para quatro operações básicas de manipulação de dados:

| **Operação** | **Significado** | **Exemplo na API** |
| --- | --- | --- |
| Create | Criar | POST /api/games |
| Read | Ler/consultar | GET /api/games |
| Update | Atualizar | PUT /api/games/1 |
| Delete | Excluir | DELETE /api/games/1 |

Uma API não é uma tela gráfica. Ela recebe uma requisição, executa uma lógica e devolve uma resposta — muitas vezes em JSON.

```
GET /api/games/1
Resposta ilustrativa:{
  "id": 1,
  "title": "Hollow Knight",
  "releaseYear": 2017,
  "studioName": "Team Cherry"
}
```

3. **Preparando o ambiente**

### Java / JDK

Instale um JDK. Para este guia, use Java 25 (LTS), desde que sua versão do Spring Initializr ofereça essa opção. JDK é o kit necessário para compilar e executar programas Java. Não basta instalar apenas uma IDE.

No terminal, confira a instalação:

```
java -versionjavac -version
```

Os dois comandos devem mostrar uma versão instalada. Se o terminal disser que o comando não foi encontrado, será necessário corrigir a instalação ou a configuração do PATH/JAVA\_HOME.

### IntelliJ IDEA

1. Abra o IntelliJ IDEA.
2. Escolha **New Project** ou abra o projeto gerado pelo Spring Initializr.
3. Confira em File → Project Structure se o Project SDK está apontando para o JDK instalado.
4. Use o Maven Wrapper incluído no projeto para executar as tarefas Maven sem depender de uma instalação global do Maven.

### Gerando o projeto

Acesse [https://start.spring.io/ ](https://start.spring.io/)e configure:

| **Campo** | **Valor sugerido** |
| --- | --- |
| Project | Maven |
| Language | Java |
| Spring Boot | Versão estável oferecida pelo Initializr |
| Group | com.gameshelf |
| Artifact | gameshelf |
| Name | gameshelf |
| Packaging | Jar |
| Java | 25 |

Adicione estas dependências no Initializr:

- **Spring Web** — criação de endpoints HTTP e controllers REST.
- **Spring Data JPA** — integração com banco de dados usando entidades e repositórios.
- **PostgreSQL Driver** — comunicação com o PostgreSQL.
- **Validation** — validação dos dados recebidos.
- **Spring Boot DevTools** — conveniências durante o desenvolvimento.
- **Spring Boot Starter Test** — ferramentas de teste.

Gere o ZIP, extraia em uma pasta de projetos e abra essa pasta no IntelliJ. Aguarde a IDE importar o Maven e baixar as dependências.

**Atenção:** não copie versões de dependências de tutoriais antigos. Deixe o Initializr montar o pom.xml compatível com a versão selecionada. Se houver diferenças, use o pom.xml gerado pelo seu projeto como referência.

4. **Entendendo a estrutura do projeto**

```
gameshelf/  src/
    main/
      java/
        com/gameshelf/
          GameshelfApplication.java
      resources/
        application.properties
    test/
      java/
  pom.xml  mvnw
  mvnw.cmd
```

- **src/main/java:** código principal da aplicação.
- **src/main/resources:** configurações e recursos, como application.properties.
- **src/test/java:** testes automatizados.
- **pom.xml:** arquivo Maven que declara dependências e configurações.
- **GameshelfApplication.java:** classe principal que inicia o Spring Boot.

### Primeira meta: executar sem erros

Antes de criar entidades ou configurar o banco, execute a classe GameshelfApplication pelo botão verde ao lado do método main. O console deve indicar que a aplicação iniciou. Se ocorrer um erro, pare e resolva-o antes de avançar.

```
@SpringBootApplication
public class GameshelfApplication {
    public static void main(String[] args) {
        SpringApplication.run(GameshelfApplication.class, args);
    }}
```

@SpringBootApplication habilita a configuração principal do Spring Boot e a descoberta de componentes a partir do pacote da classe principal. SpringApplication.run inicia a aplicação.

5. **Primeiro endpoint: entender HTTP e Controller**

Um endpoint é um endereço da API que aceita determinado tipo de requisição. Um Controller recebe a requisição HTTP e define qual código deve ser executado.

```
package com.gameshelf.controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;@RestController
public class HealthController {    @GetMapping("/api/health")
    public String health() {
        return "GameShelf API is running!";
    }}
```

### O que cada anotação faz?

- **@RestController:** informa ao Spring que a classe atende requisições REST e que o retorno será convertido para a resposta HTTP.
- **@GetMapping:** associa o método a uma requisição GET no caminho informado.
- **health():** é o método Java executado quando o endpoint é chamado.

Execute a aplicação e abra no navegador ou no Postman: **http://localhost:8080/api/health**. Você deverá receber a mensagem definida no método.

**Exercício:** altere a mensagem retornada e teste novamente. Depois crie um segundo endpoint GET em /api/about que retorne uma breve descrição da API. Não avance até entender por que o método é chamado quando a URL é acessada.

6. **Arquitetura em camadas**

Em vez de colocar toda a lógica dentro do Controller, vamos separar responsabilidades. Isso facilita manutenção, testes e evolução do projeto.

```
Cliente (Postman / site / aplicativo)              |
              v
        Controller
              |              v
          Service              |
              v
         Repository
              |              v
        PostgreSQL
```

- **Controller:** recebe requisições, lê parâmetros e devolve respostas HTTP.
- **Service:** concentra regras de negócio. Exemplo: verificar se o estúdio existe antes de cadastrar um jogo.
- **Repository:** acessa os dados. O Spring Data JPA cria implementações comuns automaticamente.
- **Entity:** representa uma estrutura persistida no banco de dados.
- **DTO:** define quais dados entram ou saem da API, sem expor diretamente a entidade.

Regra prática: Controller não deve virar o lugar onde todas as regras de negócio são implementadas. Ele deve delegar o trabalho ao Service.

7. **Modelando os dados**

### Entidade Studio

Uma entidade é uma classe Java que representa dados persistidos. Com JPA, usamos anotações para mapear a classe e seus campos para uma tabela.

```
@Entity
public class Studio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String name;
    private String country;
```

```
}
```

@Entity marca a classe como entidade JPA. @Id identifica a chave primária. @GeneratedValue configura a geração do ID. @Column permite configurar detalhes da coluna.

### Entidade Game

```
@Entity
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String title;
    private Integer releaseYear;
    @ManyToOne
    @JoinColumn(name = "studio_id", nullable = false)
    private Studio studio;}
```

@ManyToOne expressa que vários jogos podem apontar para o mesmo estúdio. @JoinColumn define a coluna de chave estrangeira na tabela de jogos.

O relacionamento inverso pode ser representado em Studio com @OneToMany(mappedBy = "studio"). Não é obrigatório criar os dois lados imediatamente. Para o primeiro CRUD, podemos começar com Game apontando para Studio e adicionar o lado inverso quando ele for realmente necessário.

**Importante:** os exemplos mostram a ideia, não classes completas prontas para compilar. Ainda faltam construtores, getters/setters e, depois, DTOs. Vamos adicionar essas partes em etapas.

8. **Configurando PostgreSQL**

Instale e inicie o PostgreSQL localmente. Crie um banco para o projeto, por exemplo:

```
CREATE DATABASE gameshelf;
```

No arquivo src/main/resources/application.properties, configure a conexão. Ajuste usuário e senha para os valores definidos na sua instalação. Não publique credenciais reais no GitHub.

```
spring.datasource.url=jdbc:postgresql://localhost:5432/gameshelfspring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

Configure DB\_USERNAME e DB\_PASSWORD como variáveis de ambiente na execução do IntelliJ. O nome das variáveis deve corresponder exatamente ao usado no arquivo.

Durante o aprendizado, ddl-auto=update pode ajudar a atualizar o esquema. Em um projeto de produção, prefira migrações versionadas, por exemplo com Flyway, em vez de depender dessa opção.

Se o Spring não conseguir conectar, verifique se o serviço PostgreSQL está ativo, se o banco existe, se a porta está correta e se usuário e senha estão certos.

9. **Repository, Service e Controller**

### Repository

O Repository é a camada que conversa com o banco. Ao estender JpaRepository, você recebe operações comuns como save, findAll, findById e delete.

```
public interface GameRepository
        extends JpaRepository<Game, Long> {
}
```

### Service

O Service aplica as regras. Por exemplo, ao criar um jogo, ele deve verificar se o estúdio informado existe.

```
@Service
public class GameService {
    private final GameRepository gameRepository;
    private final StudioRepository studioRepository;
    public GameService(GameRepository gameRepository,
                       StudioRepository studioRepository) {
        this.gameRepository = gameRepository;
        this.studioRepository = studioRepository;
    }
    // Os métodos de cadastro, busca, atualização e exclusão
    // serão implementados nesta camada.}
```

A injeção por construtor deixa explícitas as dependências da classe e facilita testes. O Spring cria e fornece os objetos necessários.

### Controller

O Controller expõe os métodos do Service por endpoints. Exemplo de formato que será construído:

```
@RestController
@RequestMapping("/api/games")
public class GameController {
    private final GameService gameService;
    public GameController(GameService gameService) {        this.gameService = gameService;
    }
    // @PostMapping, @GetMapping, @PutMapping e @DeleteMapping
    // serão adicionados passo a passo.}
```

10. **DTOs e validação**

DTO significa Data Transfer Object. É um objeto usado para transportar dados entre o cliente e a API. Em vez de aceitar a entidade JPA diretamente no corpo da requisição, criaremos um DTO de entrada.

```
public record GameRequestDTO(    @NotBlank String title,
    @NotNull @Min(1970) Integer releaseYear,    @NotNull Long studioId
) {}
```

O exemplo usa record, recurso do Java para representar dados de forma concisa. @NotBlank exige texto não vazio; @NotNull exige valor; @Min define um limite mínimo. Para validar o corpo da requisição, o Controller usará @Valid.

Também criaremos um DTO de resposta, por exemplo GameResponseDTO, para devolver id, título, ano e nome do estúdio sem expor detalhes internos da entidade.

A regra de negócio de que o estúdio precisa existir deve ser verificada no Service. Anotações de validação verificam formato e presença dos campos; não substituem regras que dependem do banco.

11. **Tratamento de erros**

Uma API bem feita não deve responder com erro genérico para qualquer problema. Alguns exemplos:

- **200 OK:** consulta ou atualização concluída.
- **201 Created:** recurso criado.
- **204 No Content:** exclusão concluída sem corpo de resposta.
- **400 Bad Request:** dados enviados são inválidos.
- **404 Not Found:** jogo ou estúdio não encontrado.
- **409 Conflict:** conflito com uma regra ou dado já existente, quando aplicável.

Criaremos uma exceção própria, como ResourceNotFoundException, e um handler global com @RestControllerAdvice para converter exceções em respostas HTTP consistentes.

12. **Endpoints previstos**

| **Método** | **Endpoint** | **Objetivo** |
| --- | --- | --- |
| POST | /api/studios | Cadastrar estúdio |
| GET | /api/studios | Listar estúdios |
| GET | /api/studios/{id} | Buscar estúdio |
| PUT | /api/studios/{id} | Atualizar estúdio |
| DELETE | /api/studios/{id} | Excluir estúdio |
| POST | /api/games | Cadastrar jogo |
| GET | /api/games | Listar jogos |
| GET | /api/games/{id} | Buscar jogo |
| PUT | /api/games/{id} | Atualizar jogo |
| DELETE | /api/games/{id} | Excluir jogo |

Depois, podemos acrescentar filtros, paginação e endpoints para pesquisar jogos por título, estúdio ou gênero.

13. **Organização sugerida de pacotes**

```
com.gameshelf
  GameshelfApplication.java
  controller/
    GameController.java
    StudioController.java  service/
    GameService.java
    StudioService.java
  repository/
    GameRepository.java
    StudioRepository.java  entity/
    Game.java
    Studio.java
  dto/
    GameRequestDTO.java
    GameResponseDTO.java    StudioRequestDTO.java
    StudioResponseDTO.java  exception/
    ResourceNotFoundException.java
```

```
    GlobalExceptionHandler.java
```

Crie cada pacote pelo IntelliJ: clique com o botão direito no pacote principal → New → Package. Depois crie as classes com New → Java Class ou Java Record. Mantenha a classe principal no pacote raiz com.gameshelf para facilitar a descoberta dos componentes.

14. **Plano de desenvolvimento: uma etapa por vez**

**Etapa 1 — Projeto iniciado** Instalar JDK, gerar o projeto, abrir no IntelliJ e executar a classe principal.

**Etapa 2 — Primeiro endpoint** Criar HealthController, testar GET /api/health e entender Controller, anotação e rota.

**Etapa 3 — Banco conectado** Criar o banco gameshelf, configurar credenciais locais e confirmar que a aplicação conecta.

**Etapa 4 — Primeira entidade** Criar Studio, entender @Entity, @Id, colunas e repositório.

**Etapa 5 — Primeiro CRUD** Implementar cadastro, listagem, busca por ID, atualização e exclusão de estúdios.

**Etapa 6 — Jogos e relacionamento** Criar Game e associar cada jogo a um Studio existente.

**Etapa 7 — DTOs e validação** Separar entrada/saída e validar campos enviados pelo cliente.

**Etapa 8 — Erros consistentes** Criar exceções e handler global com respostas HTTP apropriadas.

**Etapa 9 — Testes** Testar regras do Service e endpoints importantes.

**Etapa 10 — Acabamento** Adicionar gêneros, paginação, documentação, README e exemplos de requisições.

15. **Como transformar o desenvolvimento em conteúdo** **para LinkedIn**

A ideia é publicar aprendizados reais enquanto o projeto evolui. Não anuncie uma funcionalidade como concluída antes de ela estar implementada e testada.

1. **Post 1 — Começando com Spring Boot:** explique o objetivo do GameShelf e mostre a estrutura inicial do projeto.
2. **Post 2 — Meu primeiro endpoint REST:** mostre HealthController e explique @RestController e @GetMapping.
3. **Post 3 — Separação de responsabilidades:** explique Controller, Service e Repository com um pequeno diagrama.
4. **Post 4 — Persistência com JPA:** apresente a entidade Studio e o repositório.
5. **Post 5 — CRUD:** mostre requisições reais no Postman e os códigos HTTP recebidos.
6. **Post 6 — Relacionamentos e validação:** explique como Game se associa a Studio e como os dados são validados.

<div></div>

7. **Post final — Projeto completo:** apresente o repositório, funcionalidades, tecnologias, instruções de execução e

<div></div>

1. que aprendeu.

### Modelo simples para cada publicação

```
O que estudei:
[conceito que você aprendeu]
O que implementei:
[funcionalidade que realmente está pronta]
Como funciona:
[explicação curta + pequeno trecho de código]
O que aprendi / próximo passo:
[reflexão honesta e próxima etapa]
#Java #SpringBoot #Backend #Programacao
```

Prefira publicar trechos pequenos, legíveis e acompanhados de contexto. Não publique senhas, tokens, dados pessoais ou arquivos de configuração com credenciais.

16. **Git e GitHub desde o começo**

Use Git desde o primeiro dia. Faça commits pequenos, cada um representando uma mudança compreensível. Exemplos:

```
chore: initialize Spring Boot projectfeat: add health check endpoint
feat: add studio entity and repositoryfeat: implement studio CRUD
test: add studio service tests
docs: write project setup instructions
```

Antes de publicar o repositório, confirme que application.properties não contém credenciais reais. Use variáveis de ambiente e mantenha arquivos locais sensíveis fora do Git.

17. **Checklist de qualidade para o portfólio**

- O projeto inicia seguindo instruções claras no README.
- O banco e as variáveis de ambiente estão documentados.
- Os endpoints principais funcionam e foram testados.
- Há validação dos dados e tratamento de erros.
- A lógica de negócio está fora dos Controllers.
- Existem testes automatizados para regras importantes.
- O README contém objetivo, tecnologias, configuração, endpoints e exemplos JSON.
- O histórico Git tem commits claros e progressivos.
- Não há senhas, tokens ou dados pessoais no repositório.

18. **Primeira tarefa — faça antes de continuar**

Não tente criar as entidades agora. Primeiro, conclua apenas a inicialização:

1. Instale ou confirme o JDK 25.
2. Gere o projeto no Spring Initializr com as dependências listadas.

<div></div>

3. Abra o projeto no IntelliJ e espere o Maven terminar a importação.
4. Execute GameshelfApplication.
5. Confirme no console que a aplicação iniciou sem erros.

Quando isso funcionar, crie o HealthController e teste /api/health. Se não funcionar, copie a mensagem de erro completa do console e analise-a antes de prosseguir.

**Como vamos estudar:** em cada etapa, você implementa uma parte pequena, testa e me mostra o código ou o resultado. Eu explico o que aconteceu, reviso possíveis problemas e só então passamos à próxima etapa.

### Links oficiais para consulta

- Spring Initializr: https://start.spring.io/
- Spring Boot — documentação: https://docs.spring.io/spring-boot/
- Spring — guia de REST: https://spring.io/guides/gs/rest-service/
- IntelliJ IDEA — documentação: https://www.jetbrains.com/help/idea/

Este guia é um roteiro didático. As versões e telas das ferramentas podem mudar; use a versão estável compatível oferecida pelo Spring Initializr e consulte a documentação oficial quando necessário.
