# Feature Specification: TaskFlow — Gerenciamento Pessoal de Tarefas

**Feature Branch**: `001-task-management`

**Created**: 2026-12-15

**Status**: Draft

**Input**: User description: "Desenvolva o TaskFlow, uma aplicação Web simples para gerenciamento
pessoal de tarefas: cadastrar (F01), listar (F02), concluir (F03) e excluir (F04) tarefas, com
indicadores de total, pendentes e concluídas (F05), em uma única página principal."

## Clarifications

### Session 2026-12-15

- Q: Uma tarefa concluída pode voltar a ficar pendente (reabrir)? → A: Não; a conclusão é
  definitiva (única transição: PENDENTE → CONCLUIDA).
- Q: Antes de excluir uma tarefa, o sistema deve pedir confirmação? → A: Sim; confirmação
  simples, e cancelar não altera nada.
- Q: Em que ordem as tarefas devem aparecer na lista? → A: Por data de criação, da mais
  recente para a mais antiga.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cadastrar e visualizar tarefas (Priority: P1)

O usuário acessa a página principal, preenche um formulário com título (obrigatório) e descrição
(opcional) e cadastra a tarefa. A nova tarefa aparece imediatamente na lista com identificador,
título, descrição, status PENDENTE e data de criação. Quando não há tarefas, a lista mostra uma
mensagem informativa.

**Why this priority**: sem cadastro e listagem não há tarefas para gerenciar; é o núcleo mínimo
que já entrega valor (registrar e consultar atividades).

**Independent Test**: com o sistema vazio, verificar a mensagem de lista vazia; cadastrar uma
tarefa válida e confirmar que ela aparece na lista com todos os campos e status PENDENTE.

**Acceptance Scenarios**:

1. **Given** não existem tarefas cadastradas, **When** o usuário abre a página principal,
   **Then** a lista exibe uma mensagem informando que não há tarefas.
2. **Given** a página principal aberta, **When** o usuário informa o título "Comprar pão" e
   envia o formulário, **Then** o sistema cadastra a tarefa com identificador gerado
   automaticamente, status PENDENTE e data de criação registrada, exibe uma mensagem de sucesso
   e a tarefa passa a constar na lista.
3. **Given** a página principal aberta, **When** o usuário informa título e descrição válidos e
   envia, **Then** a tarefa é exibida na lista com a descrição informada.
4. **Given** a página principal aberta, **When** o usuário envia o formulário com título vazio
   ou contendo somente espaços, **Then** a tarefa não é cadastrada e uma mensagem de erro
   indica que o título é obrigatório.
5. **Given** a página principal aberta, **When** o usuário informa título com mais de 100
   caracteres ou descrição com mais de 500 caracteres, **Then** o formulário impede digitar
   além do limite e, caso um valor acima do limite chegue ao sistema por outro meio, a tarefa
   não é cadastrada e uma mensagem de erro indica o limite excedido.
6. **Given** existem tarefas pendentes e concluídas, **When** o usuário visualiza a lista,
   **Then** consegue distinguir visualmente as pendentes das concluídas.

---

### User Story 2 - Concluir tarefa (Priority: P2)

O usuário marca uma tarefa pendente como concluída diretamente na lista. O status passa a
CONCLUIDA, a alteração é persistida e a tarefa passa a ser exibida como concluída.

**Why this priority**: acompanhar o progresso das atividades é o segundo maior valor do sistema,
mas depende da existência de tarefas.

**Independent Test**: cadastrar uma tarefa, concluí-la, recarregar a página e verificar que ela
permanece com status CONCLUIDA.

**Acceptance Scenarios**:

1. **Given** uma tarefa com status PENDENTE, **When** o usuário aciona a opção de concluir,
   **Then** o status passa a CONCLUIDA, uma mensagem de sucesso é exibida e a tarefa é
   apresentada visualmente como concluída.
2. **Given** uma tarefa concluída, **When** o usuário recarrega a página, **Then** a tarefa
   continua com status CONCLUIDA.
3. **Given** uma tarefa que não existe mais (ex.: excluída em outra aba), **When** o usuário
   tenta concluí-la, **Then** o sistema informa que a tarefa não foi encontrada e nenhuma
   alteração é feita.
4. **Given** uma tarefa já CONCLUIDA, **When** o usuário visualiza a lista, **Then** a opção de
   concluir não está disponível para essa tarefa.

---

### User Story 3 - Excluir tarefa (Priority: P3)

