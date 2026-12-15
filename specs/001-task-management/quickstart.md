# Quickstart: TaskFlow

Guia para executar e validar o TaskFlow localmente.

## Pré-requisitos

- JDK 21 ou superior
- Node.js 20.19+ (ou 22.12+) e npm
- Portas livres: 8080 (backend) e 5173 (frontend)

## Executar

```bash
# Terminal 1 — backend
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run

# Terminal 2 — frontend
cd frontend
npm install
npm run dev
```

- Aplicação: http://localhost:5173
- API: http://localhost:8080/api/tarefas
- Console H2: http://localhost:8080/h2-console — JDBC URL `jdbc:h2:mem:taskflow`, usuário `sa`,
  senha em branco

## Testes automatizados

```bash
cd backend
./mvnw test
```

Resultado esperado: todos os testes de `TarefaServiceTest` e
`TarefaControllerIntegrationTest` passam.

## Validação da API (curl)

Contrato completo em [contracts/api-tarefas.md](./contracts/api-tarefas.md).

| # | Comando | Esperado |
|---|---|---|
| 1 | `curl -i localhost:8080/api/tarefas` | `200`, `[]` |
| 2 | `curl -i -X POST localhost:8080/api/tarefas -H 'Content-Type: application/json' -d '{"titulo":"Comprar pão"}'` | `201`, `status` PENDENTE, `Location` |
| 3 | mesmo POST com `{"titulo":"   "}` | `400`, erro no campo `titulo` |
| 4 | `curl -i -X PATCH localhost:8080/api/tarefas/1/concluir` | `200`, `status` CONCLUIDA |
| 5 | repetir o passo 4 | `409` |
| 6 | `curl -i -X PATCH localhost:8080/api/tarefas/999/concluir` | `404` |
| 7 | `curl -i -X DELETE localhost:8080/api/tarefas/1` | `204` |
| 8 | repetir o passo 7 | `404` |

## Validação da interface (cenários da spec)

1. **Lista vazia (US1)**: abrir a página → mensagem de "nenhuma tarefa"; indicadores 0/0/0.
2. **Cadastro válido (US1)**: título "Comprar pão" → mensagem de sucesso, tarefa no topo da lista
   com id, título, status PENDENTE e data; indicadores 1/1/0.
3. **Cadastro inválido (US1)**: título só com espaços → mensagem de erro do backend; nada é
   cadastrado. Os campos não aceitam digitar além de 100 (título) e 500 (descrição)
   caracteres; a rejeição de valores acima do limite é coberta pelo teste de integração
   (`TarefaControllerIntegrationTest`).
4. **Concluir (US2)**: botão "Concluir" → status CONCLUIDA, visual diferente, botão some;
   indicadores 1/0/1; recarregar a página mantém o estado.
5. **Excluir (US3)**: botão "Excluir" → confirmação; cancelar mantém a tarefa; confirmar remove
   e exibe sucesso; indicadores atualizados.
6. **Tarefa inexistente**: excluir a tarefa via curl e então tentar concluí-la na interface →
   mensagem "Tarefa não encontrada".
7. **Backend parado**: interromper o backend e tentar cadastrar → mensagem de erro de
   comunicação.
8. **Responsividade (FR-023)**: reduzir a janela para 360px de largura → layout utilizável,
   sem rolagem horizontal.
9. **Console H2**: consultar `SELECT * FROM TAREFA` e conferir os dados.
10. **Reinício do backend**: reiniciar o backend e recarregar a página → lista vazia
    (comportamento esperado do banco em memória).
