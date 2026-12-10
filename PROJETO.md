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
- Testes unitários: máquina de estados, pausas, saltos, completude e adaptação.
- Compilação: registrada no `RELATORIO.md` do pacote `PACOTES_REVISAO/ATUALIZACAO_001.zip`.
- Commit/push: será registrado após a validação local e a tentativa de envio ao remote oficial.

