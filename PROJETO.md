# Round Fit — projeto e auditoria de dependências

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

- Dados de prontidão e histórico ainda ficam apenas em memória nesta fundação; nenhum dado pessoal é enviado.
- O motor de treino é determinístico e testado com JUnit.
- O pacote `PACOTES_REVISAO/` é ignorado pelo Git e não participa da execução.
- Próximo passo: persistência local explícita e testes de UI/instrumentação antes de distribuição.

## Componentes adotados

| Componente | Versão | Origem | Licença |
|---|---:|---|---|
| Android Gradle Plugin | 8.13.2 | Google Maven | Apache-2.0 |
| Kotlin | 2.2.21 | Maven Central | Apache-2.0 |
| Jetpack Compose UI | 1.7.6 | Google Maven | Apache-2.0 |
| Material 3 | 1.3.1 | Google Maven | Apache-2.0 |
| AndroidX Activity | 1.9.3 | Google Maven | Apache-2.0 |
| AndroidX Lifecycle | 2.8.7 | Google Maven | Apache-2.0 |
| AndroidX Media3 ExoPlayer/Common | 1.5.1 | Google Maven | Apache-2.0 |

## Evidência desta atualização

- Catálogo local: 64 exercícios.
- Testes unitários: `gradlew.bat test --rerun-tasks` passou em Debug e Release; 5 testes, 0 falhas, 0 erros e 0 ignorados em cada variante.
- Compilação: `gradlew.bat assembleDebug` passou; APK em `app/build/outputs/apk/debug/app-debug.apk`, SHA-256 `7857AF698D739D397702D8130AA78AE7A1D1C130014EC3EBD2079D71AB0DDBB3`.
- Segurança: varredura por credenciais, tokens, chaves privadas e dados pessoais não encontrou valores sensíveis no código.
- Commit de implementação enviado: `d4f5996c795405c3a1d4c59f0087460b7c380728` (`feat: bootstrap offline adaptive Round Fit trainer`).
- Push confirmado em `origin/master`, sem force push. A atualização documental final será registrada no pacote de revisão.

