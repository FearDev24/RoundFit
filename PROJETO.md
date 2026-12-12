# Round Fit — projeto e auditoria de dependências

## Atualização 006 — catálogo local pesquisável na tela Treinos

**Data:** 2026-12-12 · **Status:** implementação validada localmente · **Pacote:** `PACOTES_REVISAO/ATUALIZACAO_006.zip`

### Resultado entregue

- `RoundFitAppV2` agora expõe o catálogo local na área Treinos com campo `Buscar exercício`, filtrando por nome ou categoria sem rede.
- `filterCatalogExercises` normaliza caixa/espaços, consulta somente `ExerciseCatalog.all` e preserva a ordem determinística do catálogo.
- O catálogo mostra instruções e categoria, usa a largura disponível da tela em modo paisagem e apresenta o estado vazio `Nenhum exercício encontrado` quando não há correspondências.
- Os controles atuais de plano, demonstração, timer, pausa, reinício, pulo e feedback permanecem no mesmo fluxo; nenhuma biblioteca, mídia, credencial ou API externa foi adicionada.

### Verificação e limitações

- `gradlew.bat --gradle-user-home .gradle-local --no-daemon --no-watch-fs --max-workers=1 clean test`: **passou** após limpar somente o cache incremental gerado do KSP; Debug e Release concluíram sem falhas.
- `gradlew.bat --gradle-user-home .gradle-local --no-daemon --no-watch-fs --max-workers=1 assembleDebug`: **passou**; APK em `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `2563659C6CE4B2338B9B97156AF4B78CE86E4D20463D421146C07792511F29F9`.
- `connectedDebugAndroidTest`: **passou**, com 2 testes no emulador `DriverControl_API35(AVD) - 15`.
- `git diff --check` e varredura local de padrões de credenciais: **passaram**; não há credenciais literais, tokens ou chaves privadas incorporados.
- O RAG project-scoped foi reindexado com 36 arquivos autorizados e 1.115 chunks; `sync` não encontrou stale index. O benchmark registrou 30 consultas, RAG puro 15/30, baseline textual 17/30, estratégia seletiva 18/30 e holdout seletivo 8/10, sem indexar o APK, caches ou o áudio classificado como conteúdo sensível.
- A consolidação inclui também a navegação Compose, calendário/evolução, peso local, conquistas, lembretes, restauração após boot e os testes Room/achievements; os controles do treino foram preservados.
- A validação visual foi executada no emulador `DriverControl_API35 (Android 15/API 35, 1080x2400, densidade 420)` em retrato e paisagem. As capturas mostram a tela inicial carregada; não foram encontrados `FATAL EXCEPTION` ou `ANR` no recorte de logcat.
- Commits de implementação: `5013f83f5ad73c0cc7b0bb0563bc0f5bfdb7d386` (catálogo) e `12962ca` (consolidação offline); o hash completo e a confirmação do remoto são registrados no manifesto/relatório do pacote.

### Próxima tarefa autorizada

`roundfit-boxing-audio` permanece registrada no roadmap; nenhuma tarefa externa foi criada.

## Atualização 005 — restauração de lembretes após reinicialização

**Data:** 2026-12-12 · **Status:** implementação compilada e teste instrumentado aprovado · **Pacote:** `PACOTES_REVISAO/ATUALIZACAO_005.zip`

### Resultado entregue

- `BootReceiver` trata somente `Intent.ACTION_BOOT_COMPLETED`, lê `ProfileStore.reminderSettings()` no armazenamento local e chama o `ReminderScheduler` existente para cancelar/recriar os lembretes habilitados.
- A leitura ocorre em `Dispatchers.IO` com `goAsync()` e `finish()` em `finally`; falhas locais de armazenamento ou `AlarmManager` não derrubam o processo de boot.
- O manifesto declara `RECEIVE_BOOT_COMPLETED` e registra o receiver com a permissão do broadcast do sistema. O receiver não solicita `POST_NOTIFICATIONS`, não lê histórico/perfil pessoal e não acessa rede ou outros aplicativos.
- Nenhuma biblioteca, credencial, API paga, mídia ou serviço externo foi adicionado.

### Verificação e limitações

- `assembleDebug`: **passou**; APK em `app/build/outputs/apk/debug/app-debug.apk`.
- `connectedDebugAndroidTest`: **passou**, com 2 testes executados no emulador `DriverControl_API35 (AVD) - 15`.
- `test`: compilação Kotlin passou, mas a suíte falhou em `AchievementEngineTest.doesNotUnlockLargeMilestonesOrPlanRespectPrematurely` (linha 31), teste não relacionado ao receiver e já presente no working tree antes desta tarefa; nenhum teste de domínio foi alterado.
- `git diff --check`: passou. A varredura de credenciais encontrou apenas nomes/metadados de segurança nos scripts do framework, sem valores de credenciais, tokens ou chaves.
- O RAG local foi reindexado e sincronizado com 34 arquivos autorizados/946 chunks; o benchmark e o teste de isolamento do framework terminaram com sucesso.

## Atualização 004 — animações articuladas, áudio de boxe e autonomia de roadmap

**Data:** 2026-12-10 · **Status:** implementação validada localmente; teste instrumentado compilado sem dispositivo conectado · **Pacote:** `PACOTES_REVISAO/ATUALIZACAO_004.zip`

### Resultado entregue

- O catálogo de 64 exercícios agora possui definições explícitas em `ExerciseAnimationCatalog`, cobrindo 64/64 exercícios e mais de 50 definições com famílias de movimento distintas. `PoseSampler` gera poses articuladas por juntas, com vista frontal/lateral, ciclo contínuo, velocidade de demonstração e conteúdo específico de instrução, erros comuns e alternativa mais fácil.
- `ExerciseAnimationCard` foi conectado à sessão atual. A demonstração permanece visível quando a sessão está parada/pausada e acompanha o exercício durante o treino; a velocidade pode ser ajustada antes da execução. O texto do timer continua sendo o fallback visual autoritativo.
- `AdaptiveAudioManager` mantém a reprodução offline e passou a usar loops WAV originais sintetizados localmente (kick, snare, hi-hat, baixo, pad e arpejo), dois players Media3 para crossfade de 650 ms entre níveis de energia, efeitos independentes, volume de música/voz/efeitos, pausa/retomada sincronizada e ducking da música durante voz.
- O TTS tenta `pt-BR` instalado no dispositivo e retorna falha sem interromper o treino quando o idioma/engine offline não está disponível. A tela mantém nome, instruções, contagem, timer e alternativas como fallback visual; não há API paga nem música comercial.
- Cues de contagem, preparação, trabalho, recuperação, desaceleração e conclusão são disparados a partir das fases do `WorkoutEngine`, com sino/efeitos locais e transição de energia.

### Autonomia autorizada

- `FEARDEV_AGENT_FRAMEWORK/config/round-fit.json` agora usa tarefas estruturadas com `id`, `objective`, `requirements`, `acceptance_criteria`, `dependencies`, `verification_command`, `max_attempts` e `state`. O runner aceita `-Roadmap`, registra eventos/estado e só executa tarefas com estado `authorized`.
- O ciclo executado nesta atualização foi `run-project-cycle.ps1 -Roadmap -MaxTasks 2`: `roundfit-animations` e `roundfit-boxing-audio` foram processadas consecutivamente, cada uma com a suíte Gradle como verificação, sem novo prompt entre elas. O estado persistente ficou com `roadmap_index=2`; tarefas de manutenção não foram contadas como desenvolvimento de produto.
- O framework continua Codex nativo + `mcp-local-rag@0.23.5` + LanceDB, project-scoped e offline-first. Os resultados RAG da Atualização 003 foram preservados; não foi executado benchmark novo nesta atualização.

### Verificação e limitações

- `gradlew.bat ... test`: **34 testes, 0 falhas, 0 erros** somando Debug e Release; inclui 3 testes novos de cobertura e amostragem das animações.
- `gradlew.bat ... assembleDebug`: passou; APK em `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `D9F54B61183FE3E8E354234439E3A3783FD1809E79AEF9D85391A11C9FF48637`.
- `connectedDebugAndroidTest`: compilou o APK de teste, mas não executou por `No connected devices`; não há resultado de emulador/dispositivo inventado. Portanto, sincronização de áudio em hardware, TTS efetivamente instalado, migração Room em runtime e inspeção visual ainda precisam de dispositivo.
- Não foram produzidos screenshots/vídeos nesta execução. Nenhuma credencial, dado pessoal, mídia comercial ou arquivo de terceiros foi incorporado.
- Commit de implementação atual: `f5ad881` (`feat: add articulated exercise animations and boxing audio`); o hash completo e a confirmação do remoto serão registrados no manifesto/relatório do pacote. A entrega externa é somente o ZIP consolidado; ZIPs 001–003 permanecem preservados.

