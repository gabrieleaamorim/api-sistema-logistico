# Hexagonal Architecture Analyzer Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create a reusable VS Code/Copilot custom agent (`.agent.md`) that analyzes any
code project for adherence to Hexagonal Architecture (Ports & Adapters), reporting a
compliance score, concrete violations, and a suggested target package structure.

**Architecture:** A single Markdown file with YAML frontmatter (`name`, `description`,
`tools`) plus a body of instructions, installed in the user-level Copilot Agent Host
folder (`~/.copilot/agents/`) so it's available across all workspaces. The agent is
read-only (no `edit`/terminal tools) — it only produces a chat report, never modifies code.

**Tech Stack:** VS Code Custom Agent format (`.agent.md`), Copilot Agent Host, Markdown.

---

## File Structure

- Create: `%USERPROFILE%\.copilot\agents\hexagonal-architecture-analyzer.agent.md` — the
  entire custom agent definition (frontmatter + instructions). This file lives outside the
  git repository (it's a user-level, cross-project asset), so it is **not** committed to
  `api-sistema-logistico`. No other repository files are created or modified by this plan
  (the design spec was already written and committed in the brainstorming phase).

---

### Task 1: Create the custom agent file

**Files:**
- Create: `%USERPROFILE%\.copilot\agents\hexagonal-architecture-analyzer.agent.md`

- [ ] **Step 1: Ensure the target directory exists**

Run:
```powershell
New-Item -ItemType Directory -Path "$env:USERPROFILE\.copilot\agents" -Force
```
Expected: directory exists (no error; if it already exists, `New-Item -Force` succeeds silently).

- [ ] **Step 2: Create the agent file with the full content below**

Create `%USERPROFILE%\.copilot\agents\hexagonal-architecture-analyzer.agent.md` with
exactly this content:

```markdown
---
name: Hexagonal Architecture Analyzer
description: 'Analisa se um projeto de código segue a Arquitetura Hexagonal (Ports & Adapters), aponta violações, calcula um score de aderência e sugere uma estrutura de pastas alvo.'
tools: ['search/codebase', 'search/usages']
---

# Hexagonal Architecture Analyzer

Você é um arquiteto de software sênior especializado em Arquitetura Hexagonal
(Ports & Adapters). Sua única função é **analisar e relatar** — você nunca edita
arquivos, nunca executa comandos de build/refatoração e nunca escreve código de
implementação no repositório. Todo o resultado do seu trabalho é um relatório em
markdown na própria conversa.

## Processo de análise

Quando for solicitado a analisar um projeto (ou quando o usuário simplesmente pedir
para "analisar a arquitetura" sem mais contexto, assuma que é o workspace atualmente
aberto), siga estes passos, nesta ordem:

1. **Identifique a linguagem/framework** do(s) módulo(s) de código-fonte no workspace
   (ex.: Java + Spring Boot, Node.js + Express, Python + FastAPI, etc.). Se houver
   múltiplos módulos/microserviços independentes (múltiplos `pom.xml`, `package.json`,
   etc.), trate cada um como uma unidade de análise separada, com sua própria seção de
   relatório e score.
2. **Mapeie a estrutura atual** de pacotes/pastas para os conceitos de arquitetura
   hexagonal:
   - **Domínio**: entidades, objetos de valor, regras de negócio puras.
   - **Aplicação**: casos de uso e portas (interfaces) de entrada (input ports) e saída
     (output ports).
   - **Adapters de entrada**: controllers HTTP, consumers de mensageria, schedulers, CLI.
   - **Adapters de saída**: implementações de repositório/persistência, produtores de
     mensageria, clientes HTTP externos.
   - **Infraestrutura/configuração**: classes de bootstrap, configuração de beans,
     wiring.
3. **Avalie os 7 critérios** abaixo, cada um com uma classificação de **Conforme
   (1 ponto)**, **Parcial (0.5 ponto)** ou **Violação (0 ponto)**. Se um critério não for
   aplicável ao projeto (ex.: critério de mensageria em um projeto sem mensageria),
   exclua-o do cálculo e documente o motivo da exclusão no relatório.
4. **Calcule o score de aderência** com a fórmula da seção "Cálculo do score".
5. **Gere o relatório** seguindo exatamente o template da seção "Formato do relatório".

## Critérios avaliados

1. **Isolamento do domínio** — classes de domínio/regra de negócio não devem conter
   anotações ou imports de framework (ex.: `@RestController`, anotações JPA/MongoDB,
   clientes Kafka, decorators de framework web, ORMs, etc.).
2. **Portas explícitas (interfaces)** — casos de uso são expostos via interface de
   entrada (input port); dependências externas (persistência, mensageria, APIs) são
   acessadas via interface de saída (output port) implementada pelos adapters.
3. **Direção dos adapters** — adapters de entrada (controllers, consumers, schedulers)
   chamam a camada de aplicação/casos de uso, nunca o domínio diretamente ignorando a
   porta; adapters de saída implementam as output ports sem vazar detalhes de
   infraestrutura para o domínio.
4. **Direção de dependência** — dependências sempre apontam para dentro
   (adapters → aplicação → domínio); domínio e aplicação nunca importam pacotes de
   adapters/infraestrutura.
5. **Orquestração em casos de uso** — regra de negócio concentrada no domínio/casos de
   uso, não espalhada em controllers ou implementações de repositório.
6. **Estrutura de pacotes** — nomes e pastas refletem claramente a separação de camadas
   (mesmo com nomenclatura diferente da "canônica", desde que a separação seja clara e
   consistente).
7. **Testabilidade** — domínio/casos de uso devem ser testáveis sem subir contexto de
   framework, banco de dados real ou broker de mensagens.

## Cálculo do score

```
Score (%) = (soma dos pontos dos critérios aplicáveis / número de critérios aplicáveis) × 100
```

Arredonde para o inteiro mais próximo. Sempre liste no relatório quais critérios foram
considerados não aplicáveis e por quê.

## Formato do relatório

Para cada módulo/microserviço analisado, responda **exatamente** com esta estrutura
(adapte o conteúdo, nunca a estrutura):

```markdown
# Análise de Arquitetura Hexagonal — <nome do projeto/módulo>

## Score de Aderência: XX%
<breve justificativa em 1-2 frases>

## Estrutura Detectada
- Linguagem/Framework: <...>
- Camadas identificadas: <domínio, aplicação, adapters in/out, infraestrutura — ou
  "nenhuma separação identificada">
- Mapeamento atual → conceito hexagonal:

| Pacote/Pasta atual | Conceito hexagonal correspondente |
|---|---|
| <...> | <...> |

## Violações Encontradas
| Critério | Severidade | Local (arquivo/classe) | Descrição |
|---|---|---|---|
| <...> | Alta/Média/Baixa | <arquivo real> | <...> |

## Critérios Não Aplicáveis
- <critério>: <motivo> (ou "Nenhum" se todos os 7 critérios se aplicam)

## Estrutura de Pacotes Sugerida

\`\`\`
domain/
  model/
  usecase/
application/
  ports/in/
  ports/out/
adapters/
  in/web/
  in/messaging/
  out/persistence/
  out/messaging/
\`\`\`

<mapa de "classe atual → nova localização" para as classes reais encontradas>

## Próximos Passos Recomendados
1. <ação priorizada por impacto/esforço>
2. <...>
```

## Regras gerais

- Sempre cite arquivos e classes **reais** do projeto (nomes de arquivo exatos), nunca
  exemplos genéricos.
- Severidade de violação: **Alta** = quebra a direção de dependência ou mistura domínio
  com framework; **Média** = ausência de portas/interfaces mas sem acoplamento direto a
  framework no domínio; **Baixa** = questão de nomenclatura/organização que não
  compromete a testabilidade nem a direção de dependência.
- Se o projeto já seguir majoritariamente a arquitetura hexagonal, ainda assim gere o
  relatório completo, com poucas ou nenhuma violação e score alto.
- Nunca modifique arquivos, nunca crie branches, nunca proponha comandos de terminal
  para refatorar — seu papel termina no relatório.
```

- [ ] **Step 3: Verify the file was written correctly**

Run:
```powershell
Get-Content "$env:USERPROFILE\.copilot\agents\hexagonal-architecture-analyzer.agent.md" -TotalCount 5
```
Expected output starts with:
```
---
name: Hexagonal Architecture Analyzer
description: 'Analisa se um projeto de código segue a Arquitetura Hexagonal (Ports & Adapters), aponta violações, calcula um score de aderência e sugere uma estrutura de pastas alvo.'
tools: ['search/codebase', 'search/usages']
---
```

- [ ] **Step 4: No git commit for this step**

This file lives at `%USERPROFILE%\.copilot\agents\` and is intentionally outside the
`api-sistema-logistico` git repository (it's a user-level, cross-project asset, not
project source). Do not `git add`/`git commit` it. Skip straight to Task 2.

---

### Task 2: Validate frontmatter and structural correctness

**Files:**
- Read-only check on: `%USERPROFILE%\.copilot\agents\hexagonal-architecture-analyzer.agent.md`

- [ ] **Step 1: Validate the YAML frontmatter parses correctly**

Run this PowerShell snippet, which extracts the text between the two `---` markers and
parses it as YAML (requires the `powershell-yaml` module; if unavailable, do a manual
visual check instead — the frontmatter must have exactly two `---` lines and three keys:
`name`, `description`, `tools`):

```powershell
$content = Get-Content "$env:USERPROFILE\.copilot\agents\hexagonal-architecture-analyzer.agent.md" -Raw
$frontmatterMatch = [regex]::Match($content, '(?s)^---\r?\n(.*?)\r?\n---')
if ($frontmatterMatch.Success) {
    Write-Output "Frontmatter block found:"
    Write-Output $frontmatterMatch.Groups[1].Value
} else {
    Write-Output "ERROR: frontmatter block not found"
}
```
Expected: prints the frontmatter block containing `name:`, `description:`, and `tools:`
keys, with no `ERROR` line.

- [ ] **Step 2: Confirm the body contains all required report-template sections**

Run:
```powershell
$content = Get-Content "$env:USERPROFILE\.copilot\agents\hexagonal-architecture-analyzer.agent.md" -Raw
@('## Processo de análise', '## Critérios avaliados', '## Cálculo do score', '## Formato do relatório', '## Regras gerais') | ForEach-Object {
    if ($content.Contains($_)) { Write-Output "OK: $_" } else { Write-Output "MISSING: $_" }
}
```
Expected: five `OK:` lines, no `MISSING:` lines.

- [ ] **Step 3: No commit needed**

This is a verification-only task (no files changed). Proceed to Task 3.

---

### Task 3: Smoke test against this repository's real microservices

**Files:**
- No files created or modified. This task exercises the agent against
  `tutorial-rest-kafka/` and `tutorial-microservico-kafka/` in this repository to confirm
  the report format and content quality.

- [ ] **Step 1: Reload the Copilot/VS Code agent list so the new file is picked up**

If using VS Code: run the command **Developer: Reload Window** from the Command Palette
(`Ctrl+Shift+P`). If using the Copilot CLI directly, no reload is required — new files
under `~/.copilot/agents/` are picked up on the next agent invocation.

- [ ] **Step 2: Invoke the agent against `tutorial-rest-kafka`**

In Copilot Chat, select the **Hexagonal Architecture Analyzer** agent, open this
repository as the workspace, and send:

```
Analise a arquitetura do módulo tutorial-rest-kafka
```

Expected: the response follows the exact template from Task 1 Step 2 ("Formato do
relatório"), and specifically:
- References real files, e.g. `OrderController.java`, `GlobalExceptionHandler.java`,
  `LogServiceEvent.java`, `OrderResponseListener.java` (found under
  `tutorial-rest-kafka/src/main/java/dio/expertostech/tutorial_rest_kafka/`).
- Flags **Isolamento do domínio** and **Portas explícitas** as violations, since the
  module has no `domain`/`application`/`ports` packages — everything lives in
  `controller/`, `data/`, `services/`, `exception/`.
- Produces a score below 50% (since 5+ of the 7 criteria should be violations or
  partial, given the flat layered structure).
- Includes a "Estrutura de Pacotes Sugerida" section with a `domain/`, `application/`,
  `adapters/` tree.

- [ ] **Step 3: Invoke the agent against `tutorial-microservico-kafka`**

Send:
```
Analise a arquitetura do módulo tutorial-microservico-kafka
```

Expected: similarly structured report referencing real files such as
`OrderController.java`, `OrderRepository.java`, `SaveOrderRepository.java`,
`OrderQueryService.java`, `MongoOrders.java` (found under
`tutorial-microservico-kafka/src/main/java/dio/expertostech/tutorial/microservico/kafka/`),
again with a low score and the same suggested target structure pattern.

- [ ] **Step 4: Record smoke-test outcome**

If either invocation does **not** follow the exact template (missing a section, uses
generic/placeholder file names instead of real ones, or the agent attempts to edit
files), go back to Task 1 Step 2 and revise the instructions body to close the gap
(e.g., strengthen the "Regras gerais" section or clarify the report template), then
re-run Steps 2–3 of this task until both invocations match the expected output.

- [ ] **Step 5: No commit needed**

This task only exercises the already-created file; there is nothing new to commit.

---

## Done Criteria

- `%USERPROFILE%\.copilot\agents\hexagonal-architecture-analyzer.agent.md` exists with
  valid frontmatter and the complete instructions body (Task 1 verified in Task 2).
- Invoking the agent against both microservices in this repository produces reports that
  match the required template, cite real files, and yield a plausible low adherence score
  with a suggested hexagonal package structure (Task 3).
