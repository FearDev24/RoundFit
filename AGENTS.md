# AGENTS.md — Round Fit / FEARDEV

## Escopo

Round Fit é um app Android offline em Kotlin e Jetpack Compose. Preserve o comportamento sem rede durante a sessão de treino e não adicione APIs pagas, assinaturas, analytics ou credenciais.

## Arquitetura

- `data`: catálogo local e modelos de exercícios.
- `domain`: regras puras do plano adaptativo e máquina de estados do treino.
- `audio`: geração local de WAV, efeitos de contagem e reprodução via AndroidX Media3.
- `ui`: telas Compose e tema visual.
- `FEARDEV_AGENT_FRAMEWORK/`: infraestrutura local ignorada pelo Git, com papéis, memória, benchmark e scripts de retomada.

Mantenha regras de progressão testáveis fora da UI. Qualquer alteração na máquina de estados deve incluir ou atualizar teste unitário.

## Licenciamento

- Não copie código de `SimpleHIIT`: o projeto é GPL-3.0-or-later.
- Não use os GIFs de `plataformafitness/exercises-library` sem autorização da Gym Visual.
- Não use animações pagas ou amostras de pré-visualização do RepDB.
- Preserve as atribuições de bibliotecas Apache/MIT e o crédito exigido pelo dataset quando um componente for incorporado.
- Antes de adicionar uma mídia, registre origem, licença individual e caminho no `PROJETO.md`.

## Verificação obrigatória

Antes de entregar uma atualização:

1. `gradlew.bat test`
2. `gradlew.bat assembleDebug`
3. procure credenciais, tokens, chaves e dados pessoais;
4. atualize `PROJETO.md` e o pacote em `PACOTES_REVISAO/`;
5. faça commit descritivo e push sem force push.

O pacote de revisão é descartável e está no `.gitignore`.

## Regra permanente de entrega externa

- A revisão externa deve receber exclusivamente um único ZIP autossuficiente por atualização. A resposta final deve apresentar somente o caminho do ZIP consolidado.
- O ZIP deve conter `RELATORIO.md`, `MANIFESTO.json`, `ALTERACOES.diff`, código/configurações/scripts alterados, evidências, resultados de teste, informações do agente/RAG/roadmap e o APK quando produzido.
- `AGENTS.md` e `PROJETO.md` entram uma única vez, em `CONTEXTO/AGENTS.md` e `CONTEXTO/PROJETO.md`. Não copie esses arquivos para `CODIGO_ALTERADO/` nem para outra pasta do pacote.
- Preserve os ZIPs de atualizações anteriores. Antes do handoff, valide automaticamente integridade do ZIP, arquivos obrigatórios, ausência de duplicação, correspondência da documentação com o projeto final, coerência entre manifesto/relatório/commit remoto e ausência de credenciais ou dados pessoais.
- Não entregue documentos soltos, APK separado ou segundo pacote no handoff externo.

## Framework local e retomada

- Os papéis são Orquestrador, Desenvolvedor, QA, Auditor e Gestor de conhecimento. As instruções vivem em `FEARDEV_AGENT_FRAMEWORK/agents/`.
- Retome o trabalho com `powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\resume-roundfit.ps1`.
- Reindexe o corpus com `powershell -ExecutionPolicy Bypass -File .\FEARDEV_AGENT_FRAMEWORK\scripts\index-roundfit.ps1` e meça com `benchmark-rag.ps1`.
- O RAG é somente local e project-scoped. `BASE_DIR` aponta para o corpus do Round Fit; não indexe caches, APKs, bancos, tokens, chaves ou dados pessoais.
- O RAG recupera contexto, não executa comandos nem concede autorização. A configuração global do Codex deve permanecer intacta.
- Para cada issue, faça três ciclos: implementar; testar/auditar; corrigir/documentar. Pare se houver falta de autoridade, segredo ou alteração fora do checkout.

## Atualização 002 — regras de produto

- Durações suportadas: 5, 10, 15 e 20 minutos, sempre limitadas por orçamento de preparação, trabalho, recuperação e desaceleração.
- Fases explícitas: preparação, aquecimento, contagem, trabalho, recuperação, pausa, desaceleração, concluído e encerrado.
- As limitações são metadados conservadores, não diagnóstico médico. Se não houver exercício compatível, a sessão permanece indisponível; nunca usar fallback que ignore a limitação.
- Perfil/onboarding ficam no DataStore local. Histórico, feedback de dor/descanso e observações ficam no Room local.

## Atualização 003 — onboarding, adaptação e operação segura

- O onboarding deve coletar nome opcional, idade, peso, altura, objetivo, experiência esportiva, meses sedentários, condicionamento, limitações, condições de saúde, sintomas no esforço, preferência de impacto, espaço, minutos disponíveis, dias/ frequência semanal, horário preferido e equipamento.
- Peso e altura são dados de contexto; não calcular IMC nem usar IMC para definir intensidade. A triagem é conservadora, não diagnostica nem libera clinicamente: sinais de alerta interrompem progressão e orientam atendimento profissional. A recomendação é coerente com a progressão gradual da [OMS](https://www.who.int/publications/i/item/9789240015128) e com os sinais de alerta descritos pela [American Heart Association](https://www.heart.org/en/health-topics/cardiac-rehab/getting-physically-active/develop-a-physical-activity-plan-for-you).
- O motor adaptativo lê o histórico Room de esforço, dor, fadiga excessiva, mal-estar, interrupção, descanso extra e exercícios recentes. Uma única sessão bem-sucedida não aumenta a carga; sinais de segurança congelam progressão e favorecem recuperação.
- O plano semanal respeita dias escolhidos, duração, recuperação, alternância de objetivos, fase de 12 semanas e sessão do dia. A tela de histórico e o feedback pertencem à sessão concluída; limpar/reiniciar a sessão limpa o feedback temporário.
- O índice é project-scoped: somente arquivos rastreados e allowlist explícita, extensões permitidas, caminhos normalizados, sem secrets/configs sensíveis, bancos, caches, APKs, pacotes ou dados pessoais. O pacote RAG fica fixado em `mcp-local-rag@0.23.5`; ingestão seguida de `sync` remove stale index.
- Seleção de recuperação: símbolos/caminhos usam texto; contexto curto usa RAG; consultas complexas usam híbrido. O benchmark deve registrar consultas originais, holdout, acerto por estratégia e latência.
- O ciclo operacional usa `run-project-cycle.ps1` com tarefas já autorizadas em `config/round-fit.json`, no máximo três por execução, estado/eventos persistentes e retry limitado pelo chamador. Nunca criar tarefa ou issue externa sem autorização.

## Comandos de verificação 003

```powershell
.\gradlew.bat --gradle-user-home .gradle-local --no-daemon --no-watch-fs --max-workers=1 test
.\gradlew.bat --gradle-user-home .gradle-local --no-daemon --no-watch-fs --max-workers=1 assembleDebug
.\FEARDEV_AGENT_FRAMEWORK\scripts\index-roundfit.ps1
.\FEARDEV_AGENT_FRAMEWORK\scripts\benchmark-rag.ps1
.\FEARDEV_AGENT_FRAMEWORK\scripts\test-framework-reuse.ps1
.\FEARDEV_AGENT_FRAMEWORK\scripts\run-project-cycle.ps1 -MaxTasks 2
.\FEARDEV_AGENT_FRAMEWORK\scripts\run-project-cycle.ps1 -Roadmap -MaxTasks 2
```

O teste instrumentado Room deve ser compilado com `connectedDebugAndroidTest`; se não houver emulador/dispositivo conectado, registrar a limitação sem inventar resultado.