### Próxima tarefa autorizada

`roundfit-roadmap-ui`: continuar UI profissional, calendário, gráficos, conquistas e configurações, preservando o fluxo offline, migrações explícitas e testes por recurso.

## Atualização 003 — produto adaptativo e framework operacional

**Data:** 2026-12-10 · **Status:** implementação validada localmente; instrumentação compilada sem dispositivo conectado · **Pacote:** `PACOTES_REVISAO/ATUALIZACAO_003.zip`

### Resultado entregue

- Onboarding ampliado com nome, idade, peso, altura, objetivo, experiência esportiva, sedentarismo, condicionamento, limitações, condições de saúde, sintomas no esforço, impacto, espaço, minutos, dias/frequência semanal, horário e equipamento.
- Peso/altura ficam como contexto e não alimentam IMC ou intensidade. A triagem é local, conservadora e sem diagnóstico; alerta de dor/pressão no peito, desmaio, confusão, falta de ar intensa/incomum ou palpitação bloqueia progressão e orienta atendimento profissional. Referências de segurança: [OMS](https://www.who.int/publications/i/item/9789240015128) e [American Heart Association](https://www.heart.org/en/health-topics/cardiac-rehab/getting-physically-active/develop-a-physical-activity-plan-for-you).
- `AdaptiveTrainingEngine` resume histórico de esforço, dor, fadiga, mal-estar, interrupção, descanso extra e exercícios recentes. Uma vitória isolada não progride; três sessões concluídas sem sinais de segurança permitem avanço gradual. As fases são readaptação, condicionamento, intensificação e evolução contínua.
- O plano semanal respeita dias escolhidos, duração, alternância de objetivos, recuperação, janela de 12 semanas e sessão do dia. Feedback é ligado à sessão Room e a tela de histórico mostra registros persistidos; reset/nova sessão limpa o estado temporário.
- Room recebeu migração 1→2 para fadiga excessiva, mal-estar, exercícios e fase interrompida. DataStore mantém o onboarding e o perfil localmente.

### RAG, segurança e reutilização

- O framework continua usando Codex nativo + `mcp-local-rag@0.23.5` + LanceDB; nenhum framework adicional, serviço pago ou configuração global foi adicionado.
- O indexador usa arquivos rastreados e allowlist explícita, extensões permitidas, caminhos normalizados e manifesto SHA-256. Ele exclui secrets, configurações locais, bancos, caches, APKs, pacotes de revisão e dados pessoais; valida o destino antes de remover o corpus e chama `sync` para retirar stale index.
- Corpus final medido: 30 arquivos e 737 chunks. Benchmark: 30 consultas, sendo 20 originais e 10 holdout; RAG puro 14/30, baseline textual 20/30, seleção (texto para símbolos/caminhos, híbrido para consultas complexas, RAG para contexto) 19/30; holdout seletivo 8/10. Latências médias observadas: RAG 2.292,5 ms, baseline 26,1 ms, seletivo 2.078,1 ms. Resultados reproduzíveis em `FEARDEV_AGENT_FRAMEWORK/state/round-fit/`.
- O teste `test-framework-reuse.ps1` criou dois projetos fictícios, comprovou que alpha recupera sua própria memória e beta não recupera o marcador alpha; após remover o README alpha e reindexar, o marcador obsoleto deixou de aparecer. O cache de modelo foi compartilhado somente no caminho permitido; memória, banco e corpus permaneceram isolados.
- A auditoria independente encontrou e o fechamento corrigiu contenção de cada origem/destino allowlisted, exclusão de fixtures na busca textual, triagem de tontura/falta de ar, persistência de sessão interrompida, duração semanal diretamente do onboarding e restauração idempotente da fixture. A migração Room continua coberta por código e compilação, mas não foi exercitada em dispositivo.

### Verificação, estado e limitações

- Testes unitários Debug/Release: **28 casos, 0 falhas, 0 erros**; cobrem orçamento/máquina de estados, onboarding/triagem, progressão adaptativa e plano semanal.
- Teste instrumentado `PersistenceInstrumentedTest` compila e foi preparado para Room em memória, mas `connectedDebugAndroidTest` não executou por **No connected devices**. Não há resultado de dispositivo inventado.
- `assembleDebug` passou no ciclo autônomo. O runner executou duas tarefas consecutivas sem novo prompt (`validate-build` e `refresh-knowledge`), registrou ambas como concluídas e deixou o estado `paused` com próximo índice 2 (`audit-and-document`).
- O app permanece offline durante o treino. A triagem não substitui avaliação profissional; sem dispositivo não há validação visual/UI nem prova de execução Android em hardware.
- APK debug: `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `33CA700FEBDF7EFD855BEF85B0F8ED484986B885AF232A8EC9206C67DC313EA6`.
- Commits publicados em `origin/master`: `d0572d43da5cc54b4999fa4f2ce48851875b149a` e fechamento `6df74036d51c979d9e86ee984ef4951acb9ab101` (`fix: close update 003 audit findings`).

### Próximo task autorizado

Após o fechamento, a próxima tarefa da fila é `audit-and-document`; não há issue externa criada. O runner aceita somente `validate-build`, `refresh-knowledge` e `audit-and-document`, com limite de tarefas por chamada e estado persistente.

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