O usuário exclui uma tarefa (pendente ou concluída). A exclusão é definitiva e a tarefa deixa de
aparecer na lista.

**Why this priority**: permite manter a lista organizada, mas o sistema já é útil sem essa
operação.

**Independent Test**: cadastrar uma tarefa, excluí-la, recarregar a página e verificar que ela
não aparece mais.

**Acceptance Scenarios**:

1. **Given** uma tarefa cadastrada, **When** o usuário aciona a opção de excluir e confirma,
   **Then** a tarefa é removida definitivamente, uma mensagem de sucesso é exibida e ela não
   aparece mais na lista, mesmo após recarregar a página.
2. **Given** uma tarefa que não existe mais, **When** o usuário tenta excluí-la, **Then** o
   sistema informa que a tarefa não foi encontrada.
3. **Given** uma tarefa cadastrada, **When** o usuário aciona a opção de excluir e cancela a
   confirmação, **Then** a tarefa permanece na lista e nada é alterado.
4. **Given** a única tarefa cadastrada, **When** o usuário a exclui, **Then** a lista passa a
   exibir a mensagem de lista vazia.

---

### User Story 4 - Visualizar indicadores (Priority: P4)

O usuário vê, no topo da página principal, três indicadores: total de tarefas, quantidade de
pendentes e quantidade de concluídas, sempre coerentes com os dados cadastrados.

**Why this priority**: oferece a visão resumida das atividades; complementa as operações
anteriores.

**Independent Test**: com tarefas em estados conhecidos, verificar os três números; executar
cadastro, conclusão e exclusão e verificar a atualização após cada operação.

**Acceptance Scenarios**:

1. **Given** não existem tarefas, **When** o usuário abre a página, **Then** os indicadores
   mostram Total 0, Pendentes 0 e Concluídas 0.
2. **Given** 3 tarefas pendentes e 2 concluídas, **When** o usuário abre a página, **Then** os
   indicadores mostram Total 5, Pendentes 3 e Concluídas 2.
3. **Given** os indicadores exibidos, **When** o usuário cadastra, conclui ou exclui uma
   tarefa com sucesso, **Then** os indicadores são atualizados sem que o usuário precise
   recarregar a página.

---

### Edge Cases

- Título com espaços no início ou no fim: os espaços extremos são desconsiderados; se nada
  restar, o título é considerado vazio.
- Título com exatamente 100 caracteres ou descrição com exatamente 500 caracteres: aceitos.
- Descrição informada somente com espaços: tratada como descrição não informada.
- Tentativa de concluir uma tarefa já concluída (ex.: por outra aba): a tarefa permanece
  CONCLUIDA e o usuário é informado de que ela já está concluída.
- Conclusão ou exclusão de tarefa inexistente: mensagem "tarefa não encontrada" e lista
  atualizada para refletir o estado real.
- Falha de comunicação com o servidor: o usuário recebe mensagem de erro e os dados exibidos
  não são alterados como se a operação tivesse ocorrido.
- Tarefa sem descrição: exibida na lista sem descrição, sem quebrar o layout.

## Requirements *(mandatory)*

### Functional Requirements

**F01 — Cadastrar tarefa**

- **FR-001**: Users MUST be able to cadastrar uma tarefa informando título e, opcionalmente,
  descrição, por meio de um formulário na página principal.
- **FR-002**: System MUST exigir o título; título vazio ou composto somente por espaços MUST
  ser rejeitado.
- **FR-003**: System MUST rejeitar título com mais de 100 caracteres e descrição com mais de
  500 caracteres (contados após desconsiderar espaços no início e no fim).
- **FR-004**: System MUST gerar automaticamente um identificador único para cada tarefa.
- **FR-005**: System MUST criar toda tarefa com status PENDENTE, independentemente de qualquer
  valor enviado pelo usuário.
- **FR-006**: System MUST registrar automaticamente a data e hora de criação da tarefa.

**F02 — Listar tarefas**

- **FR-007**: System MUST apresentar todas as tarefas cadastradas, exibindo identificador,
  título, descrição, status e data de criação de cada uma.
- **FR-008**: System MUST diferenciar visualmente tarefas PENDENTE e CONCLUIDA.
- **FR-009**: System MUST exibir uma mensagem informativa quando não houver tarefas.
- **FR-010**: System MUST ordenar a lista por data de criação, da tarefa mais recente para a
  mais antiga, independentemente do status.

**F03 — Concluir tarefa**

