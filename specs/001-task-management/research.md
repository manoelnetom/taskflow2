# Research: TaskFlow — Decisões Técnicas

**Feature**: 001-task-management | **Date**: 2026-12-15

Todas as tecnologias foram definidas pelo usuário; não restam itens "NEEDS CLARIFICATION".
Este documento registra as decisões de uso dessas tecnologias.

## 1. Spring Boot 4 — dependências modulares

- **Decision**: usar os starters `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`,
  `spring-boot-starter-validation`, o runtime `com.h2database:h2` e o módulo
  `spring-boot-h2console`. Para testes, os starters de teste correspondentes
  (`spring-boot-starter-webmvc-test`, `spring-boot-starter-data-jpa-test`,
  ou `spring-boot-starter-test` caso abranja o necessário).
- **Rationale**: no Spring Boot 4 a autoconfiguração foi dividida em módulos; o console H2 e o
  suporte a MockMvc ficaram em módulos próprios. Os nomes exatos dos artefatos e pacotes
  (ex.: `@AutoConfigureMockMvc`) MUST ser confirmados contra a versão 4.x adotada no momento da
  implementação.
- **Alternatives considered**: Spring Boot 3.x (rejeitado: requisito explícito do Boot 4);
  `spring-boot-starter-web` legado (rejeitado: o starter Web MVC é o nome atual).

## 2. Java 21 e build

- **Decision**: `<java.version>21</java.version>` no `pom.xml` e Maven Wrapper (`mvnw`).
- **Rationale**: o wrapper fixa a versão do Maven e reduz a configuração necessária para rodar
  (Restrições do Projeto). JDKs mais novos compilam com `--release 21`.
- **Alternatives considered**: exigir Maven instalado (rejeitado: mais um pré-requisito).

## 3. Estrutura de pacotes do backend

- **Decision**: pacotes por camada — `controller`, `service`, `repository`, `entity`, `dto`,
  `exception`, `config`.
- **Rationale**: atende o Princípio III de forma explícita e é fácil de ler com uma entidade.
- **Alternatives considered**: pacote por funcionalidade (rejeitado: sem ganho com uma entidade);
  interface + implementação para o Service (rejeitado: abstração desnecessária, Princípio I).

## 4. DTOs e validação

- **Decision**: `TarefaRequest` e `TarefaResponse` como `record`. O construtor compacto do
  `TarefaRequest` aplica `trim()` ao título e à descrição e converte descrição em branco para
  `null`. Validações: `titulo` com `@NotBlank` e `@Size(max = 100)`; `descricao` com
  `@Size(max = 500)`. O Controller usa `@Valid @RequestBody`.
- **Rationale**: a spec exige limites contados após remover espaços nas extremidades e rejeitar
  título só com espaços; normalizar antes da validação deixa a regra declarativa e em um só
  lugar. Campos desconhecidos (ex.: `status`) são ignorados, então o cliente não define status.
- **Alternatives considered**: normalizar no Service (rejeitado: `@Size` validaria o valor sem
  trim); MapStruct (rejeitado: dependência desnecessária — conversão manual com métodos
  estáticos `TarefaResponse.de(Tarefa)`).

## 5. Regras de negócio no Service

- **Decision**: `TarefaService` com `criar`, `listar`, `concluir`, `excluir`.
  - `criar`: monta `Tarefa` com status `PENDENTE` e `dataCriacao = LocalDateTime.now()`.
  - `concluir`: busca por id (404 se não existe); se já `CONCLUIDA` → `TarefaJaConcluidaException`;
    senão altera para `CONCLUIDA` e salva.
  - `excluir`: verifica existência (404) e remove definitivamente.
  - `listar`: `findAllByOrderByDataCriacaoDescIdDesc()`.
- **Rationale**: regras de estado concentradas no Service (Princípio III/V), testáveis com
  Mockito sem subir o contexto Spring.
- **Alternatives considered**: lógica de transição no Controller (rejeitado: viola camadas);
  `@PrePersist` para data (aceitável, mas definir no Service/construtor deixa a regra explícita
  e testável).

## 6. Códigos HTTP e tratamento de erros

- **Decision**:

  | Operação | Sucesso | Erros |
  |---|---|---|
  | POST /api/tarefas | 201 + corpo + header `Location` | 400 validação / JSON inválido |
  | GET /api/tarefas | 200 + lista (possivelmente vazia) | — |
  | PATCH /api/tarefas/{id}/concluir | 200 + tarefa atualizada | 400 id inválido, 404, 409 já concluída |
  | DELETE /api/tarefas/{id} | 204 sem corpo | 400 id inválido, 404 |

  `GlobalExceptionHandler` (`@RestControllerAdvice`) trata `MethodArgumentNotValidException`,
  `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException` (400),
  `TarefaNaoEncontradaException` (404), `TarefaJaConcluidaException` (409) e `Exception`
  genérica (500), sempre com `ErroResponse`.
