---

description: "Task list for TaskFlow — Gerenciamento Pessoal de Tarefas"
---

# Tasks: TaskFlow — Gerenciamento Pessoal de Tarefas

**Input**: Design documents from `specs/001-task-management/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/api-tarefas.md, quickstart.md

**Tests**: Solicitados no plano — testes unitários do `TarefaService` (JUnit 5 + Mockito) e testes
de integração dos endpoints (MockMvc + H2). Frontend sem testes automatizados (ver Complexity
Tracking em plan.md); validação da UI via quickstart.md.

**Organization**: Tarefas agrupadas por user story. Dentro de cada story, backend primeiro e
depois frontend. Para seguir a ordem "backend funcional primeiro", use a sequência descrita em
*Implementation Strategy → Ordem backend-first*.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode rodar em paralelo (arquivos diferentes, sem dependência pendente)
- **[Story]**: user story da spec (US1 cadastrar/listar, US2 concluir, US3 excluir, US4 indicadores)
- Pacote Java base: `backend/src/main/java/com/taskflow/` (abreviado como `…/taskflow/` abaixo
  apenas na leitura; as tarefas usam o caminho completo)

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Criar os dois projetos independentes (Princípio II) executáveis localmente.

- [X] T001 Criar `backend/pom.xml`: parent `org.springframework.boot:spring-boot-starter-parent` na versão 4.x estável mais recente, `groupId` `com.taskflow`, `artifactId` `taskflow-backend`, `<java.version>21</java.version>`; dependências `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `com.h2database:h2` (scope runtime), `spring-boot-h2console`; teste: `spring-boot-starter-test` e `spring-boot-starter-webmvc-test` (scope test); plugin `spring-boot-maven-plugin`. Confirmar no Maven Central os nomes exatos dos artefatos do Boot 4 antes de fixar (research.md §1)
- [X] T002 Gerar o Maven Wrapper em `backend/` (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`) executando `mvn -N wrapper:wrapper` dentro de `backend/`
- [X] T003 Criar a classe principal `backend/src/main/java/com/taskflow/TaskflowApplication.java` com `@SpringBootApplication` e `main`
- [X] T004 Criar `backend/src/main/resources/application.properties` com: `server.port=8080`, `spring.datasource.url=jdbc:h2:mem:taskflow`, `spring.datasource.username=sa`, `spring.datasource.password=` (vazio), `spring.jpa.hibernate.ddl-auto=create-drop`, `spring.jpa.open-in-view=false`, `spring.h2.console.enabled=true`, `spring.h2.console.path=/h2-console`
- [X] T005 [P] Criar o projeto frontend: `frontend/package.json` (scripts `dev`, `build`, `preview`; dependências `react`, `react-dom`, `axios`; devDependencies `vite`, `@vitejs/plugin-react`), `frontend/index.html` (com `<div id="root">`, `lang="pt-BR"`, meta viewport, título "TaskFlow") e `frontend/src/main.jsx` (monta `<App />` em `StrictMode` e importa `./index.css`)
- [X] T006 [P] Criar `frontend/vite.config.js` com plugin React e `server: { port: 5173, strictPort: true }`
- [X] T007 [P] Criar `.gitignore` na raiz ignorando `backend/target/`, `frontend/node_modules/`, `frontend/dist/`, `.idea/`, `.vscode/`, `*.iml`

**Checkpoint**: `cd backend && ./mvnw spring-boot:run` sobe na porta 8080 e o console H2 abre em `http://localhost:8080/h2-console`.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Entidade, repositório, DTO de saída, tratamento de erros, CORS e esqueletos de
Service/Controller e da página — base de todas as stories.

**⚠️ CRITICAL**: Nenhuma user story começa antes desta fase.

### Backend

- [X] T008 [P] Criar enum `backend/src/main/java/com/taskflow/entity/StatusTarefa.java` com os valores `PENDENTE` e `CONCLUIDA`
- [X] T009 Criar entidade `backend/src/main/java/com/taskflow/entity/Tarefa.java` (`@Entity`, tabela `tarefa`): `id` `Long` `@Id @GeneratedValue(strategy = IDENTITY)`; `titulo` `String` `@Column(nullable = false, length = 100)`; `descricao` `String` `@Column(length = 500)` (opcional, NULL); `status` `StatusTarefa` `@Enumerated(EnumType.STRING) @Column(nullable = false)`; `dataCriacao` `LocalDateTime` `@Column(name = "data_criacao", nullable = false, updatable = false)`. Construtor protegido sem argumentos (JPA) e construtor `Tarefa(String titulo, String descricao)` que define `status = PENDENTE` e `dataCriacao = LocalDateTime.now()`; métodos `concluir()` (define `CONCLUIDA`) e `isConcluida()`; apenas getters (sem setters)
- [X] T010 Criar `backend/src/main/java/com/taskflow/repository/TarefaRepository.java` estendendo `JpaRepository<Tarefa, Long>` com `List<Tarefa> findAllByOrderByDataCriacaoDescIdDesc()`
- [X] T011 [P] Criar record `backend/src/main/java/com/taskflow/dto/TarefaResponse.java` (`Long id, String titulo, String descricao, StatusTarefa status, LocalDateTime dataCriacao`) com método estático `de(Tarefa tarefa)`
- [X] T012 [P] Criar record `backend/src/main/java/com/taskflow/dto/ErroResponse.java` (`int status, String mensagem, List<ErroCampo> erros, LocalDateTime timestamp`) com record aninhado `ErroCampo(String campo, String mensagem)` e fábricas estáticas `de(HttpStatus status, String mensagem)` (erros vazios) e `de(HttpStatus status, String mensagem, List<ErroCampo> erros)`
- [X] T013 [P] Criar `backend/src/main/java/com/taskflow/exception/TarefaNaoEncontradaException.java` (`RuntimeException`, construtor sem argumentos, mensagem `"Tarefa não encontrada"`)
- [X] T014 [P] Criar `backend/src/main/java/com/taskflow/exception/TarefaJaConcluidaException.java` (`RuntimeException`, mensagem `"Tarefa já está concluída"`)
- [X] T015 Criar `backend/src/main/java/com/taskflow/exception/GlobalExceptionHandler.java` (`@RestControllerAdvice`) retornando `ResponseEntity<ErroResponse>`: `MethodArgumentNotValidException` → 400, mensagem `"Dados inválidos"` e um `ErroCampo` por `FieldError`; `HttpMessageNotReadableException` → 400 `"Corpo da requisição inválido"`; `MethodArgumentTypeMismatchException` → 400 `"Parâmetro inválido: <nome>"`; `TarefaNaoEncontradaException` → 404; `TarefaJaConcluidaException` → 409; `Exception` → 500 `"Erro interno. Tente novamente mais tarde."` (sem detalhes internos)
- [X] T016 [P] Criar `backend/src/main/java/com/taskflow/config/CorsConfig.java` (`@Configuration`, implementa `WebMvcConfigurer`) mapeando `/api/**` para a origem `http://localhost:5173` e métodos `GET`, `POST`, `PATCH`, `DELETE`, `OPTIONS`
- [X] T017 Criar `backend/src/main/java/com/taskflow/service/TarefaService.java` (`@Service`, injeção por construtor de `TarefaRepository`) com método privado `buscarPorId(Long id)` que lança `TarefaNaoEncontradaException`; e `backend/src/main/java/com/taskflow/controller/TarefaController.java` (`@RestController`, `@RequestMapping("/api/tarefas")`, injeção por construtor de `TarefaService`), ainda sem endpoints

### Frontend

- [X] T018 [P] Criar `frontend/src/services/tarefaService.js`: instância Axios com `baseURL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080/api'` (única definição da URL); funções `listarTarefas()`, `criarTarefa(dados)`, `concluirTarefa(id)`, `excluirTarefa(id)` retornando `response.data`; função `extrairMensagemErro(error)` que retorna `"Não foi possível conectar ao servidor."` sem `error.response`, senão `ErroResponse.mensagem` seguida das mensagens de `erros[]`, com fallback `"Ocorreu um erro inesperado."`
- [X] T019 [P] Criar `frontend/src/components/Mensagem.jsx`: props `{ tipo, texto, onFechar }` (`tipo` = `"sucesso"` | `"erro"`); não renderiza nada sem `texto`; usa `role="alert"` para erro e `role="status"` para sucesso; botão "×" chama `onFechar`
- [X] T020 [P] Criar `frontend/src/index.css` com estilos base: fonte do sistema, contêiner central (máx. ~800px), formulário, cartões de tarefa, botões, `.mensagem--sucesso`/`.mensagem--erro`, selos `.status--pendente`/`.status--concluida`, e media query `@media (max-width: 600px)` empilhando os elementos; layout sem rolagem horizontal a partir de 360px de largura (FR-023: `box-sizing: border-box`, `max-width: 100%`, `overflow-wrap: anywhere` em título/descrição)
- [X] T021 Criar `frontend/src/pages/PaginaPrincipal.jsx` com estado `tarefas` (array), `carregando` (bool) e `mensagem` (`{ tipo, texto }` ou `null`); função `carregarTarefas()` chamada em `useEffect` na montagem (erro → mensagem de erro); helpers `exibirSucesso(texto)` e `exibirErro(error)`; mensagem some após 4 s (`setTimeout` com limpeza); renderiza título "TaskFlow" e `<Mensagem />`. Criar `frontend/src/App.jsx` que apenas renderiza `<PaginaPrincipal />`

**Checkpoint**: backend sobe com camadas e handler de erros; `cd frontend && npm install && npm run dev` exibe a página "TaskFlow" em `http://localhost:5173`.

---

## Phase 3: User Story 1 - Cadastrar e visualizar tarefas (Priority: P1) 🎯 MVP

**Goal**: Cadastrar tarefa válida (status PENDENTE, id e data automáticos) e listar todas, da mais
recente para a mais antiga, com mensagem de lista vazia (F01, F02; FR-001–FR-010).

**Independent Test**: com o sistema vazio, ver a mensagem de lista vazia; cadastrar "Comprar pão"
e vê-la no topo com id, título, status PENDENTE e data; título só com espaços é rejeitado.

### Tests for User Story 1

- [X] T022 [P] [US1] Criar `backend/src/test/java/com/taskflow/service/TarefaServiceTest.java` (`@ExtendWith(MockitoExtension.class)`, `@Mock TarefaRepository`, `@InjectMocks TarefaService`) com testes: `criar` salva tarefa com `status` `PENDENTE`, `dataCriacao` não nula e título/descrição recebidos; `listar` retorna os itens de `findAllByOrderByDataCriacaoDescIdDesc()` convertidos em `TarefaResponse` na mesma ordem
- [X] T023 [P] [US1] Criar `backend/src/test/java/com/taskflow/controller/TarefaControllerIntegrationTest.java` (`@SpringBootTest`, `@AutoConfigureMockMvc` — confirmar pacote no Boot 4 —, `MockMvc`, `TarefaRepository.deleteAll()` em `@BeforeEach`) com cenários: GET vazio → 200 `[]`; POST `{"titulo":"Comprar pão"}` → 201, header `Location`, `status` `PENDENTE`, `id` e `dataCriacao` presentes; POST `"  Comprar pão  "` → título salvo sem espaços extremos; POST sem título, com `""` e com `"   "` → 400 e `erros[0].campo == "titulo"`; título com 100 caracteres → 201 e com 101 → 400; descrição com 500 caracteres → 201 e com 501 → 400; descrição `"   "` → `descricao` null; corpo com `"status":"CONCLUIDA"` → criada como `PENDENTE`; JSON malformado → 400; GET após dois cadastros → a mais recente primeiro

### Implementation for User Story 1

- [X] T024 [US1] Criar record `backend/src/main/java/com/taskflow/dto/TarefaRequest.java` (`String titulo, String descricao`) com construtor compacto que aplica `trim()` em ambos (null-safe) e converte descrição vazia em `null`; validações: `titulo` `@NotBlank(message = "O título é obrigatório")` e `@Size(max = 100, message = "O título deve ter no máximo 100 caracteres")`; `descricao` `@Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres")`
- [X] T025 [US1] Implementar em `backend/src/main/java/com/taskflow/service/TarefaService.java` os métodos `TarefaResponse criar(TarefaRequest request)` (cria `new Tarefa(titulo, descricao)` — status `PENDENTE` e data automáticos — e salva) e `List<TarefaResponse> listar()` (usa `findAllByOrderByDataCriacaoDescIdDesc()`), com `@Transactional` / `@Transactional(readOnly = true)`
- [X] T026 [US1] Implementar em `backend/src/main/java/com/taskflow/controller/TarefaController.java`: `POST` com `@Valid @RequestBody TarefaRequest` retornando `ResponseEntity.created(URI "/api/tarefas/{id}").body(...)` (201) e `GET` retornando a lista (200)
- [X] T027 [US1] Executar `./mvnw test` em `backend/` (T022 e T023 passando) e validar os passos 1–3 da tabela curl de `specs/001-task-management/quickstart.md`
- [X] T028 [P] [US1] Criar `frontend/src/components/TarefaForm.jsx`: inputs controlados `titulo` (`required`, `maxLength={100}`) e `descricao` (`textarea`, `maxLength={500}`, opcional); prop `onCriar(dados)` assíncrona; botão "Adicionar" desabilitado durante o envio; limpa os campos somente se `onCriar` concluir com sucesso
- [X] T029 [P] [US1] Criar `frontend/src/components/TarefaItem.jsx`: exibe `#id`, título, descrição (omitida se `null`), selo de status ("Pendente"/"Concluída") e `dataCriacao` formatada como `dd/mm/aaaa hh:mm` (ex.: `15/12/2026 10:30`) por uma função `formatarData` no próprio componente que monta o texto a partir de `getDate()`, `getMonth() + 1`, `getFullYear()`, `getHours()` e `getMinutes()` com `padStart(2, '0')` (sem vírgula, independente do navegador); classe `tarefa--pendente` ou `tarefa--concluida` (concluída com título riscado e cor distinta)
- [X] T030 [P] [US1] Criar `frontend/src/components/TarefaLista.jsx`: props `{ tarefas, carregando }`; exibe "Carregando tarefas..." quando `carregando`; "Nenhuma tarefa cadastrada." quando vazia; senão `<ul>` com um `TarefaItem` por tarefa (`key = id`)
- [X] T031 [US1] Integrar em `frontend/src/pages/PaginaPrincipal.jsx`: renderizar `TarefaForm` e `TarefaLista`; `handleCriar(dados)` chama `criarTarefa`, exibe "Tarefa cadastrada com sucesso.", recarrega a lista e propaga a falha ao formulário (para não limpar os campos) após exibir o erro via `extrairMensagemErro`
- [X] T032 [US1] Validar manualmente os cenários 1–3 da seção "Validação da interface" de `specs/001-task-management/quickstart.md`

**Checkpoint**: MVP — cadastro e listagem funcionando ponta a ponta.

---

## Phase 4: User Story 2 - Concluir tarefa (Priority: P2)

**Goal**: Marcar tarefa PENDENTE como CONCLUIDA de forma persistida e definitiva (F03; FR-011–FR-013a, FR-019).

**Independent Test**: cadastrar uma tarefa, concluí-la, recarregar a página e vê-la CONCLUIDA sem botão "Concluir"; nova tentativa via API → 409; id inexistente → 404.

### Tests for User Story 2

- [X] T033 [US2] Adicionar em `backend/src/test/java/com/taskflow/service/TarefaServiceTest.java`: `concluir` de tarefa pendente → status `CONCLUIDA` e retorno atualizado; `concluir` de tarefa já concluída → `TarefaJaConcluidaException` e status inalterado; `concluir` de id inexistente → `TarefaNaoEncontradaException`
- [X] T034 [US2] Adicionar em `backend/src/test/java/com/taskflow/controller/TarefaControllerIntegrationTest.java`: `PATCH /api/tarefas/{id}/concluir` → 200 com `status` `CONCLUIDA` e GET posterior confirma persistência; repetir → 409; id `999` → 404 com `mensagem` `"Tarefa não encontrada"`; id `abc` → 400

### Implementation for User Story 2

- [X] T035 [US2] Implementar `TarefaResponse concluir(Long id)` em `backend/src/main/java/com/taskflow/service/TarefaService.java` (`@Transactional`): `buscarPorId`; se `isConcluida()` lança `TarefaJaConcluidaException`; senão `tarefa.concluir()`, salva e retorna `TarefaResponse`. Não existe operação inversa (FR-013a)
- [X] T036 [US2] Implementar `@PatchMapping("/{id}/concluir")` em `backend/src/main/java/com/taskflow/controller/TarefaController.java` retornando 200 com a tarefa; executar `./mvnw test` e passos 4–6 da tabela curl do quickstart
- [X] T037 [US2] Em `frontend/src/components/TarefaItem.jsx` adicionar botão "Concluir" exibido somente quando `status === 'PENDENTE'` (prop `onConcluir(id)`) e em `frontend/src/components/TarefaLista.jsx` repassar `onConcluir`
- [X] T038 [US2] Em `frontend/src/pages/PaginaPrincipal.jsx` implementar `handleConcluir(id)`: chama `concluirTarefa`, exibe "Tarefa concluída com sucesso." e recarrega a lista; em erro (404/409/rede) exibe a mensagem de `extrairMensagemErro` e recarrega a lista para refletir o estado real; validar cenário 4 de "Validação da interface" do quickstart

**Checkpoint**: US1 + US2 funcionando de forma independente.

---

## Phase 5: User Story 3 - Excluir tarefa (Priority: P3)

**Goal**: Excluir definitivamente qualquer tarefa após confirmação (F04; FR-014–FR-016, FR-019).

**Independent Test**: cadastrar uma tarefa, clicar "Excluir", cancelar (nada muda), clicar de novo e confirmar → some da lista mesmo após recarregar; DELETE repetido via API → 404.

### Tests for User Story 3

- [X] T039 [US3] Adicionar em `backend/src/test/java/com/taskflow/service/TarefaServiceTest.java`: `excluir` de tarefa existente chama `delete` no repositório; `excluir` de id inexistente → `TarefaNaoEncontradaException` e `delete` nunca chamado
- [X] T040 [US3] Adicionar em `backend/src/test/java/com/taskflow/controller/TarefaControllerIntegrationTest.java`: `DELETE /api/tarefas/{id}` → 204 sem corpo e GET posterior não contém a tarefa; repetir → 404; id `abc` → 400

### Implementation for User Story 3

- [X] T041 [US3] Implementar `void excluir(Long id)` em `backend/src/main/java/com/taskflow/service/TarefaService.java` (`@Transactional`): `buscarPorId` e `tarefaRepository.delete(tarefa)` (exclusão definitiva)
- [X] T042 [US3] Implementar `@DeleteMapping("/{id}")` em `backend/src/main/java/com/taskflow/controller/TarefaController.java` retornando `ResponseEntity.noContent()` (204); executar `./mvnw test` e passos 7–8 da tabela curl do quickstart
- [X] T043 [US3] Em `frontend/src/components/TarefaItem.jsx` adicionar botão "Excluir" para qualquer status (prop `onExcluir(id)`) e em `frontend/src/components/TarefaLista.jsx` repassar `onExcluir`
- [X] T044 [US3] Em `frontend/src/pages/PaginaPrincipal.jsx` implementar `handleExcluir(id)`: `window.confirm('Deseja excluir esta tarefa?')`; se cancelado, retorna sem alterar nada; senão chama `excluirTarefa`, exibe "Tarefa excluída com sucesso." e recarrega a lista; em erro exibe a mensagem e recarrega; validar cenários 5–6 de "Validação da interface" do quickstart

**Checkpoint**: US1–US3 funcionando.

---

## Phase 6: User Story 4 - Visualizar indicadores (Priority: P4)

**Goal**: Exibir Total, Pendentes e Concluídas, sempre coerentes com a lista (F05; FR-017, FR-018).

**Independent Test**: com 0 tarefas → 0/0/0; cadastrar, concluir e excluir e conferir a atualização após cada operação sem recarregar a página.

### Implementation for User Story 4

- [X] T045 [P] [US4] Criar `frontend/src/components/Indicadores.jsx`: prop `{ tarefas }`; calcula `total = tarefas.length`, `pendentes` (`status === 'PENDENTE'`) e `concluidas` (`status === 'CONCLUIDA'`); renderiza três cartões rotulados "Total", "Pendentes" e "Concluídas"
- [X] T046 [US4] Renderizar `<Indicadores tarefas={tarefas} />` no topo de `frontend/src/pages/PaginaPrincipal.jsx` (acima do formulário) e adicionar em `frontend/src/index.css` a grade de indicadores (3 colunas; 1 coluna abaixo de 600px)
- [X] T047 [US4] Validar os cenários de aceitação da US4 (0/0/0; atualização após cadastrar, concluir e excluir) e o cenário 8 (responsividade a partir de 360px) do quickstart

**Checkpoint**: todas as funcionalidades F01–F05 entregues.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [X] T048 [P] Criar `README.md` na raiz: descrição curta, pré-requisitos (JDK 21+, Node 20+), comandos de execução do backend (`./mvnw spring-boot:run`) e frontend (`npm install`, `npm run dev`), URLs (5173, 8080/api/tarefas, 8080/h2-console com JDBC URL `jdbc:h2:mem:taskflow`, usuário `sa`, senha vazia), comando de testes (`./mvnw test`) e tabela dos endpoints com link para `specs/001-task-management/contracts/api-tarefas.md`
- [X] T049 Executar `./mvnw test` em `backend/` e `npm run build` em `frontend/`; ambos sem erros
- [X] T050 Executar a validação completa de `specs/001-task-management/quickstart.md` (tabela curl 1–8 e cenários de interface 1–10, incluindo console H2, backend parado e reinício do backend)
- [X] T051 Revisar o código contra `.specify/memory/constitution.md`: remover código morto/comentado e imports não usados; confirmar ausência de funcionalidades extras (edição, reabertura, filtros, busca, paginação, endpoint de indicadores, autenticação)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: sem dependências
- **Foundational (Phase 2)**: depende do Setup — bloqueia todas as stories
- **US1 (Phase 3)**: depende da Phase 2
- **US2 (Phase 4) e US3 (Phase 5)**: backend depende só da Phase 2; frontend depende de `TarefaItem`/`TarefaLista` criados na US1 (T029, T030)
- **US4 (Phase 6)**: depende da Phase 2 e da lista carregada em `PaginaPrincipal` (T021); valor completo após US1–US3
- **Polish (Phase 7)**: após todas as stories

### Within Each User Story

- Testes escritos antes da implementação e falhando inicialmente
- DTO → Service → Controller → testes passando → frontend
- Tarefas no mesmo arquivo (`TarefaService`, `TarefaController`, testes, `PaginaPrincipal`) são sequenciais

### Key task dependencies

- T009 → T010 → T017 → T025/T035/T041
- T011, T012, T013, T014 → T015
- T024 → T025 → T026
- T018, T019, T020 → T021 → T031 → T038 → T044 → T046
- T029, T030 → T037 → T043

---

## Parallel Example: Phase 2 (Foundational)

```bash
# Após T009 (entidade), em paralelo:
Task: "T011 TarefaResponse em backend/src/main/java/com/taskflow/dto/TarefaResponse.java"
Task: "T012 ErroResponse em backend/src/main/java/com/taskflow/dto/ErroResponse.java"
Task: "T013 TarefaNaoEncontradaException em backend/src/main/java/com/taskflow/exception/"
Task: "T014 TarefaJaConcluidaException em backend/src/main/java/com/taskflow/exception/"
Task: "T016 CorsConfig em backend/src/main/java/com/taskflow/config/CorsConfig.java"
Task: "T018 tarefaService.js em frontend/src/services/tarefaService.js"
Task: "T019 Mensagem.jsx em frontend/src/components/Mensagem.jsx"
Task: "T020 index.css em frontend/src/index.css"
```

## Parallel Example: User Story 1

```bash
# Testes em paralelo (arquivos distintos):
Task: "T022 TarefaServiceTest em backend/src/test/java/com/taskflow/service/TarefaServiceTest.java"
Task: "T023 TarefaControllerIntegrationTest em backend/src/test/java/com/taskflow/controller/TarefaControllerIntegrationTest.java"

# Componentes de UI em paralelo:
Task: "T028 TarefaForm em frontend/src/components/TarefaForm.jsx"
Task: "T029 TarefaItem em frontend/src/components/TarefaItem.jsx"
Task: "T030 TarefaLista em frontend/src/components/TarefaLista.jsx"
```

---

## Implementation Strategy

### Ordem backend-first (recomendada — conforme solicitado no plano)

1. **Backend completo e testado**: T001–T004, T007 → T008–T017 → T022–T027 (US1) → T033–T036 (US2) → T039–T042 (US3)
   - **Parar e validar**: `./mvnw test` verde e tabela curl 1–8 do quickstart
2. **Frontend integrado**: T005–T006 → T018–T021 → T028–T032 (US1) → T037–T038 (US2) → T043–T044 (US3) → T045–T047 (US4)
3. **Polish**: T048–T051

### MVP First (User Story 1 Only)

1. Phase 1 + Phase 2
2. Phase 3 (US1) → validar cadastro e listagem ponta a ponta
3. Demonstrar; seguir com US2 → US3 → US4

### Incremental Delivery

Cada story fecha com um checkpoint executável e testado; nenhuma story adiciona funcionalidade
fora da spec (Princípio X).

---

## Notes

- [P] = arquivos diferentes, sem dependências pendentes
- [USx] mapeia a tarefa à user story da spec para rastreabilidade
- Rodar `./mvnw test` ao final de cada story do backend
- Commitar após cada tarefa ou grupo lógico
- Evitar: abstrações extras (interfaces de Service, mappers), Context API/Redux, bibliotecas de componentes, paginação

---

## Phase 8: Convergence

- [X] T052 CRITICAL: Em `backend/src/main/java/com/taskflow/exception/GlobalExceptionHandler.java`, preservar o status HTTP das exceções do Spring MVC que implementam `org.springframework.web.ErrorResponse` (ex.: `HttpRequestMethodNotSupportedException` → 405, `NoResourceFoundException` → 404, `HttpMediaTypeNotSupportedException` → 415), respondendo com `ErroResponse` e mensagem em português, sem registrá-las como "Erro inesperado"; o handler genérico deve devolver 500 e registrar log apenas para falhas realmente inesperadas, per Constitution VI (contradicts)
- [X] T053 Adicionar em `backend/src/test/java/com/taskflow/controller/TarefaControllerIntegrationTest.java` testes de regressão: `GET /api/tarefas/1` → 405, `PUT /api/tarefas` → 405, `POST /api/tarefas` com `Content-Type: text/plain` → 415 e `GET /api/inexistente` → 404, todos com corpo `ErroResponse`, per Constitution VIII (missing)
