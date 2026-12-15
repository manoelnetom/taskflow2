# Implementation Plan: TaskFlow — Gerenciamento Pessoal de Tarefas

**Branch**: `001-task-management` | **Date**: 2026-12-15 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `specs/001-task-management/spec.md`

## Summary

TaskFlow permite cadastrar, listar, concluir e excluir tarefas em uma única página Web, com
indicadores de total, pendentes e concluídas. A solução é composta por duas aplicações
independentes:

- **backend**: API REST em Java 21 + Spring Boot 4, em camadas
  Controller → Service → Repository, com DTOs, Bean Validation, Spring Data JPA e H2 em memória
  (console H2 habilitado para demonstração);
- **frontend**: SPA em React + Vite (JavaScript), consumindo a API via Axios, com CSS simples.

O desenvolvimento segue em etapas pequenas: primeiro o backend funcional e testado, depois o
frontend integrado. Decisões detalhadas em [research.md](./research.md).

## Technical Context

**Language/Version**: Java 21 (backend); JavaScript ES2022 + JSX (frontend)

**Primary Dependencies**:
- Backend: Spring Boot 4 (starters Web MVC, Data JPA, Validation), H2, módulo de console H2,
  Maven (com Maven Wrapper)
- Frontend: React, Vite, Axios

**Storage**: H2 em memória (`jdbc:h2:mem:taskflow`); dados reiniciam a cada execução do backend

**Testing**: JUnit 5 + Mockito (unitários do Service); Spring Boot Test + MockMvc com H2
(integração dos endpoints). Frontend sem testes automatizados (ver Complexity Tracking)

**Target Platform**: execução local — backend em `http://localhost:8080`, frontend em
`http://localhost:5173`; navegadores modernos em desktop e celular

**Project Type**: aplicação Web (backend + frontend independentes)

**Performance Goals**: lista e indicadores atualizados em até 1 s após cada operação (SC-004)

**Constraints**: sem autenticação, Docker, Redux, Context API, banco externo, paginação ou
bibliotecas de componentes; execução com poucos comandos

**Scale/Scope**: 1 usuário, até algumas centenas de tarefas, 1 página, 4 endpoints

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| # | Princípio / Restrição | Como o plano atende | Status |
|---|---|---|---|
| I | Simplicidade | 1 entidade, 4 endpoints, pacotes por camada, sem interfaces de Service, sem mappers externos | ✅ |
| II | Separação backend × frontend | Diretórios `backend/` e `frontend/` independentes; comunicação só por REST/JSON | ✅ |
| III | Camadas Controller/Service/Repository | `controller`, `service`, `repository`; DTOs isolam a entidade | ✅ |
| IV | Código limpo | Nomes de domínio em português, métodos curtos, tratamento de erros centralizado | ✅ |
| V | Validação | Bean Validation nos DTOs + regras de estado no Service; 400 com corpo padronizado | ✅ |
| VI | API REST | POST 201, GET 200, PATCH 200, DELETE 204, 400, 404, 409 — ver [contrato](./contracts/api-tarefas.md) | ✅ |
| VII | Persistência relacional + JPA | H2 (relacional, embarcado) via Spring Data JPA; sem SQL nativo | ✅ |
| VIII | Testabilidade | Unitários do Service + integração dos 4 endpoints; `./mvnw test` | ✅ |
| IX | Interface objetiva | Página única, responsiva, CSS simples, mensagens de sucesso/erro | ✅ |
| X | Desenvolvimento incremental | Apenas F01–F05; sem edição, filtros, busca, paginação ou reabertura | ✅ |
| R | Restrições do projeto | Sem auth, microsserviços ou Docker; 2 comandos por aplicação | ✅ |

**Resultado pré-pesquisa**: aprovado, sem violações.
**Resultado pós-design (Phase 1)**: aprovado — data model, contrato e quickstart mantêm todos os
itens acima; nenhuma camada, endpoint ou dependência adicional foi introduzida.

## Project Structure

### Documentation (this feature)

```text
specs/001-task-management/
├── plan.md              # Este arquivo
├── research.md          # Phase 0 — decisões técnicas
├── data-model.md        # Phase 1 — entidade Tarefa e DTOs
├── quickstart.md        # Phase 1 — execução e validação local
├── contracts/
│   └── api-tarefas.md   # Phase 1 — contrato REST
├── checklists/
│   └── requirements.md
└── tasks.md             # Phase 2 (/speckit-tasks — ainda não criado)
```

### Source Code (repository root)