- **Rationale**: Princípio VI e FR-019/FR-021; 409 expressa conflito de estado, permitido pela
  Constituição.
- **Alternatives considered**: `ProblemDetail` (RFC 9457) — válido, mas um record próprio com
  lista de erros por campo é mais simples de consumir no frontend; 400 para "já concluída"
  (rejeitado: não é erro de formato dos dados).

## 7. Banco H2 e console

- **Decision**: `spring.datasource.url=jdbc:h2:mem:taskflow`, `spring.jpa.hibernate.ddl-auto=create-drop`,
  `spring.h2.console.enabled=true`, `spring.h2.console.path=/h2-console`, `server.port=8080`.
- **Rationale**: requisito explícito; sem instalação de banco. Dados são perdidos ao reiniciar
  o backend — aceitável para demonstração local (FR-024 vale durante a execução).
- **Alternatives considered**: H2 em arquivo (rejeitado: o usuário pediu em memória); Flyway
  (rejeitado: complexidade desnecessária para uma tabela).

## 8. CORS

- **Decision**: classe `CorsConfig` implementando `WebMvcConfigurer`, mapeando `/api/**` para a
  origem `http://localhost:5173` e métodos `GET, POST, PATCH, DELETE, OPTIONS`.
- **Rationale**: configuração global em um só lugar; PATCH/DELETE exigem preflight.
- **Alternatives considered**: `@CrossOrigin` no Controller (aceitável, mas espalha configuração);
  proxy do Vite (rejeitado: o usuário pediu CORS explicitamente).

## 9. Frontend — estado e comunicação

- **Decision**: React com componentes funcionais e hooks (`useState`, `useEffect`). Estado
  (lista, mensagem, carregando) em `PaginaPrincipal`, repassado por props. `services/tarefaService.js`
  cria uma instância Axios com `baseURL` centralizada (`http://localhost:8080/api`, sobrescrevível
  por `VITE_API_URL`) e expõe `listar`, `criar`, `concluir`, `excluir`.
- **Rationale**: atende a proibição de Redux/Context API e mantém a URL em um único lugar.
- **Alternatives considered**: `fetch` nativo (rejeitado: Axios é requisito); custom hook
  `useTarefas` (possível refinamento, mas não necessário).

## 10. Frontend — indicadores, mensagens e UX

- **Decision**:
  - Indicadores derivados da lista no render (`length`, `filter(status === 'PENDENTE')`, etc.).
  - Após criar/concluir/excluir com sucesso, recarregar a lista via GET.
  - Mensagens: componente `Mensagem` exibe sucesso/erro; erros do backend usam
    `ErroResponse.mensagem` e os erros por campo; falha de rede gera mensagem genérica.
  - Validação no formulário (`required`, `maxLength`) apenas para UX; a regra vale no backend.
  - Exclusão com `window.confirm("Deseja excluir esta tarefa?")`.
  - Tarefas concluídas com estilo distinto (ex.: selo de status colorido e título riscado);
    botão "Concluir" somente em pendentes.
  - Data formatada manualmente como `dd/mm/aaaa hh:mm` (`padStart`), pois
    `toLocaleString('pt-BR')` insere vírgula e varia entre navegadores.
  - CSS simples com layout flexível e media query para telas estreitas.
- **Rationale**: Princípios I e IX; SC-004 e SC-005.
- **Alternatives considered**: endpoint `/api/tarefas/indicadores` (rejeitado: não previsto);
  atualização otimista da lista (rejeitado: mais complexa e sujeita a divergência).

## 11. Testes

- **Decision**:
  - `TarefaServiceTest` (JUnit 5 + Mockito): criação com status PENDENTE e data; concluir
    pendente; concluir já concluída (exceção); concluir/excluir inexistente (exceção); excluir
    existente; listagem ordenada delega ao repositório.
  - `TarefaControllerIntegrationTest` (`@SpringBootTest` + MockMvc + H2): POST válido 201;
    POST com título vazio, só espaços, >100, descrição >500 → 400; GET 200; PATCH 200/404/409;
    DELETE 204/404.
  - Execução: `./mvnw test`.
- **Rationale**: atende o Princípio VIII e o pedido do usuário.
- **Alternatives considered**: Testcontainers (rejeitado: Docker proibido); testes de
  frontend (ver Complexity Tracking no plano).
