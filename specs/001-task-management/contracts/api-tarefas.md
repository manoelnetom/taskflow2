# Contrato REST: API de Tarefas

**Base URL**: `http://localhost:8080/api` | **Formato**: JSON (UTF-8)
**CORS**: origem permitida `http://localhost:5173`

Modelos (`TarefaResponse`, `ErroResponse`) em [../data-model.md](../data-model.md).

---

## POST /api/tarefas — Cadastrar tarefa (F01)

**Request body**

```json
{ "titulo": "Comprar pão", "descricao": "Na padaria da esquina" }
```

| Status | Quando | Corpo |
|---|---|---|
| `201 Created` | tarefa criada; header `Location: /api/tarefas/{id}` | `TarefaResponse` com `status: "PENDENTE"` |
| `400 Bad Request` | título ausente, vazio, só espaços, >100; descrição >500; JSON inválido | `ErroResponse` |

Exemplo 201:

```json
{
  "id": 1,
  "titulo": "Comprar pão",
  "descricao": "Na padaria da esquina",
  "status": "PENDENTE",
  "dataCriacao": "2026-12-15T10:30:00"
}
```

Exemplo 400:

```json
{
  "status": 400,
  "mensagem": "Dados inválidos",
  "erros": [ { "campo": "titulo", "mensagem": "O título é obrigatório" } ],
  "timestamp": "2026-12-15T10:31:00"
}
```

---

## GET /api/tarefas — Listar tarefas (F02)

| Status | Quando | Corpo |
|---|---|---|
| `200 OK` | sempre | array de `TarefaResponse`, ordenado da mais recente para a mais antiga; `[]` se vazio |

---

## PATCH /api/tarefas/{id}/concluir — Concluir tarefa (F03)

Sem corpo de requisição.

| Status | Quando | Corpo |
|---|---|---|
| `200 OK` | tarefa PENDENTE concluída | `TarefaResponse` com `status: "CONCLUIDA"` |
| `400 Bad Request` | `{id}` não numérico | `ErroResponse` |
| `404 Not Found` | tarefa inexistente | `ErroResponse` (`"Tarefa não encontrada"`) |
| `409 Conflict` | tarefa já CONCLUIDA | `ErroResponse` (`"Tarefa já está concluída"`) |

---

## DELETE /api/tarefas/{id} — Excluir tarefa (F04)

| Status | Quando | Corpo |
|---|---|---|
| `204 No Content` | tarefa removida definitivamente | — |
| `400 Bad Request` | `{id}` não numérico | `ErroResponse` |
| `404 Not Found` | tarefa inexistente | `ErroResponse` (`"Tarefa não encontrada"`) |

---

## Erros genéricos

Valem para qualquer requisição fora do contrato acima. Todos retornam `ErroResponse` com
`erros` vazio.

| Status | Quando | `mensagem` | Exemplo |
|---|---|---|---|
| `404 Not Found` | rota inexistente | `"Recurso não encontrado"` | `GET /api/xyz` |
| `405 Method Not Allowed` | método HTTP não suportado no caminho; header `Allow` lista os métodos aceitos | `"Método HTTP não suportado"` | `GET /api/tarefas/1` → `Allow: DELETE`; `PUT /api/tarefas` |
| `415 Unsupported Media Type` | corpo do POST com `Content-Type` diferente de `application/json` | `"Tipo de conteúdo não suportado"` | `POST /api/tarefas` com `text/plain` |
| `500 Internal Server Error` | falha inesperada | `"Erro interno. Tente novamente mais tarde."` (sem detalhes internos) | — |

Exemplo 405:

```json
{
  "status": 405,
  "mensagem": "Método HTTP não suportado",
  "erros": [],
  "timestamp": "2026-12-15T18:38:19"
}
```

Note que o `404` de rota inexistente (`"Recurso não encontrado"`) é diferente do `404` de tarefa
inexistente nos endpoints de concluir e excluir (`"Tarefa não encontrada"`).

## Fora do contrato (não implementar)

Edição de tarefa, reabertura, filtros, busca, paginação, endpoint de indicadores,
autenticação.
