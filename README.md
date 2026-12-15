# TaskFlow

Aplicação Web simples para gerenciamento pessoal de tarefas: cadastrar, listar, concluir e
excluir tarefas, com indicadores de total, pendentes e concluídas.

- **backend/**: API REST — Java 21, Spring Boot 4, Spring Data JPA, Bean Validation, H2 em memória
- **frontend/**: React + Vite + Axios, CSS simples

## Pré-requisitos

- JDK 21 ou superior
- Node.js 20.19+ (ou 22.12+) e npm
- Portas livres: 8080 (backend) e 5173 (frontend)

Não é preciso instalar Maven nem banco de dados (o backend usa o Maven Wrapper e o H2 embarcado).

## Como executar

```bash
# Terminal 1 — backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run

# Terminal 2 — frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Abra **http://localhost:5173**.

> O banco é em memória: as tarefas são apagadas quando o backend é reiniciado.

## Console H2

Disponível em **http://localhost:8080/h2-console** com o backend em execução:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:taskflow` |
| User Name | `sa` |
| Password | *(em branco)* |

Exemplo: `SELECT * FROM TAREFA;`

## Testes

```bash
cd backend
./mvnw test
```

Executa os testes unitários do `TarefaService` e os testes de integração dos endpoints.

## API

Base: `http://localhost:8080/api` — contrato completo em
[specs/001-task-management/contracts/api-tarefas.md](specs/001-task-management/contracts/api-tarefas.md).

| Método | Caminho | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| POST | `/api/tarefas` | Cadastrar tarefa | 201 | 400 |
| GET | `/api/tarefas` | Listar tarefas (mais recente primeiro) | 200 | — |
| PATCH | `/api/tarefas/{id}/concluir` | Concluir tarefa | 200 | 400, 404, 409 |
| DELETE | `/api/tarefas/{id}` | Excluir tarefa | 204 | 400, 404 |

Exemplo:

```bash
curl -X POST http://localhost:8080/api/tarefas \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"Comprar pão","descricao":"Na padaria"}'
```

## Estrutura

```text
backend/src/main/java/com/taskflow/
├── config/        CORS
├── controller/    endpoints REST
├── dto/           entrada e saída da API
├── entity/        Tarefa e StatusTarefa
├── exception/     exceções e tratamento global de erros
├── repository/    acesso a dados (Spring Data JPA)
└── service/       regras de negócio

frontend/src/
├── components/    Indicadores, TarefaForm, TarefaLista, TarefaItem, Mensagem
├── pages/         PaginaPrincipal
├── services/      tarefaService (Axios + URL da API)
└── App.jsx
```

## Documentação do projeto

- Constituição: [.specify/memory/constitution.md](.specify/memory/constitution.md)
- Especificação, plano e tarefas: [specs/001-task-management/](specs/001-task-management/)