- **FR-011**: Users MUST be able to marcar uma tarefa PENDENTE como concluída.
- **FR-012**: System MUST alterar o status para CONCLUIDA e persistir a alteração.
- **FR-013**: System MUST oferecer a ação de concluir somente para tarefas PENDENTE e MUST
  informar o usuário caso a tarefa já esteja concluída.
- **FR-013a**: A conclusão MUST ser definitiva: System MUST NOT oferecer meio de retornar uma
  tarefa CONCLUIDA ao status PENDENTE.

**F04 — Excluir tarefa**

- **FR-014**: Users MUST be able to excluir qualquer tarefa cadastrada.
- **FR-015**: System MUST solicitar uma confirmação simples ("Deseja excluir esta tarefa?")
  antes de excluir; se o usuário cancelar, a tarefa MUST permanecer inalterada.
- **FR-016**: System MUST remover a tarefa de forma definitiva; tarefas excluídas MUST NOT
  ser recuperáveis nem aparecer em listagens ou indicadores.

**F05 — Indicadores**

- **FR-017**: System MUST exibir três indicadores: total de tarefas, quantidade de pendentes e
  quantidade de concluídas.
- **FR-018**: Os indicadores MUST refletir os dados atualmente cadastrados e MUST ser
  atualizados após cada cadastro, conclusão ou exclusão bem-sucedidos.

**Regras gerais e experiência do usuário**

- **FR-019**: System MUST permitir concluir ou excluir somente tarefas existentes e MUST
  informar claramente quando a tarefa não for encontrada.
- **FR-020**: System MUST validar todos os dados recebidos e MUST NOT aceitar dados inválidos,
  mesmo que a validação da interface seja contornada.
- **FR-021**: System MUST apresentar mensagens de sucesso e de erro, compreensíveis ao usuário,
  para todas as operações (cadastrar, concluir, excluir e carregar a lista).
- **FR-022**: Todas as funcionalidades MUST estar disponíveis em uma única página principal.
- **FR-023**: A página principal MUST ser utilizável em telas de computador e de celular, a
  partir de 360px de largura, sem rolagem horizontal.
- **FR-024**: System MUST persistir as tarefas em banco de dados, mantendo-as disponíveis após
  recarregar a página enquanto o backend estiver em execução.

### Key Entities

- **Tarefa**: atividade do usuário. Atributos: identificador (gerado automaticamente, único),
  título (obrigatório, até 100 caracteres), descrição (opcional, até 500 caracteres), status
  (PENDENTE ou CONCLUIDA) e data de criação (registrada automaticamente).
- **Status da Tarefa**: conjunto fechado de valores — PENDENTE (inicial) e CONCLUIDA. Única
  transição permitida: PENDENTE → CONCLUIDA.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Um usuário consegue cadastrar uma tarefa em menos de 30 segundos a partir da
  abertura da página.
- **SC-002**: Concluir ou excluir uma tarefa exige no máximo 2 interações (ação + confirmação,
  quando aplicável).
- **SC-003**: 100% das tentativas de cadastro com dados inválidos (título vazio, só espaços,
  acima de 100 caracteres ou descrição acima de 500) são rejeitadas com mensagem explicativa.
- **SC-004**: Após qualquer operação bem-sucedida, lista e indicadores refletem o novo estado
  em até 1 segundo, sem recarregar a página.
- **SC-005**: Os indicadores coincidem em 100% dos casos com a contagem real das tarefas
  exibidas na lista.
- **SC-006**: 100% das operações sobre tarefas inexistentes resultam em mensagem de "tarefa
  não encontrada", sem alteração de dados.
- **SC-007**: Um usuário sem treinamento prévio identifica, em menos de 5 segundos, quais
  tarefas estão pendentes e quais estão concluídas.

## Assumptions

- O sistema é de uso pessoal por um único usuário; não há autenticação, autorização nem
  separação de tarefas por usuário (conforme a Constituição).
- Edição de título/descrição, filtros, busca, paginação, prazos, prioridades e categorias
  estão fora do escopo.
- O volume esperado é pequeno (até algumas centenas de tarefas), dispensando paginação.
- A data de criação é exibida no formato brasileiro dd/mm/aaaa hh:mm (ex.: 15/12/2026 10:30).
- Os dados ficam em um banco em memória, adequado para demonstração local: as tarefas são
  perdidas quando o backend é reiniciado.
- Espaços no início e no fim do título e da descrição são desconsiderados ao salvar.
- As mensagens da interface são apresentadas em português.
