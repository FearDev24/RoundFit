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

