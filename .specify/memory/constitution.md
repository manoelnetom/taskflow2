<!--
Sync Impact Report
==================
Version change: (template, sem versão) → 1.0.0
Bump rationale: ratificação inicial — todos os placeholders substituídos por conteúdo concreto.

Modified principles (template → novo título):
  - [PRINCIPLE_1_NAME] → I. Simplicidade
  - [PRINCIPLE_2_NAME] → II. Separação de Responsabilidades (Backend × Frontend)
  - [PRINCIPLE_3_NAME] → III. Arquitetura em Camadas no Backend
  - [PRINCIPLE_4_NAME] → IV. Código Limpo
  - [PRINCIPLE_5_NAME] → V. Validação de Entrada

Added sections:
  - Princípios VI a X (API REST, Persistência Relacional com JPA, Testabilidade,
    Interface Objetiva, Desenvolvimento Incremental)
  - Restrições do Projeto (substitui [SECTION_2_NAME])
  - Fluxo de Desenvolvimento e Portões de Qualidade (substitui [SECTION_3_NAME])

Removed sections: nenhuma

Dependent templates (lidos em tempo de execução, não modificados por este comando):
  - .specify/templates/plan-template.md — "Constitution Check" deve verificar os princípios I–X
  - .specify/templates/spec-template.md — escopo limitado ao especificado (Princípio X)
  - .specify/templates/tasks-template.md — tarefas de teste para regras de negócio (Princípio VIII)

Follow-up TODOs: nenhum
-->

# TaskFlow Constitution

TaskFlow é uma aplicação Web para gerenciamento simples de tarefas. Esta Constituição é a
referência obrigatória para todas as decisões de arquitetura, implementação e testes do projeto.

## Core Principles

### I. Simplicidade

- A solução MUST priorizar simplicidade arquitetural e facilidade de compreensão.
- Abstrações, padrões de projeto, camadas ou bibliotecas adicionais MUST NOT ser introduzidos
  sem uma necessidade concreta presente na especificação aprovada.
- Entre duas soluções que atendem ao requisito, MUST ser escolhida a mais simples.
- Qualquer complexidade adicional MUST ser justificada por escrito no plano da funcionalidade
  (seção de rastreamento de complexidade).

**Rationale**: um projeto pequeno e compreensível é mais fácil de manter, revisar e testar;
complexidade especulativa gera custo sem benefício.

### II. Separação de Responsabilidades (Backend × Frontend)

- Backend e frontend MUST ser aplicações independentes, em diretórios separados, cada uma com
  seu próprio processo de build e execução.
- A comunicação entre elas MUST ocorrer exclusivamente por API REST com payloads JSON.
- O frontend MUST NOT acessar o banco de dados diretamente nem conter regras de negócio que
  substituam as do backend.
- O backend MUST NOT renderizar a interface do usuário.

**Rationale**: o contrato REST explícito permite evoluir, testar e executar cada lado de forma
isolada.

### III. Arquitetura em Camadas no Backend

- O backend MUST separar as camadas **Controller**, **Service** e **Repository**:
  - **Controller**: recebe requisições HTTP, aciona a validação, delega ao Service e traduz o
    resultado em resposta HTTP. MUST NOT conter regras de negócio nem acessar o Repository.
  - **Service**: concentra as regras de negócio. MUST NOT depender de tipos HTTP.
  - **Repository**: único responsável pelo acesso a dados, via JPA.
- As dependências MUST fluir em um único sentido: Controller → Service → Repository.
- Entidades JPA MUST NOT ser expostas diretamente na API; MUST ser usados DTOs de
  requisição/resposta.

**Rationale**: camadas com responsabilidades claras isolam regras de negócio, facilitam testes
unitários e reduzem acoplamento.

### IV. Código Limpo

- Nomes de classes, métodos e variáveis MUST ser claros e expressar intenção.
- Métodos MUST ser pequenos e fazer uma única coisa.
- Cada classe MUST ter uma responsabilidade bem definida.
- Duplicação de lógica MUST ser evitada; código repetido MUST ser extraído quando a repetição
  for real (não especulativa).
- Código morto, comentado ou não utilizado MUST NOT ser mantido.

**Rationale**: legibilidade é o principal fator de manutenibilidade em um projeto de pequeno
porte.

### V. Validação de Entrada

- Todos os dados recebidos pela API (corpo, parâmetros de caminho e de consulta) MUST ser
  validados antes de chegar às regras de negócio.
- A validação declarativa (Bean Validation) SHOULD ser usada nos DTOs; regras que dependem de
  estado MUST ser validadas no Service.
- Dados inválidos MUST resultar em resposta `400 Bad Request` com corpo de erro padronizado,
  indicando os campos e mensagens de erro.
- O frontend SHOULD validar formulários para melhorar a experiência, mas isso MUST NOT
  substituir a validação no backend.

**Rationale**: o backend é a fonte de verdade; validar na entrada evita dados inconsistentes e
erros difíceis de diagnosticar.

