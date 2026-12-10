# Round Fit — projeto e auditoria de dependências

## Atualização 002 — framework FEARDEV e motor seguro

**Data:** 2026-12-10 · **Status:** implementada e validada localmente · **Pacote:** `PACOTES_REVISAO/ATUALIZACAO_002.zip`

### Infraestrutura mínima escolhida

O piloto usa o Codex nativo como orquestrador e `mcp-local-rag` como único RAG instalado. O RAG roda localmente via Node/npx, usa LanceDB, busca semântica + lexical e um modelo local em cache. O `BASE_DIR` limita a indexação ao corpus do Round Fit. Papéis, memória por projeto, script de retomada e benchmark vivem em `FEARDEV_AGENT_FRAMEWORK/`; esse diretório e o MCP project-scoped não alteram a configuração global do Codex.

| Candidato auditado | Licença / encaixe observado | Decisão 002 |
|---|---|---|
| [openai/codex](https://github.com/openai/codex) | Apache-2.0; agente local de programação, compatível com Windows | Orquestrador nativo; não instalar outro wrapper |
| [obra/superpowers](https://github.com/obra/superpowers) | MIT; metodologia de skills, planos, worktrees e subagentes | Não instalado; sobreposição com o workflow local |
| [gsd-build/get-shit-done](https://github.com/gsd-build/get-shit-done) | MIT, mas o repositório indica migração para `open-gsd/gsd-core` e foco em outro host | Não instalar o repositório legado |
| [cocoindex-io/cocoindex-code](https://github.com/cocoindex-io/cocoindex-code) | Apache-2.0; busca AST/semântica, mas traz uma pilha Python/embeddings maior | Não adotado no piloto Windows mínimo |
| [shinpr/mcp-local-rag](https://github.com/shinpr/mcp-local-rag) | MIT; Node local, sem banco/daemon externo, LanceDB e limite `BASE_DIR` | Adotado; benchmark de 20 consultas executado |
| [giuseppeferretti/sqlite-rag-mcp](https://github.com/giuseppeferretti/sqlite-rag-mcp) | MIT; Python, SQLite/FTS5/sqlite-vec, baixa atividade observada | Não adotado; adiciona Python e instalação por clone |
| [hriprsd/RAGdoll](https://github.com/hriprsd/RAGdoll) | MIT; local/ONNX, mas Python 3.11 e instalação maior | Não adotado; redundante para este escopo |
| [ollama/ollama](https://github.com/ollama/ollama) | MIT; runtime local útil, mas exige modelos e mais RAM/disco | Não instalar agora; não necessário para o RAG escolhido |
| [asg017/sqlite-vec](https://github.com/asg017/sqlite-vec) | Apache-2.0/MIT; extensão C local, ainda pré-1.0 | Não instalar separadamente; o RAG já abstrai o armazenamento |
| [cli/cli](https://github.com/cli/cli) | MIT; automação GitHub para issues/PR | Não instalado; push Git existente é suficiente nesta atualização |

Nenhum serviço pago foi adicionado. A configuração global existente foi lida para preservar contexto e não foi modificada.

### Entregas funcionais

- Onboarding local: nome opcional, frequência semanal e equipamento; persistência em DataStore.
- Motor semanal adaptável por objetivo e frequência, mantendo duração escolhida.
- Feedback pós-sessão: dor/desconforto, descanso extra e observações; histórico em Room.
- Duração corrigida para 5/10/15/20 minutos com orçamento explícito e seleção que cabe no total.
- Fases explícitas: preparação, aquecimento, contagem, trabalho, recuperação, pausa, desaceleração, concluído e encerrado.
- Relógio monotônico para retomar corretamente após pausa/ciclo de vida.
- Limitações conservadoras por exercício; quando todas as opções conflitam, o plano é indisponível e não usa fallback incompatível.
- Configuração de perfil e objetivo na UI Compose, com áudio local e catálogo offline preservados.

### Benchmark local de recuperação

O corpus foi construído de 22 documentos de código/documentação, totalizando 442 chunks. Foram executadas 20 consultas naturais, comparando `mcp-local-rag` com baseline textual top-5.

- RAG encontrou pelo menos um arquivo esperado em **10/20** consultas.
- Baseline textual encontrou pelo menos um arquivo esperado em **16/20**.
- Latência média medida: **2.212,8 ms** para RAG e **21,7 ms** para baseline.
- O resultado mostra que o RAG está funcional e isolado, mas ainda não substitui busca textual para nomes exatos de arquivos; consultas multi-entidade e alguns símbolos Kotlin ficaram abaixo do baseline.
- Evidências regeneráveis: `FEARDEV_AGENT_FRAMEWORK/state/round-fit/benchmark-summary.md` e `benchmark-results.json` (não versionados).

### Persistência, segurança e limitações

DataStore e Room compilam, porém ainda faltam testes instrumentados de migração/banco e uma tela dedicada de histórico. O áudio é sintetizado localmente; não há sincronização de conta. As restrições são heurísticas conservadoras e não substituem avaliação profissional. O benchmark local não deve ser interpretado como avaliação geral do RAG fora deste corpus.

## Próximo task recomendado

Adicionar testes instrumentados para Room/DataStore e uma tela de histórico semanal; depois repetir o benchmark com consultas de símbolos e caminhos, antes de distribuir o APK.

**Atualização:** 001 · **Data da auditoria:** 2026-12-10 · **Status:** fundação funcional implementada

## Resumo técnico

O checkout começou vazio e o repositório oficial `https://github.com/FearDev24/RoundFit` estava sem commits. Esta atualização cria o primeiro app Android local, vincula o remote `origin` ao endereço oficial e mantém o produto offline-first.

O app contém um catálogo local com 64 exercícios e variações de peso corporal, instruções próprias em português brasileiro, um planejador por regras e uma máquina de estados de rounds. O plano considera prontidão atual, recuperação, esforço percebido e limitações de joelho, punho, coluna e impacto.

## Auditoria dos repositórios

| Repositório | Licença observada | Compatibilidade / uso | Decisão |
|---|---|---|---|
| [SimpleHIIT](https://github.com/shining-cat/SimpleHIIT) | GPL-3.0-or-later; imagens creditadas a PoseMyArt, com licença individual a confirmar | Android, Kotlin Multiplatform, arquitetura modular, timer e exercícios; offline possível | Somente referência funcional. Não copiar código GPL nem imagens sem auditoria individual. |
| [OpenHIIT](https://github.com/a-mabe/OpenHIIT) | MIT para o app | Flutter multiplataforma, timers customizados e cues áudio/visuais; sem API obrigatória | Referência de produto e transições; nenhum código incorporado. |
| [interval-timer-app](https://github.com/DokPlay/interval-timer-app) | MIT | Kotlin, Jetpack Compose, estados idle/running/paused/completed, cues e restauração | Referência de máquina de estados; nenhum código incorporado. |
| [free-exercise-db](https://github.com/yuhonas/free-exercise-db) | Unlicense / domínio público declarado | JSON local com 800+ exercícios e imagens; sem API obrigatória | Candidato principal. Round Fit usa catálogo próprio revisado e não redistribui imagens. |
| [exercise-dataset](https://github.com/RepDB/exercise-dataset) | Código MIT; dados/imagens sob RepDB Free Tier | Uso em app comercial permitido com atribuição; sem redistribuição como dataset | Não adotado no APK. Animações pagas e amostras de preview foram excluídas. |
| [lottie-android](https://github.com/airbnb/lottie-android) | Apache-2.0; arquivos de animação têm licenças próprias | Runtime Android maduro, compatível com Compose por integração de view; offline | Avaliado, mas não necessário neste incremento. |
| [rive-android](https://github.com/rive-app/rive-android) | Runtime MIT; cadeia de criação/exportação tem limitações de conta/plano | Runtime Android e arquivos `.riv`; editor/exportação gratuita não cobre todos os cenários de produção | Não adotado até comprovar cadeia integral gratuita. |
| [androidx/media](https://github.com/androidx/media) | Apache-2.0 | Media3/ExoPlayer para mídia local, sem API externa | Adotado para reproduzir o WAV local gerado pelo app. |

### Recursos gráficos e sonoros

Não foram incorporados GIFs, fotos, ilustrações, músicas ou efeitos sonoros de terceiros. O áudio é um WAV original sintetizado no dispositivo e os cues usam `AudioTrack`. O catálogo usa descrições próprias; a fonte pública serviu apenas como referência de nomes e cobertura.

### Dependências e custos ocultos

As dependências são bibliotecas gratuitas distribuídas pelo Google Maven/Maven Central. Não há chaves, endpoints pagos, assinatura, conta, analytics ou serviço em runtime. O build pode exigir acesso à rede apenas na primeira resolução das dependências Gradle; o uso do app é offline.

### Segurança e manutenção

- Perfil de prontidão/onboarding e histórico de treino ficam em DataStore/Room locais; nenhum dado pessoal é enviado.
- O motor de treino é determinístico e testado com JUnit.
- O pacote `PACOTES_REVISAO/` é ignorado pelo Git e não participa da execução.
- Próximo passo: testes de UI/instrumentação e tela de histórico antes de distribuição.

## Componentes adotados

| Componente | Versão | Origem | Licença |
|---|---:|---|---|
| Android Gradle Plugin | 8.13.2 | Google Maven | Apache-2.0 |
| Kotlin | 2.2.21 | Maven Central | Apache-2.0 |
| Jetpack Compose UI | 1.7.6 | Google Maven | Apache-2.0 |
| Material 3 | 1.3.1 | Google Maven | Apache-2.0 |
| AndroidX Activity | 1.9.3 | Google Maven | Apache-2.0 |
| AndroidX Lifecycle | 2.8.7 | Google Maven | Apache-2.0 |
| AndroidX DataStore Preferences | 1.1.1 | Google Maven | Apache-2.0 |
| AndroidX Room Runtime/KTX | 2.8.4 | Google Maven | Apache-2.0 |
| KSP | 2.2.21-2.0.4 | Maven Central | Apache-2.0 |
| AndroidX Media3 ExoPlayer/Common | 1.5.1 | Google Maven | Apache-2.0 |

## Evidência desta atualização

- Catálogo local: 64 exercícios.
- Testes unitários: `gradlew.bat test --rerun-tasks` passou em Debug e Release; 8 testes por variante (16 casos reportados), 0 falhas, 0 erros e 0 ignorados.
- Compilação: `gradlew.bat assembleDebug --rerun-tasks` passou; APK em `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `A6F6291C3220F67B1662EA31C569619260816E06649E76E32FA08E78CF63E7C9`.
- Segurança: varredura por credenciais, tokens, chaves privadas e dados pessoais não encontrou valores sensíveis no código.
- Commit de implementação enviado: `d4f5996c795405c3a1d4c59f0087460b7c380728` (`feat: bootstrap offline adaptive Round Fit trainer`).
- Push confirmado em `origin/master`, sem force push. A atualização documental final será registrada no pacote de revisão.