```text
backend/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/wrapper/          # Maven Wrapper
└── src/
    ├── main/
    │   ├── java/com/taskflow/
    │   │   ├── TaskflowApplication.java
    │   │   ├── config/
    │   │   │   └── CorsConfig.java                     # libera http://localhost:5173 em /api/**
    │   │   ├── controller/
    │   │   │   └── TarefaController.java               # /api/tarefas
    │   │   ├── dto/
    │   │   │   ├── TarefaRequest.java                  # entrada (record + validações)
    │   │   │   ├── TarefaResponse.java                 # saída (record)
    │   │   │   └── ErroResponse.java                   # corpo de erro padronizado
    │   │   ├── entity/
    │   │   │   ├── Tarefa.java                         # @Entity
    │   │   │   └── StatusTarefa.java                   # enum PENDENTE, CONCLUIDA
    │   │   ├── exception/
    │   │   │   ├── TarefaNaoEncontradaException.java   # → 404
    │   │   │   ├── TarefaJaConcluidaException.java     # → 409
    │   │   │   └── GlobalExceptionHandler.java         # @RestControllerAdvice
    │   │   ├── repository/
    │   │   │   └── TarefaRepository.java               # JpaRepository<Tarefa, Long>
    │   │   └── service/
    │   │       └── TarefaService.java                  # regras de negócio
    │   └── resources/
    │       └── application.properties                  # porta 8080, H2 mem, console H2
    └── test/java/com/taskflow/
        ├── service/
        │   └── TarefaServiceTest.java                  # unitário (Mockito)
        └── controller/
            └── TarefaControllerIntegrationTest.java    # integração (MockMvc + H2)

frontend/
├── package.json
├── vite.config.js                                      # porta 5173
├── index.html
└── src/
    ├── main.jsx
    ├── App.jsx                                         # composição: renderiza PaginaPrincipal
    ├── index.css                                       # estilos globais e responsivos
    ├── services/
    │   └── tarefaService.js                            # instância Axios + URL da API centralizada
    ├── pages/
    │   └── PaginaPrincipal.jsx                         # estado, carregamento e orquestração
    └── components/
        ├── Indicadores.jsx                             # total / pendentes / concluídas
        ├── TarefaForm.jsx                              # formulário de cadastro
        ├── TarefaLista.jsx                             # lista ou mensagem de vazio
        ├── TarefaItem.jsx                              # uma tarefa + ações concluir/excluir
        └── Mensagem.jsx                                # feedback de sucesso/erro

README.md                                               # como executar backend e frontend
```

**Structure Decision**: aplicação Web com dois projetos independentes, `backend/` (Maven) e
`frontend/` (npm), conforme Princípio II. O backend usa pacotes por camada (uma única entidade
não justifica pacotes por funcionalidade). O frontend segue a organização sugerida
(`components`, `services`, `pages`, `App.jsx`); o estado fica em `PaginaPrincipal` e desce por
props — sem Context API ou Redux.

## Principais Decisões Técnicas

Resumo; justificativas e alternativas em [research.md](./research.md).

1. **DTOs como `record`** com normalização no construtor compacto (trim do título/descrição;
   descrição em branco → `null`), para que `@NotBlank`/`@Size` validem o valor já normalizado.
2. **Status inicial e data de criação definidos no backend** (Service/entidade); o
   `TarefaRequest` não possui campo de status nem de data.
3. **Concluir tarefa já concluída → 409 Conflict** (`TarefaJaConcluidaException`); tarefa
   inexistente → 404 (`TarefaNaoEncontradaException`); ambos tratados no
   `GlobalExceptionHandler` com `ErroResponse` padronizado.
4. **Listagem ordenada** por `dataCriacao` decrescente (e `id` decrescente como desempate) via
   método derivado do Spring Data.
5. **Indicadores calculados no frontend** a partir da lista retornada por `GET /api/tarefas`:
   não há endpoint extra (não previsto), e os números sempre coincidem com a lista (SC-005).
6. **Após cada operação bem-sucedida o frontend recarrega a lista** (`GET`), garantindo
   consistência com o banco com uma única fonte de verdade.
7. **Confirmação de exclusão** com `window.confirm` (sem componente de modal).
8. **CORS** configurado globalmente em `CorsConfig` para a origem `http://localhost:5173`.
9. **H2 em memória** com console em `/h2-console`; schema gerado pelo Hibernate
   (`ddl-auto=create-drop`), sem migrations.
10. **Maven Wrapper** no backend para executar com `./mvnw spring-boot:run` sem Maven instalado.

## Etapas de Desenvolvimento

Detalhamento final virá em `tasks.md`; ordem prevista:

1. **Esqueleto do backend** — projeto Maven, `application.properties`, aplicação sobe na 8080
   e console H2 acessível.
2. **Entidade e repositório** — `Tarefa`, `StatusTarefa`, `TarefaRepository`.
3. **Cadastrar e listar (US1)** — DTOs, Service, Controller, handler de erros; testes unitários
   e de integração de POST/GET.
4. **Concluir (US2)** — PATCH com 404/409; testes.
5. **Excluir (US3)** — DELETE com 204/404; testes.
6. **CORS** e verificação manual da API (curl/console H2).
7. **Esqueleto do frontend** — Vite + React + Axios, `tarefaService.js`.
8. **Página principal com lista e formulário (US1)** — mensagens de sucesso/erro e vazio.
9. **Concluir e excluir na interface (US2, US3)** — confirmação de exclusão.
10. **Indicadores (US4)** e ajustes responsivos.
11. **README** e validação ponta a ponta com o [quickstart](./quickstart.md).

## Complexity Tracking

| Ponto | Por que | Alternativa mais simples rejeitada porque |
|---|---|---|
| Frontend sem testes automatizados | O escopo de testes definido pelo usuário cobre Service (unitário) e endpoints REST (integração), onde estão as regras de negócio (Princípio VIII). A UI não contém regras de negócio. | Adicionar Vitest/Testing Library ampliaria dependências e escopo além do solicitado; validação da UI é feita pelo quickstart. |
