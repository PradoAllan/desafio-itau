# Meu objetivo com o Desafio

Quis revisar alguns conceitos dentro de Java/Spring Boot, e aprender coisas novas. Logo, como um bom Cadete da 42, fui procurar algum desafio para por a mão na massa e praticar.
Dito isso, meu principal objetivo com este projeto é APRENDER!

---

# Transação API

API REST para receber transações e retornar estatísticas dos últimos 60 segundos, implementada como solução do [desafio técnico Itaú — vaga 99 (júnior)](https://github.com/rafaellins-itau/desafio-itau-vaga-99-junior).

Todas as transações são mantidas **em memória**, sem banco de dados e sem cache, conforme a restrição do desafio.

---

## Stack

| Item | Versão |
| --- | --- |
| Java | 25 |
| Spring Boot | 4.1.1 |
| springdoc-openapi | 3.2.1 |
| Gradle | wrapper incluso no projeto |
| Imagem Docker | `eclipse-temurin` 25 (JDK no build, JRE na execução) |

## Pré-requisitos

- Para rodar com Gradle: JDK 25 instalado e no `PATH`
- Para rodar com Docker: Docker com o Compose; não é preciso ter JDK instalado
- Nenhum serviço externo: a aplicação não depende de banco, cache ou fila

## Como executar

```bash
./gradlew bootRun
```

A aplicação sobe em `http://localhost:8080`.

No Windows, use `gradlew.bat bootRun`.

## Como buildar

```bash
./gradlew build
java -jar build/libs/transacaoApi-0.0.1-SNAPSHOT.jar
```

> Confira o nome exato do `.jar` gerado em `build/libs/`.

## Como rodar os testes

```bash
./gradlew test
```

## Como executar com Docker

Os comandos abaixo rodam a partir da pasta `transacaoApi/`, onde estão o `Dockerfile` e o `docker-compose.yaml`.

```bash
docker compose up --build
```

A aplicação sobe em `http://localhost:8080`, no profile `prod`, com a documentação da API desligada. O build da imagem roda a suíte de testes: se algum teste falhar, a imagem não é gerada.

A configuração chega ao container por variáveis de ambiente. O Compose lê os valores de um arquivo `.env` opcional, na mesma pasta:

| Variável | Padrão no Compose | O que faz |
| --- | --- | --- |
| `STATISTICS_TIME` | `60` | Tamanho da janela de estatísticas, em segundos |
| `SPRING_PROFILES_ACTIVE` | `prod` | Profile ativo. Use `default` para ligar a documentação da API |

```bash
# .env
STATISTICS_TIME=120
SPRING_PROFILES_ACTIVE=default
```

Mudar o `.env` não exige rebuild: `docker compose up` sobe a mesma imagem com a nova configuração.

Sem o Compose:

```bash
docker build -t transacao-api .
docker run --rm -p 8080:8080 -e STATISTICS_TIME=120 -e SPRING_PROFILES_ACTIVE=prod transacao-api
```

> Com `docker run`, nada define o profile por padrão: sem `-e SPRING_PROFILES_ACTIVE=prod`, a aplicação sobe no profile padrão, com a documentação ligada.

---

## Documentação da API

Com a aplicação rodando no profile padrão:

| URL | O que é |
| --- | --- |
| `http://localhost:8080/swagger-ui.html` | Swagger UI: página interativa para ler e testar os endpoints |
| `http://localhost:8080/v3/api-docs` | Documento OpenAPI em JSON |
| `http://localhost:8080/v3/api-docs.yaml` | O mesmo documento em YAML |

O documento é **gerado a partir do código** pelo springdoc, a cada inicialização. Não existe um arquivo OpenAPI versionado no repositório.

No profile `prod`, essas três URLs ficam desligadas (ver [Configuração](#configuração)).

---

## Endpoints

### `POST /transacao`

Recebe uma transação.

**Corpo:**

```json
{
  "valor": 123.45,
  "dataHora": "2026-10-28T09:12:33.001-03:00"
}
```

**Respostas:**

| Status | Quando |
| --- | --- |
| `201 Created` | transação aceita (sem corpo) |
| `422 Unprocessable Content` | JSON válido, mas recusado pelas regras de negócio |
| `400 Bad Request` | JSON malformado ou com tipos inválidos |

**Regras de aceite:**

- `valor` e `dataHora` são obrigatórios
- `valor` deve ser maior ou igual a zero
- `dataHora` não pode estar no futuro

**Exemplo:**

```bash
curl -i -X POST http://localhost:8080/transacao \
  -H "Content-Type: application/json" \
  -d '{"valor": 123.45, "dataHora": "2026-10-28T09:12:33.001-03:00"}'
```

### `DELETE /transacao`

Apaga todas as transações registradas.

| Status | Quando |
| --- | --- |
| `200 OK` | sempre (sem corpo) |

```bash
curl -i -X DELETE http://localhost:8080/transacao
```

### `GET /estatistica`

Retorna as estatísticas das transações dentro da janela configurada.

**Resposta (`200 OK`):**

```json
{
  "count": 3,
  "sum": 30.0,
  "avg": 10.0,
  "min": 5.0,
  "max": 15.0
}
```

Quando não há transações na janela, todos os campos retornam zero.

```bash
curl -i http://localhost:8080/estatistica
```

---

## Configuração

| Propriedade | Variável de ambiente | Padrão | O que faz |
| --- | --- | --- | --- |
| `statistics.time` | `STATISTICS_TIME` | `60` | Tamanho da janela de estatísticas, em segundos |

A aplicação também importa um arquivo `.env` opcional na raiz do projeto.

```bash
STATISTICS_TIME=120 ./gradlew bootRun
```

### Profiles

| Profile | Arquivo | Documentação da API | Rotas do Actuator no Swagger UI |
| --- | --- | --- | --- |
| padrão | `application.properties` | ligada | sim |
| `prod` | `application-prod.properties` | desligada | — |

O arquivo de cada profile contém apenas o que muda em relação ao `application.properties`, que é sempre carregado.

Para ativar o profile `prod`:

```bash
SPRING_PROFILES_ACTIVE=prod ./gradlew bootRun
```

No PowerShell:

```powershell
$env:SPRING_PROFILES_ACTIVE = "prod"; .\gradlew.bat bootRun
```

> Ao rodar com Gradle, `SPRING_PROFILES_ACTIVE` não pode ser definido no `.env`: o arquivo é carregado via `spring.config.import`, e o Spring Boot não permite ativar profiles a partir de um arquivo importado.
>
> Com o Docker Compose, pode. Quem lê o `.env` é o Compose, que entrega o valor ao container como variável de ambiente; o Spring nem chega a ver o arquivo (ver [Como executar com Docker](#como-executar-com-docker)).

---

## Arquitetura

```
Controller  →  Service  →  Repository
    ↑                           ↓
   DTO                  TransacaoModel
```

| Camada | Responsabilidade |
| --- | --- |
| `controller` | Recebe HTTP, dispara a validação do DTO, devolve o status |
| `service` | Regras de negócio: converte DTO em domínio, calcula a janela e as estatísticas |
| `repository` | Armazenamento em memória e consultas por critério |
| `dto` | Contrato com o cliente, na entrada e na saída |
| `model` | Conceito de domínio, independente de HTTP |
| `handler` | Tratamento centralizado de exceções |
| `config` | Beans de infraestrutura e as informações gerais da documentação OpenAPI |

A separação entre DTO e model existe para desacoplar o contrato público do domínio: o formato da API pode mudar sem afetar as regras, e campos internos nunca são expostos nem aceitos acidentalmente do cliente.

---

## Decisões de arquitetura

### `double` em vez de `BigDecimal`

Valores monetários normalmente pedem `BigDecimal`, pela precisão exata em base decimal. Aqui foi usado ponto flutuante porque o enunciado especifica esse tipo para os campos de estatística e porque `DoubleSummaryStatistics` é a ferramenta natural para a agregação. Em um sistema financeiro real, a escolha seria `BigDecimal`.

### `Double` (wrapper) no DTO, não `double`

Com o primitivo, um JSON sem o campo `valor` seria desserializado como `0.0` e passaria pela validação como se fosse uma transação legítima de valor zero. O wrapper permite distinguir "campo ausente" de "valor zero", e é o que faz o `@NotNull` funcionar.

### Validação concentrada no DTO

Todas as regras de aceite cabem em anotações do Bean Validation. Como consequência, nenhuma exceção customizada foi necessária: as condições de erro são detectadas pelo framework antes do controller executar, e o `@RestControllerAdvice` apenas remapeia o status.

Se alguma regra fosse movida para o service, seria preciso criar uma exceção própria para comunicá-la à camada web.

### `422` para regra de negócio, `400` para JSON ilegível

O Spring responde `400` por padrão quando o Bean Validation falha. O handler global remapeia `MethodArgumentNotValidException` para `422`, reservando o `400` para `HttpMessageNotReadableException`, que é quando a requisição sequer pôde ser interpretada.

### `Clock` injetado, com `Clock.systemUTC()`

O relógio é um bean, e não uma chamada estática a `OffsetDateTime.now()`. Isso torna o cálculo da janela determinístico em testes, que podem congelar o tempo com `Clock.fixed`.

A escolha por `systemUTC()` em vez de `systemDefaultZone()` não altera o resultado das comparações — `OffsetDateTime.isAfter` compara instantes absolutos, então uma transação com offset `-03:00` é avaliada corretamente contra um limite em UTC. O ganho é de previsibilidade: o comportamento e os logs não mudam conforme o fuso da máquina ou do container.

### Janela aberta na borda

O filtro usa `isAfter`, que é estritamente maior. Uma transação com exatamente 60 segundos de idade **não** entra no cálculo: o intervalo é aberto nessa ponta.

### `Collections.synchronizedList` com sincronização explícita na iteração

O repositório é um bean singleton acessado em paralelo pelas threads do servidor, então a estrutura precisa ser thread-safe. `synchronizedList` protege cada operação individual, mas **não** a iteração: por isso o filtro por data roda dentro de um bloco `synchronized` sobre a própria lista, como a documentação do Java exige.

A consulta devolve uma lista nova e imutável, então a coleção interna nunca escapa do repositório.

Trade-off aceito: essa abordagem serializa também as leituras, isto é, duas consultas de estatística não rodam em paralelo. Para o volume deste desafio o impacto é irrelevante. Com um perfil de leitura muito mais intenso que o de escrita, um `ReadWriteLock` permitiria leituras concorrentes; com escrita dominante e sem necessidade de `clear()` atômico, `ConcurrentLinkedQueue` teria melhor throughput.

### Model imutável

`TransacaoModel` não tem setters nem construtor vazio, e seus campos são `final`. Uma transação é um fato histórico: não faz sentido alterá-la depois de registrada. Como efeito colateral, objetos imutáveis são seguros para compartilhamento entre threads por construção.

### Injeção por construtor

Todas as dependências chegam por construtor, com campos `final`. Isso torna as classes instanciáveis em testes unitários sem subir o contexto do Spring, garante que o objeto nunca exista em estado incompleto e expõe as dependências na assinatura em vez de escondê-las no corpo da classe.

### Logs sem dados de transação

O caminho de escrita (`POST /transacao`) registra apenas `DEBUG`, sem o valor da transação. Em contexto financeiro, valores em log são dado sensível, sujeito a política de retenção e acesso. Operações destrutivas e raras, como o `DELETE`, são registradas em `INFO` com a contagem de registros afetados, porque são eventos que precisam ser reconstituíveis depois.

### Documentação gerada pelo código, e não escrita à mão

A API já existia e não há outro time esperando o contrato para começar a trabalhar, então não havia motivo para escrever o YAML antes do código. Gerar o documento a partir do código tem uma vantagem direta: ele não fica desatualizado, porque rotas, tipos e parte das regras saem do próprio código.

O springdoc só enxerga assinaturas e annotations, nunca o corpo dos métodos. Por isso, o que é decidido em tempo de execução, como o `201` do `POST` (definido via `ResponseEntity`) e o `400`/`422` do handler global, precisa ser declarado com `@ApiResponse`. Sem essa declaração, o documento mostrava `200` e não citava os erros.

O custo é o volume de annotations nos controllers. A separação delas em interfaces está no roadmap.

### Regras do DTO: deduzidas quando possível, descritas quando não

As annotations do Bean Validation viram restrições no schema automaticamente: `@NotNull` vira `required`, e `@PositiveOrZero` vira `minimum: 0`. A regra e a documentação vêm da mesma annotation, então não têm como divergir.

O `@PastOrPresent` do `dataHora` não tem equivalente: o limite seria "agora", e o documento é estático, gerado uma única vez na inicialização. Essa regra está escrita na `description` do campo, via `@Schema`, junto com o formato esperado. O `example` do campo usa offset `-03:00` para deixar claro que o fuso faz parte do valor.

### A documentação é para quem consome a API

O documento OpenAPI descreve o contrato HTTP, para quem faz requisições. Detalhes de operação ficam fora dele:

- o nome da variável `STATISTICS_TIME` não aparece; o documento só informa que a janela é de 60 segundos por padrão e pode variar conforme o ambiente;
- as rotas do Actuator, usadas por balanceadores, orquestradores e monitoramento, e não pelos clientes da API, aparecem no Swagger UI apenas no profile padrão, que é usado pelo próprio time.

### Documentação desligada em produção

O Swagger UI e o `/v3/api-docs` são endpoints da aplicação: em produção, eles entregariam um mapa completo da API, com uma tela pronta para disparar requisições. Como esta API não tem consumidores externos que dependam disso, o profile `prod` desliga os dois.

### Versão da API vinda do build

A `version` do documento vem do `build.gradle`. O `springBoot { buildInfo() }` grava `META-INF/build-info.properties` no jar durante o build, o Spring Boot expõe esse arquivo como o bean `BuildProperties`, e o `DocsConfig` usa esse bean. A versão é declarada em um único lugar e também é registrada em `INFO` no startup.

A alternativa, `processResources` com `expand` no `application.properties`, foi descartada porque o motor de templates do Groovy também tentaria resolver o placeholder `${STATISTICS_TIME:60}`, que deve ser resolvido pelo Spring, e não no build.

Consequência aceita: a versão do documento é a do build (`0.0.1-SNAPSHOT`) e muda a cada release, mesmo que o contrato não mude.

### Imagem em dois estágios

O primeiro estágio, sobre `eclipse-temurin:25-jdk`, compila o projeto com o Gradle wrapper. O segundo, sobre `eclipse-temurin:25-jre`, recebe apenas o jar executável. Compilador, Gradle, código-fonte e cache de dependências ficam fora da imagem final: ela é menor, tem menos superfície de ataque, e o resultado não depende do JDK instalado na máquina de quem builda.

O JDK do estágio de build precisa ser o 25: o `toolchain` do `build.gradle` exige essa versão, e o projeto não tem um resolvedor de toolchains configurado para baixar outra.

### Camadas ordenadas para o cache

Os arquivos que definem as dependências (`gradlew`, `gradle/`, `settings.gradle` e `build.gradle`) são copiados antes do código-fonte, e um `./gradlew dependencies` baixa o Gradle e as dependências numa camada própria. Uma mudança no código invalida apenas as camadas a partir do `COPY src`; o download só se repete quando a configuração do build muda.

### `.dockerignore` em lista branca

O Docker não lê o `.gitignore`. O `.dockerignore` ignora tudo e libera apenas os cinco itens que o build usa. Um arquivo novo na pasta, como um `.env` ou uma credencial, fica fora do contexto de build por padrão, mesmo que um `COPY` mais amplo seja escrito no futuro.

### Testes rodando no build da imagem

O estágio de build usa `./gradlew build`, e não `bootJar`, então a imagem só é gerada se a suíte passar. Custo aceito: o build fica mais lento. Num pipeline de CI que já rode os testes antes, `bootJar` evitaria executá-los duas vezes.

### Processo sem root

A imagem cria um usuário e um grupo próprios e roda a aplicação com eles. A API não precisa de privilégio algum: lê o jar, escuta numa porta acima de 1024 e escreve apenas em `/tmp`. O jar continua pertencendo ao `root`, então a aplicação consegue lê-lo, mas não alterá-lo. Se a aplicação for comprometida, o invasor herda um usuário que não instala pacotes nem modifica a aplicação.

### Configuração fora da imagem

O `Dockerfile` não define nenhuma variável de configuração: a mesma imagem serve a qualquer ambiente, e os valores entram na execução. A porta continua declarada com `EXPOSE`, porque ela é um fato da aplicação, e não do ambiente.

O Compose declara cada variável com valor padrão, como `${STATISTICS_TIME:-60}`. Sem o padrão, uma variável ausente chegaria ao container como string vazia; o Spring trata vazio como valor definido, ignora o `60` do `application.properties` e falha ao converter `""` para `long`. Custo aceito: o padrão de 60 segundos está escrito em dois lugares.

### `prod` como profile padrão no Compose

Quem sobe pelo Compose sem configurar nada recebe o profile `prod`, com a documentação desligada; ligá-la exige um pedido explícito. Ressalva: o Spring não valida o nome do profile. Um valor com erro de digitação sobe sem o `prod` e, portanto, com a documentação ligada, sem aviso.

### Sem `HEALTHCHECK`

O comando de um `HEALTHCHECK` roda dentro do container, e a imagem `eclipse-temurin:25-jre` não tem `curl` nem `wget`. Instalar um deles aumentaria a imagem e deixaria uma ferramenta de rede à disposição de um invasor. Além disso, o Docker sozinho não reinicia um container marcado como `unhealthy`, e o Kubernetes ignora o `HEALTHCHECK` da imagem em favor das próprias probes. A verificação ficou de fora; o endpoint para ela já existe em `/actuator/health`.

---

## Requisitos obrigatórios

| Requisito | Status |
| --- | --- |
| `POST /transacao` com `201`, `400` e `422` | ✅ |
| `DELETE /transacao` com `200` | ✅ |
| `GET /estatistica` com os cinco campos | ✅ |
| Armazenamento em memória, sem banco nem cache | ✅ |
| Apenas JSON na entrada e na saída | ✅ |
| Java + Spring Boot | ✅ |

## Requisitos extras

| # | Extra | Status |
| --- | --- | --- |
| 1 | Testes automatizados | 🚧 parcial |
| 2 | Containerização | ✅ |
| 3 | Logs | ✅ |
| 4 | Observabilidade | 🚧 parcial |
| 5 | Performance | ❌ |
| 6 | Tratamento de erros | ✅ |
| 7 | Documentação da API | ✅ |
| 8 | Documentação do sistema | ✅ este arquivo |
| 9 | Configurações | ✅ |

### 1. Testes automatizados (parcial)

Cobertura atual:

- **Unitários** dos services e do repository, com JUnit 5, Mockito e AssertJ
- **`@WebMvcTest`** dos dois controllers, verificando status codes e corpo JSON com `MockMvc`
- **`@SpringBootTest`** de integração, exercitando o fluxo completo de ponta a ponta

Pendente: congelar o relógio com `Clock.fixed` para verificar o limite calculado, fixar a semântica da borda da janela e cobrir erros de protocolo (corpo ausente, `Content-Type` inválido, campo desconhecido).

### 2. Containerização

Ver [Como executar com Docker](#como-executar-com-docker) e as decisões a partir de [Imagem em dois estágios](#imagem-em-dois-estágios):

- `Dockerfile` multi-stage: JDK 25 para compilar, JRE 25 para rodar;
- camadas ordenadas para reaproveitar o cache de dependências;
- `.dockerignore` em lista branca;
- aplicação rodando com um usuário sem privilégios;
- `docker-compose.yaml` com a configuração vinda de variáveis de ambiente e `prod` como profile padrão.

### 3. Logs

SLF4J com Logback, com padrão de console customizado. Os níveis seguem um critério explícito:

| Nível | Uso |
| --- | --- |
| `ERROR` | Falhas inesperadas, com stack trace completa |
| `WARN` | Requisições recusadas |
| `INFO` | Eventos raros ou destrutivos, e a configuração lida no startup |
| `DEBUG` | Passos internos e operações de alto volume |

### 4. Observabilidade (parcial)

Spring Boot Actuator habilitado. Pendente: definir explicitamente quais endpoints são expostos.

### 6. Tratamento de erros

`@RestControllerAdvice` global com três handlers: falha de validação (`422`), corpo ilegível (`400`) e erro inesperado (`500`, com stack trace no log).

O corpo das respostas de erro é vazio, para respeitar o contrato dos endpoints obrigatórios; o detalhe de quais campos falharam vai para o log, não para o cliente.

### 7. Documentação da API

OpenAPI 3.1 gerado pelo springdoc e exibido no Swagger UI (ver [Documentação da API](#documentação-da-api)):

- endpoints agrupados por `@Tag`, com `summary`, `description` e todos os status possíveis declarados via `@ApiResponse`;
- `GET /estatistica` com dois exemplos de resposta inteira: com transações e sem transações na janela;
- DTOs com `@Schema`: descrição e exemplo em cada campo, e as regras que o schema não consegue expressar descritas em texto;
- título, descrição e versão da API definidos no `DocsConfig`, com a versão vinda do build;
- desligada no profile `prod`.

### 9. Configurações

Janela de estatísticas externalizada, com precedência de variável de ambiente sobre o arquivo de propriedades, e log do valor efetivo no startup.

Profile `prod` para as configurações de produção, hoje restrito a desligar a documentação da API.

---

## Roadmap

- [ ] Completar a suíte de testes (ver seção acima)
- [ ] Corrigir o handler genérico, que hoje converte `415` e `406` em `500`
- [x] `Dockerfile` com multi-stage build
- [ ] Tirar a versão do nome do jar no `Dockerfile` (hoje, mudar a `version` do `build.gradle` quebra o `COPY`)
- [ ] `HEALTHCHECK` sem instalar ferramentas de rede na imagem
- [ ] UID numérico no `USER`, para orquestradores que exigem `runAsNonRoot`
- [ ] Layered jar do Spring Boot, para que um rebuild troque só a camada do código
- [ ] Expor endpoints do Actuator de forma explícita
- [x] OpenAPI / Swagger UI
- [ ] Separar as annotations de documentação dos controllers em interfaces
- [ ] Teste que falha quando o contrato OpenAPI muda sem intenção
- [ ] Alinhar a versão do springdoc ao Spring Boot 4.1 (a 3.2.1 declara Spring Boot 4.2)
- [ ] Medição de performance
- [ ] Correlation ID via MDC
