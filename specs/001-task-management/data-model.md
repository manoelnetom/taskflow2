# Data Model: TaskFlow

**Feature**: 001-task-management | **Date**: 2026-12-15

## Entidade `Tarefa` (tabela `tarefa`)

| Campo | Tipo Java | Coluna | Restrições | Origem |
|---|---|---|---|---|
| `id` | `Long` | `id` PK | gerado automaticamente (`IDENTITY`) | backend |
| `titulo` | `String` | `titulo` | NOT NULL, até 100 caracteres, não vazio após trim | usuário |
| `descricao` | `String` | `descricao` | opcional (NULL), até 500 caracteres | usuário |
| `status` | `StatusTarefa` | `status` | NOT NULL, armazenado como texto (`EnumType.STRING`) | backend |
| `dataCriacao` | `LocalDateTime` | `data_criacao` | NOT NULL, não atualizável | backend |

Sem relacionamentos.

## Enum `StatusTarefa`

- `PENDENTE` — status inicial de toda tarefa.
- `CONCLUIDA` — estado final.

### Transições

```text
(criação) ──► PENDENTE ──concluir──► CONCLUIDA
                  │                      │
               excluir                excluir
                  ▼                      ▼
             (removida)             (removida)
```

- PENDENTE → CONCLUIDA é a única transição de status (conclusão definitiva).
- Concluir uma tarefa CONCLUIDA é rejeitado (409).
- Exclusão é permitida em qualquer status e é definitiva.

## Regras de validação

| Regra | Onde | Referência |
|---|---|---|
| Título obrigatório, não vazio, não só espaços | `TarefaRequest` (`@NotBlank` após trim) | FR-002 |
| Título ≤ 100 caracteres (após trim) | `TarefaRequest` (`@Size`) + coluna | FR-003 |
| Descrição ≤ 500 caracteres (após trim); em branco → `null` | `TarefaRequest` (`@Size`) + coluna | FR-003 |
| Status inicial PENDENTE | `TarefaService.criar` | FR-005 |
| Data de criação automática | `TarefaService.criar` | FR-006 |
| Só concluir/excluir tarefa existente | `TarefaService` (404) | FR-019 |
| Só concluir tarefa PENDENTE | `TarefaService.concluir` (409) | FR-013, FR-013a |

## DTOs

### `TarefaRequest` (entrada — POST)

| Campo | Tipo | Regras |
|---|---|---|
| `titulo` | `String` | obrigatório; trim; 1–100 caracteres |
| `descricao` | `String` | opcional; trim; em branco → `null`; ≤ 500 caracteres |

Não possui `id`, `status` nem `dataCriacao`; valores enviados para esses campos são ignorados.

### `TarefaResponse` (saída)

| Campo | Tipo | Exemplo |
|---|---|---|
| `id` | `Long` | `1` |
| `titulo` | `String` | `"Comprar pão"` |
| `descricao` | `String` \| `null` | `"Na padaria da esquina"` |
| `status` | `String` | `"PENDENTE"` |
| `dataCriacao` | `String` (ISO-8601) | `"2026-12-15T10:30:00"` |

### `ErroResponse` (saída de erro)

| Campo | Tipo | Descrição |
|---|---|---|
| `status` | `int` | código HTTP |
| `mensagem` | `String` | mensagem geral em português |
| `erros` | lista de `{ campo, mensagem }` | erros por campo (vazia quando não aplicável) |
| `timestamp` | `String` (ISO-8601) | momento do erro |

## Consulta

- Listagem: todas as tarefas, ordenadas por `dataCriacao` DESC, `id` DESC (FR-010).
- Indicadores (frontend): `total = lista.length`; `pendentes = status === "PENDENTE"`;
  `concluidas = status === "CONCLUIDA"`.
