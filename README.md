# TaskFlow

Aplicação Web simples para **gerenciamento pessoal de tarefas**: cadastre, acompanhe, conclua e
exclua tarefas em uma única página, com indicadores do que está pendente e do que já foi feito.

<p align="center">
  <img src="docs/taskflow-desktop.png" alt="TaskFlow no desktop" width="640" />
  &nbsp;
  <img src="docs/taskflow-celular.png" alt="TaskFlow no celular" width="180" />
</p>

## Sumário

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Como executar](#como-executar)
- [Testes](#testes)
- [API REST](#api-rest)
- [Console H2](#console-h2)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Documentação](#documentação)

## Funcionalidades

| # | Funcionalidade | Descrição |
|---|---|---|
| F01 | Cadastrar tarefa | Título obrigatório (até 100 caracteres) e descrição opcional (até 500). Id, status `PENDENTE` e data de criação são gerados automaticamente. |
| F02 | Listar tarefas | Exibe id, título, descrição, status e data de criação, da mais recente para a mais antiga. Pendentes e concluídas têm visual distinto. |
| F03 | Concluir tarefa | Muda o status de `PENDENTE` para `CONCLUIDA`. A conclusão é definitiva. |
| F04 | Excluir tarefa | Remove a tarefa definitivamente, após confirmação. |
| F05 | Indicadores | Total de tarefas, pendentes e concluídas, atualizados após cada operação. |

**Regras de negócio**

- O título não pode ser vazio nem conter somente espaços; espaços nas extremidades são removidos.
- Toda tarefa nasce com status `PENDENTE`, independentemente do que o cliente enviar.
- Só tarefas existentes podem ser concluídas ou excluídas; caso contrário, a resposta é
  "Tarefa não encontrada".
- Uma tarefa já concluída não pode ser concluída de novo.

Fora do escopo: autenticação, edição de tarefas, filtros, busca e paginação.

## Tecnologias

| Camada | Tecnologias |
|---|---|
| Backend | Java 21 · Spring Boot 4 (Web MVC, Data JPA, Validation) · H2 em memória · Maven |
| Frontend | React · Vite · JavaScript · Axios · CSS simples |
| Testes | JUnit 5 · Mockito · Spring Boot Test (MockMvc) |

## Como executar

### Pré-requisitos

- JDK 21 ou superior
- Node.js 20.19+ (ou 22.12+) e npm
- Portas livres: **8080** (backend) e **5173** (frontend)

Não é preciso instalar Maven nem banco de dados: o backend traz o Maven Wrapper e usa H2 embarcado.

### Passo a passo

Em dois terminais, a partir da raiz do projeto:

```bash
# Terminal 1 — backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

```bash
# Terminal 2 — frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

Abra **http://localhost:5173**.

> [!NOTE]
> O banco é em memória: as tarefas são apagadas sempre que o backend é reiniciado.

| Serviço | Endereço |
|---|---|
| Aplicação | http://localhost:5173 |
| API | http://localhost:8080/api/tarefas |
| Console H2 | http://localhost:8080/h2-console |

## Testes

```bash
cd backend
./mvnw test
```

São 33 testes automatizados:

- **Unitários** (`TarefaServiceTest`): regras de negócio do `TarefaService` — criação como
  `PENDENTE`, conclusão, tarefa já concluída, exclusão e tarefa inexistente.
- **Integração** (`TarefaControllerIntegrationTest`): todos os endpoints contra o H2 — validações
  (limites de 100/500 caracteres, título só com espaços), códigos HTTP e corpo de erro.

## API REST

Base: `http://localhost:8080/api` · formato JSON · CORS liberado para `http://localhost:5173`.

| Método | Caminho | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `POST` | `/api/tarefas` | Cadastrar tarefa | `201` + header `Location` | `400` |
| `GET` | `/api/tarefas` | Listar tarefas (mais recente primeiro) | `200` | — |
| `PATCH` | `/api/tarefas/{id}/concluir` | Concluir tarefa | `200` | `400`, `404`, `409` |
| `DELETE` | `/api/tarefas/{id}` | Excluir tarefa | `204` | `400`, `404` |

Requisições fora do contrato também recebem o código adequado: `404` (rota inexistente),
`405` (método não suportado), `406` (cliente não aceita JSON; sem corpo e sem efeito colateral)
e `415` (tipo de conteúdo não suportado).

**Exemplo — cadastrar**

```bash
curl -i -X POST http://localhost:8080/api/tarefas \
  -H 'Content-Type: application/json' \
  -d '{"titulo":"Comprar pão","descricao":"Na padaria"}'
```

```json
{
  "id": 1,
  "titulo": "Comprar pão",
  "descricao": "Na padaria",
  "status": "PENDENTE",
  "dataCriacao": "2026-12-15T10:30:00"
}
```

**Formato de erro** (todas as respostas de erro)

```json
{
  "status": 400,
  "mensagem": "Dados inválidos",
  "erros": [{ "campo": "titulo", "mensagem": "O título é obrigatório" }],
  "timestamp": "2026-12-15T10:31:00"
}
```

Contrato completo: [specs/001-task-management/contracts/api-tarefas.md](specs/001-task-management/contracts/api-tarefas.md).

## Console H2

Com o backend em execução, acesse **http://localhost:8080/h2-console**:

| Campo | Valor |
|---|---|
| JDBC URL | `jdbc:h2:mem:taskflow` |
| User Name | `sa` |
| Password | *(em branco)* |

Exemplo de consulta: `SELECT * FROM TAREFA;`

## Estrutura do projeto

```text
taskflow/
├── backend/                         API REST (Spring Boot)
│   └── src/
│       ├── main/java/com/taskflow/
│       │   ├── config/              CORS
│       │   ├── controller/          endpoints REST
│       │   ├── dto/                 objetos de entrada e saída da API
│       │   ├── entity/              Tarefa e StatusTarefa
│       │   ├── exception/           exceções e tratamento global de erros
│       │   ├── repository/          acesso a dados (Spring Data JPA)
│       │   └── service/             regras de negócio
│       └── test/java/com/taskflow/  testes unitários e de integração
├── frontend/                        interface Web (React + Vite)
│   └── src/
│       ├── components/              Indicadores, TarefaForm, TarefaLista, TarefaItem, Mensagem
│       ├── pages/                   PaginaPrincipal
│       ├── services/                tarefaService (Axios + URL da API)
│       └── App.jsx
├── docs/                            capturas de tela
└── specs/001-task-management/       especificação, plano e tarefas
```

O backend segue a arquitetura em camadas **Controller → Service → Repository**; o frontend se
comunica com ele exclusivamente pela API REST.

## Documentação

O projeto foi desenvolvido com [Spec Kit](https://github.com/github/spec-kit) (desenvolvimento
orientado a especificação):

| Documento | Conteúdo |
|---|---|
| [Constituição](.specify/memory/constitution.md) | Princípios e restrições obrigatórios do projeto |
| [Especificação](specs/001-task-management/spec.md) | Requisitos funcionais, regras de negócio e critérios de aceitação |
| [Plano técnico](specs/001-task-management/plan.md) | Arquitetura, tecnologias e decisões técnicas |
| [Modelo de dados](specs/001-task-management/data-model.md) | Entidade Tarefa, DTOs e validações |
| [Tarefas](specs/001-task-management/tasks.md) | Plano de implementação passo a passo |
| [Quickstart](specs/001-task-management/quickstart.md) | Roteiro de validação ponta a ponta |
