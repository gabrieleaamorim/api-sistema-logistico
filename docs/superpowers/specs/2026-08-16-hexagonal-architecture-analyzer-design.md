# Hexagonal Architecture Analyzer — Design

## Objetivo

Criar um agente customizado do GitHub Copilot Chat (VS Code Custom Chat Mode) que analisa
um projeto de código e avalia sua aderência à Arquitetura Hexagonal (Ports & Adapters),
apontando violações, calculando um score de aderência e sugerindo uma estrutura de
pacotes/pastas alvo para guiar a refatoração.

## Contexto

Este repositório (`api-sistema-logistico`) contém dois microserviços Spring Boot
(`tutorial-rest-kafka` e `tutorial-microservico-kafka`) organizados em camadas simples
(`controller`, `services`, `data`, `repository`), sem separação explícita entre domínio,
casos de uso e adapters. Esse cenário foi o gatilho para a criação do agente, mas o agente
deve ser genérico o suficiente para analisar qualquer projeto (não apenas os módulos deste
repositório).

## Formato e distribuição

- **Tipo**: Custom Agent do VS Code (`*.agent.md`), com front-matter YAML
  (`name`, `description`, `tools`, opcionalmente `model`) seguido do corpo de instruções em
  markdown. (Nota: este é o sucessor do antigo "Custom Chat Mode"/`.chatmode.md`, que foi
  renomeado pela documentação do VS Code.)
- **Nome do arquivo**: `hexagonal-architecture-analyzer.agent.md`
- **Local de instalação**: `~/.copilot/agents/` (no Windows,
  `%USERPROFILE%\.copilot\agents\`). Este ambiente roda o Copilot Agent Host, que lê
  agentes de usuário exclusivamente dessa pasta (não da pasta de perfil do VS Code) — por
  isso é o local correto para o agente ficar disponível em qualquer workspace.
- **Ativação**: usuário seleciona "Hexagonal Architecture Analyzer" no seletor de agentes
  do Copilot Chat e pede a análise do projeto/pasta atualmente aberto.
- **Ferramentas permitidas**: `tools: ['search/codebase', 'search/usages']` — apenas
  leitura/exploração (busca semântica no código, localização de referências). O agente
  **não edita arquivos** nem executa comandos de build/refatoração — isso é reforçado tanto
  pela lista de ferramentas quanto por instruções explícitas no corpo do arquivo, já que
  ferramentas não disponíveis num host são simplesmente ignoradas.

## Metodologia de análise

O agente mapeia a estrutura do projeto para os conceitos de domínio, aplicação (casos de
uso/portas) e adapters (entrada e saída), então avalia 7 critérios. Cada critério aplicável
recebe uma classificação:

- **Conforme** (1 ponto)
- **Parcial** (0.5 ponto)
- **Violação** (0 ponto)

Critérios não aplicáveis ao projeto analisado (ex.: critério de mensageria em um projeto
sem mensageria) são excluídos do denominador do score.

### Critérios avaliados

1. **Isolamento do domínio** — classes de domínio/regra de negócio não devem conter
   anotações ou imports de framework (ex.: `@RestController`, anotações JPA/MongoDB,
   clientes Kafka, etc.).
2. **Portas explícitas (interfaces)** — casos de uso expostos via interface de entrada
   (input port); dependências externas (persistência, mensageria, APIs) acessadas via
   interface de saída (output port) implementada pelos adapters.
3. **Direção dos adapters** — adapters de entrada (controllers, consumers, schedulers)
   chamam a camada de aplicação/casos de uso (não o domínio diretamente, ignorando a
   porta); adapters de saída implementam as output ports sem vazar detalhes de
   infraestrutura para o domínio.
4. **Direção de dependência** — dependências sempre apontam para dentro
   (adapters → aplicação → domínio); domínio e aplicação nunca importam pacotes de
   adapters/infraestrutura.
5. **Orquestração em casos de uso** — regra de negócio concentrada no domínio/casos de
   uso, não espalhada em controllers ou implementações de repositório.
6. **Estrutura de pacotes** — nomes e pastas refletem claramente a separação de camadas
   (mesmo com nomenclatura diferente da "canônica", desde que a separação seja clara).
7. **Testabilidade** — domínio/casos de uso devem ser testáveis sem subir contexto de
   framework, banco de dados real ou broker de mensagens.

### Cálculo do score

```
Score (%) = (soma dos pontos dos critérios aplicáveis / número de critérios aplicáveis) × 100
```

Arredondado para o inteiro mais próximo. O agente deve documentar no relatório qual
critério foi excluído por não aplicabilidade e por quê.

## Formato do relatório (saída no chat)

O agente sempre segue esta estrutura de resposta:

```markdown
# Análise de Arquitetura Hexagonal — <nome do projeto/módulo>

## Score de Aderência: XX%
(breve justificativa em 1-2 frases)

## Estrutura Detectada
- Linguagem/Framework identificado
- Camadas identificadas (domínio, aplicação, adapters in/out, infraestrutura)
- Tabela de mapeamento: pacote/pasta atual → conceito hexagonal correspondente

## Violações Encontradas
| Critério | Severidade | Local (arquivo/classe) | Descrição |
|---|---|---|---|
| ... | Alta/Média/Baixa | ... | ... |

## Estrutura de Pacotes Sugerida
(árvore de pastas alvo: domain/, application/ports/in, application/ports/out,
application/usecase, adapters/in/..., adapters/out/..., com exemplos de para onde
cada classe atual deveria migrar)

## Próximos Passos Recomendados
1. ... (lista priorizada por impacto/esforço)
```

O agente analisa o(s) módulo(s) de código-fonte encontrados no workspace atualmente
aberto (se houver múltiplos módulos/microserviços, cada um recebe sua própria seção de
análise e score).

## Fora de escopo

- Edição automática de código ou execução de refatoração.
- Integração com CI/CD ou GitHub Actions (pode ser um projeto futuro separado).
- Suporte a linguagens além das que o Copilot já entende nativamente (o agente não usa
  parsers customizados, apenas leitura e raciocínio sobre o código-fonte).

## Critério de aceite

- Arquivo `hexagonal-architecture-analyzer.agent.md` criado em `~/.copilot/agents/`.
- Ao selecionar o agente no Copilot Chat e pedir a análise dos microserviços deste
  repositório, o agente produz um relatório seguindo exatamente a estrutura acima, com
  score, violações concretas (referenciando os arquivos reais como `OrderController.java`,
  `SaveOrderRepository.java`, etc.) e sugestão de estrutura de pastas.