### VI. API REST

- Os métodos HTTP MUST ser usados conforme sua semântica: `GET` (consulta), `POST` (criação),
  `PUT`/`PATCH` (atualização), `DELETE` (remoção).
- Os recursos MUST ser nomeados com substantivos no plural (ex.: `/api/tasks`).
- Os códigos de status MUST refletir o resultado: `200 OK`, `201 Created`, `204 No Content`,
  `400 Bad Request`, `404 Not Found`, `409 Conflict` quando aplicável e `500` apenas para
  falhas inesperadas.
- Erros MUST ser tratados de forma centralizada e retornar um formato de corpo consistente.

**Rationale**: seguir as convenções REST torna a API previsível para o frontend e para testes.

### VII. Persistência Relacional com JPA

- Os dados MUST ser persistidos em banco de dados relacional.
- O acesso a dados MUST ser feito via JPA, através da camada Repository.
- SQL nativo MUST NOT ser usado, salvo quando JPA/JPQL não atender e a exceção estiver
  justificada no plano.
- O banco escolhido SHOULD permitir execução local sem instalação manual de servidor
  (ex.: banco embarcado ou em arquivo), em conformidade com as Restrições do Projeto.

**Rationale**: JPA sobre banco relacional é uma solução padrão, bem documentada e suficiente
para o domínio de tarefas.

### VIII. Testabilidade

- As principais regras de negócio MUST ter testes automatizados (testes unitários da camada
  Service).
- As principais funcionalidades da API MUST ter testes automatizados cobrindo cenários de
  sucesso e de erro (incluindo validação e códigos de status).
- Os testes MUST ser executáveis com um único comando por aplicação e MUST passar antes de uma
  funcionalidade ser considerada concluída.
- Testes MUST NOT depender de serviços externos nem de configuração manual.

**Rationale**: testes automatizados garantem que as regras continuem corretas à medida que o
projeto evolui de forma incremental.

### IX. Interface Objetiva

- O frontend MUST ser simples, responsivo (utilizável em desktop e em dispositivos móveis) e
  intuitivo.
- Cada tela MUST focar nas ações previstas na especificação, sem elementos decorativos ou
  funcionalidades extras.
- O usuário MUST receber retorno visível para ações (sucesso, erro de validação, carregamento).

**Rationale**: uma interface objetiva reduz a curva de aprendizado e o esforço de
implementação.

### X. Desenvolvimento Incremental

- Somente funcionalidades previstas nas especificações aprovadas MUST ser implementadas.
- Cada incremento MUST ser funcional, testado e executável de ponta a ponta.
- Ideias fora do escopo MUST ser registradas para especificação futura, e não implementadas.

**Rationale**: entregar apenas o que foi aprovado mantém o escopo sob controle e evita
retrabalho.

## Restrições do Projeto

- Autenticação e autorização MUST NOT ser implementadas.
- Microsserviços MUST NOT ser utilizados: o backend é uma única aplicação.
- Docker (ou qualquer conteinerização) MUST NOT ser utilizado.
- Funcionalidades não especificadas MUST NOT ser implementadas.
- A implementação MUST poder ser executada localmente com poucos comandos: cada aplicação
  (backend e frontend) SHOULD iniciar com no máximo um comando de instalação e um de execução,
  documentados no README.

## Fluxo de Desenvolvimento e Portões de Qualidade

- Toda funcionalidade MUST seguir o fluxo: especificação aprovada → plano → tarefas →
  implementação.
- Todo plano MUST conter uma verificação explícita de conformidade com esta Constituição
  ("Constitution Check") antes do design e após ele.
- Uma funcionalidade só é considerada concluída quando:
  1. atende aos critérios de aceitação da especificação;
  2. respeita a separação Controller/Service/Repository;
  3. valida todas as entradas da API;
  4. possui testes automatizados das regras e endpoints principais, todos passando;
  5. executa localmente conforme as instruções do README.
- Revisões de código MUST verificar a conformidade com os princípios e restrições desta
  Constituição.

## Governance

- Esta Constituição prevalece sobre quaisquer outras práticas, preferências ou convenções do
  projeto. Em caso de conflito, ela deve ser seguida.
- Emendas MUST ser documentadas neste arquivo, com justificativa, e aprovadas antes de
  produzirem efeito. Emendas que afetem código existente MUST incluir plano de adequação.
- Versionamento semântico:
  - **MAJOR**: remoção ou redefinição incompatível de princípios ou restrições;
  - **MINOR**: adição de princípio/seção ou ampliação material de orientação;
  - **PATCH**: esclarecimentos, ajustes de redação e correções sem efeito semântico.
- Toda especificação, plano, lista de tarefas e revisão MUST verificar conformidade com esta
  Constituição; desvios MUST ser justificados por escrito ou corrigidos.

**Version**: 1.0.0 | **Ratified**: 2026-12-15 | **Last Amended**: 2026-12-15
